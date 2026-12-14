// SPDX-License-Identifier: GPL-3.0-only
package ce.shared;

import net.minecraft.Util;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Reading the unmodified upstream jars a port takes its art and data from. They sit in {@code <game dir>/<folder>/},
 * never in {@code mods/}, pinned by sha1 so the translation only ever sees one known input. Each port keeps its own
 * {@code UpstreamJars} with the {@code new Jar("file", "sha1", Fetch.X, "url", "source")} lines, the one place a donor
 * is written down: tools/build_deploy.py reads them, and tools/donor_jars_md.py --write-csv makes
 * tools/donor_fetch/donors.csv from them (check_all donors_csv keeps the two in step). Shared source
 * (development/shared/upstream, compiled into each jar under its own package; feature_writeup/pack_tooling.md).
 *
 * A missing or wrong jar is fetched by the game itself (feature_writeup/plan_update_pipeline.md R10): DIRECT jars
 * download (temp file, sha1 check, atomic move); BROWSER jars are taken from the Downloads folder when the player
 * already has them, otherwise their page opens (client with a desktop only) and the game stops with the list; PACK jars
 * ship with the pack and are never fetched.
 */
public final class DonorJars {
	/** How a missing jar is fetched. */
	public enum Fetch {
		/** Plain download from {@code url}. */
		DIRECT,
		/** The author blocks third-party downloads: {@code url} is the page the player downloads it from. */
		BROWSER,
		/** Shipped inside the pack; {@code url} is empty. */
		PACK
	}

	/** {@code source} is the human description (project, version, loader) for messages and the donor list. */
	public record Jar(String file, String sha1, Fetch fetch, String url, String source) {
		/** A jar that ships with the pack (never fetched); tools/donor_jars_md.py does not list this form. */
		public Jar(String file, String sha1, String source) {
			this(file, sha1, Fetch.PACK, "", source);
		}
	}

	private static final Logger LOG = LogManager.getLogger("DonorJars");
	/** Shared by every port jar's own copy of this class: after one failed connection the others skip downloading. */
	private static final String OFFLINE_PROPERTY = "creativeengineering.donorjars.offline";
	private static final String NO_FETCH_PROPERTY = "creativeengineering.donorjars.nofetch";
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
	private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);
	/** Downloads-folder jars larger than this are not hashed (the donors are all under 3 MB). */
	private static final long DOWNLOADS_MAX_SIZE = 32L << 20;

	private DonorJars() {
	}

	public static Path path(String folder, Jar jar) {
		return FMLPaths.GAMEDIR.get().resolve(folder).resolve(jar.file());
	}

	/**
	 * Fetches what it can, then stops the game with a clear message when a jar is still missing or not the expected
	 * file. The message is {@code what + " reads its textures, models and recipes from " + from + ", which must be in the
	 * folder ..."}, logged through {@code logError} before the throw.
	 */
	public static void verifyOrFail(String folder, String what, String from, Consumer<String> logError, Jar... jars) {
		String problems = fetchMissing(folder, jars);
		if (!problems.isEmpty()) {
			String message = what + " reads its textures, models and recipes from " + from
					+ ", which must be in the folder '" + folder + "' of the game directory (not in mods/):" + problems;
			logError.accept(message);
			throw new IllegalStateException(message);
		}
	}

	/**
	 * Fetches every missing or wrong jar it can; returns the problems left (empty when all jars are in place), one
	 * indented block per jar, for the caller's message or warning.
	 */
	public static String fetchMissing(String folder, Jar... jars) {
		StringBuilder problems = new StringBuilder();
		boolean pageOpened = false;
		for (Jar jar : jars) {
			Path path = path(folder, jar);
			String have = Files.isRegularFile(path) ? sha1(path) : null;
			if (jar.sha1().equals(have)) continue;
			if (fetch(jar, path)) continue;
			problems.append(have == null ? "\n  missing: " + path
					: "\n  wrong file: " + path + " (sha1 " + have + ", expected " + jar.sha1() + ")");
			switch (jar.fetch()) {
				case PACK -> problems.append("\n    it ships with the pack: reinstall or update the pack in your launcher (")
						.append(jar.source()).append(")");
				case BROWSER -> {
					if (!pageOpened) pageOpened = openPage(jar.url());
					problems.append("\n    download it from ").append(jar.url()).append(" (").append(jar.source())
							.append("), then put it in that folder or leave it in your Downloads folder, and start the game again");
				}
				case DIRECT -> problems.append("\n    the download failed (see the log); get the exact file from ").append(jar.url())
						.append(" (").append(jar.source()).append(")");
			}
		}
		return problems.toString();
	}

	/** True when the jar is now in place with the right sha1. Never throws. */
	private static boolean fetch(Jar jar, Path target) {
		try {
			switch (jar.fetch()) {
				case DIRECT -> {
					return download(jar, target);
				}
				case BROWSER -> {
					return fromDownloads(jar, target);
				}
				default -> {
					return false;
				}
			}
		} catch (IOException | RuntimeException e) {
			LOG.warn("Could not fetch donor jar {}: {}", jar.file(), e.toString());
			return false;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	private static boolean download(Jar jar, Path target) throws IOException, InterruptedException {
		if (Boolean.getBoolean(NO_FETCH_PROPERTY)) {
			LOG.warn("Not downloading donor jar {}: -D{}=true", jar.file(), NO_FETCH_PROPERTY);
			return false;
		}
		if (Boolean.getBoolean(OFFLINE_PROPERTY)) {
			LOG.warn("Not downloading donor jar {}: an earlier donor download could not connect", jar.file());
			return false;
		}
		String side = FMLEnvironment.dist.isDedicatedServer() ? "dedicated server" : "client";
		LOG.info("Donor jar {} is missing or not the pinned file: downloading it on this {} from {}", jar.file(), side, jar.url());
		Files.createDirectories(target.getParent());
		Path part = Files.createTempFile(target.getParent(), jar.file() + ".", ".part");
		try {
			HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(CONNECT_TIMEOUT).build();
			HttpRequest request = HttpRequest.newBuilder(URI.create(jar.url())).header("User-Agent", "CreativeEngineering-DonorJars")
					.timeout(REQUEST_TIMEOUT).build();
			HttpResponse<Path> response;
			try {
				response = client.send(request, HttpResponse.BodyHandlers.ofFile(part));
			} catch (java.net.ConnectException | java.net.http.HttpConnectTimeoutException | java.nio.channels.UnresolvedAddressException e) {
				System.setProperty(OFFLINE_PROPERTY, "true");
				throw new IOException("no connection (" + e + "); further donor downloads are skipped this start", e);
			}
			if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode() + " from " + jar.url());
			String got = sha1(part);
			if (!jar.sha1().equals(got)) throw new IOException("downloaded file has sha1 " + got + ", expected " + jar.sha1());
			move(part, target);
			LOG.info("Donor jar {} downloaded and checked", jar.file());
			return true;
		} finally {
			Files.deleteIfExists(part);
		}
	}

	/** A BROWSER jar the player already downloaded: matched by sha1, so a renamed copy ("name (1).jar") counts. */
	private static boolean fromDownloads(Jar jar, Path target) throws IOException {
		Path downloads = Path.of(System.getProperty("user.home"), "Downloads");
		if (!Files.isDirectory(downloads)) return false;
		try (DirectoryStream<Path> files = Files.newDirectoryStream(downloads, "*.jar")) {
			for (Path file : files) {
				if (Files.isRegularFile(file) && Files.size(file) <= DOWNLOADS_MAX_SIZE && jar.sha1().equals(sha1(file))) {
					Files.createDirectories(target.getParent());
					Path part = Files.createTempFile(target.getParent(), jar.file() + ".", ".part");
					try {
						Files.copy(file, part, StandardCopyOption.REPLACE_EXISTING);
						move(part, target);
					} finally {
						Files.deleteIfExists(part);
					}
					LOG.info("Donor jar {} copied from the Downloads folder ({})", jar.file(), file.getFileName());
					return true;
				}
			}
		}
		return false;
	}

	private static void move(Path part, Path target) throws IOException {
		try {
			Files.move(part, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (java.nio.file.AtomicMoveNotSupportedException e) {
			Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	/** Opens the page in the player's browser on a client; never on a dedicated server. True when it was handed over. */
	private static boolean openPage(String url) {
		if (FMLEnvironment.dist.isDedicatedServer() || url.isEmpty() || Boolean.getBoolean(NO_FETCH_PROPERTY)) return false;
		try {
			Util.getPlatform().openUri(url);
			LOG.info("Opened {} in the browser for a donor jar the author allows only from that page", url);
			return true;
		} catch (RuntimeException e) {
			LOG.warn("Could not open {}: {}", url, e.toString());
			return false;
		}
	}

	/** The entries under the given prefixes (for example {@code assets/}, {@code data/}), directories left out. */
	public static Map<String, byte[]> read(Path jar, String... prefixes) {
		try (InputStream in = Files.newInputStream(jar)) {
			return read(in, "Could not read " + jar, prefixes);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + jar, e);
		}
	}

	/** {@link #read(Path, String...)} over a zip stream (a jar nested in another); {@code failure} is the error text. */
	public static Map<String, byte[]> read(InputStream raw, String failure, String... prefixes) {
		Map<String, byte[]> entries = new HashMap<>();
		try (ZipInputStream zip = new ZipInputStream(raw)) {
			for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
				String name = entry.getName();
				if (!entry.isDirectory() && startsWithAny(name, prefixes)) {
					entries.put(name, zip.readAllBytes());
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException(failure, e);
		}
		return entries;
	}

	/** One entry's bytes, or null when the jar has no such entry. */
	public static byte[] readEntry(Path jar, String entryName) {
		try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(jar))) {
			for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
				if (entry.getName().equals(entryName)) {
					return zip.readAllBytes();
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + jar, e);
		}
		return null;
	}

	public static String sha1(Path path) {
		try (InputStream in = Files.newInputStream(path)) {
			MessageDigest digest = MessageDigest.getInstance("SHA-1");
			byte[] buffer = new byte[1 << 16];
			for (int n; (n = in.read(buffer)) > 0; ) digest.update(buffer, 0, n);
			return HexFormat.of().formatHex(digest.digest());
		} catch (IOException | NoSuchAlgorithmException e) {
			return "unreadable (" + e.getMessage() + ")";
		}
	}

	private static boolean startsWithAny(String name, String[] prefixes) {
		for (String prefix : prefixes) {
			if (name.startsWith(prefix)) return true;
		}
		return false;
	}
}
