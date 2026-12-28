// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.assets;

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
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The 26.4 asset cache ({@code <game dir>/frostbittenbackport_assets/pack/}, a resource pack). Built once: from an
 * installed 26.4 client jar and sound objects when the launcher has them, else from Mojang's download servers (the 26.4
 * client jar, about 42 MB, is downloaded, read and deleted; sounds are fetched one by one). Every file is checked
 * against the manifest's SHA-1 before it is used. A pack built from an older manifest is rebuilt. Plain Java.
 */
public final class AssetCache {
	public static final String VERSION = "26.4";
	public static final String CLIENT_URL = "https://piston-data.mojang.com/v1/objects/4c2bf9e253762186ec9d85a4583ace96caa2a82e/client.jar";
	public static final String CLIENT_SHA1 = "4c2bf9e253762186ec9d85a4583ace96caa2a82e";
	public static final String OBJECTS_URL = "https://resources.download.minecraft.net/";
	public static final String DIR = "frostbittenbackport_assets";
	private static final String MARKER = ".manifest";
	private static final String README = """
			Minecraft 26.4 textures, sounds and models used by Frostbitten Backport.
			They are Mojang's files, taken on first launch from your own Minecraft 26.4 client or from Mojang's download
			servers. Do not share or redistribute this folder. Delete it to have it rebuilt on the next launch.
			""";

	/**
	 * {@code localJar}: a 26.4 client jar to read first (empty: none; relative to the game dir); {@code searchLauncher}:
	 * also look in the launcher's folders; {@code download}: fetch what is still missing from Mojang.
	 */
	public record Options(String localJar, boolean searchLauncher, boolean download, String userAgent) {}

	public enum Status { CACHED, BUILT, FAILED }

	/**
	 * {@code pack}: the pack folder to serve, or null (none usable). With FAILED a pack from an older manifest may still
	 * be served. {@code missing}: files not found.
	 */
	public record Result(Status status, Path pack, String source, int files, int missing, String message) {}

	private final Path gameDir;
	private final Options options;
	private final Consumer<String> log;
	private final AssetManifest manifest;
	private final AssetBuilder builder;

	public AssetCache(Path gameDir, Options options, AssetManifest manifest, Consumer<String> log) {
		this.gameDir = gameDir;
		this.options = options;
		this.log = log;
		this.manifest = manifest;
		this.builder = new AssetBuilder(manifest);
	}

	public Path root() {
		return gameDir.resolve(DIR);
	}

	public Result ensure() {
		Path root = root(), pack = root.resolve("pack");
		try {
			if (manifest.hash().equals(readMarker(pack))) {
				return new Result(Status.CACHED, pack, "cache", manifest.entries().size(), 0, "cache up to date");
			}
			Files.createDirectories(root);
			Path work = root.resolve("work");
			deleteTree(work);
			Path out = work.resolve("pack");
			Files.createDirectories(out);
			Map<AssetManifest.Entry, Boolean> left = new LinkedHashMap<>();
			for (AssetManifest.Entry e : manifest.entries()) left.put(e, true);
			List<String> used = new ArrayList<>();

			for (Path jar : localJars()) {
				int n = fromJar(jar, left, out);
				if (n > 0) used.add(n + " from " + describe(jar));
				if (!anyLeft(left, true)) break;
			}
			for (Path dir : localObjectDirs()) {
				int n = fromObjects(dir, left, out);
				if (n > 0) used.add(n + " sounds from " + describe(dir));
				if (!anyLeft(left, false)) break;
			}
			if (!left.isEmpty() && options.download()) {
				HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
						.followRedirects(HttpClient.Redirect.NORMAL).build();
				if (anyLeft(left, true)) {
					Path jar = work.resolve("client-" + VERSION + ".jar");
					log.accept("downloading the Minecraft " + VERSION + " client jar from Mojang");
					download(http, CLIENT_URL, jar, Duration.ofMinutes(15));
					String got = sha1(jar);
					if (!CLIENT_SHA1.equals(got)) throw new IOException("client jar SHA-1 " + got + ", expected " + CLIENT_SHA1);
					int n = fromJar(jar, left, out);
					Files.delete(jar);
					used.add(n + " from the downloaded " + VERSION + " client jar (deleted after)");
				}
				int sounds = 0;
				for (AssetManifest.Entry e : List.copyOf(left.keySet())) {
					if (e.fromJar()) continue;
					byte[] bytes = get(http, OBJECTS_URL + e.sha1().substring(0, 2) + "/" + e.sha1());
					if (!e.sha1().equals(AssetManifest.sha1(bytes))) throw new IOException("sound " + e.source() + " has the wrong SHA-1");
					write(out, e, builder.convert(e, bytes));
					left.remove(e);
					sounds++;
				}
				if (sounds > 0) used.add(sounds + " sounds downloaded from Mojang");
			}
			String source = used.isEmpty() ? "nothing" : String.join(", ", used);
			if (!left.isEmpty()) {
				deleteTree(work);
				String first = left.keySet().iterator().next().source();
				return failed(pack, source, left.size(), (options.download() ? "not found" : "offline mode") + ", first missing: " + first);
			}
			Files.writeString(out.resolve("README.txt"), README);
			AssetBuilder.writeMeta(out, "Minecraft " + VERSION + " assets for Frostbitten Backport");
			Files.writeString(out.resolve(MARKER), manifest.hash());
			deleteTree(pack);
			Files.move(out, pack, StandardCopyOption.ATOMIC_MOVE);
			deleteTree(work);
			return new Result(Status.BUILT, pack, source, manifest.entries().size(), 0, "built");
		} catch (IOException | InterruptedException | RuntimeException ex) {
			if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
			try {
				deleteTree(root.resolve("work"));
			} catch (IOException ignored) {
				// left for the next launch
			}
			return failed(pack, "error", -1, ex.getClass().getSimpleName() + ": " + ex.getMessage());
		}
	}

	private Result failed(Path pack, String source, int missing, String message) {
		Path old = Files.isRegularFile(pack.resolve("pack.mcmeta")) ? pack : null;
		return new Result(Status.FAILED, old, source, 0, missing, message);
	}

	private static boolean anyLeft(Map<AssetManifest.Entry, Boolean> left, boolean jar) {
		return left.keySet().stream().anyMatch(e -> e.fromJar() == jar);
	}

	private int fromJar(Path jar, Map<AssetManifest.Entry, Boolean> left, Path out) {
		int n = 0;
		try (ZipFile z = new ZipFile(jar.toFile())) {
			for (AssetManifest.Entry e : List.copyOf(left.keySet())) {
				if (!e.fromJar()) continue;
				ZipEntry ze = z.getEntry(e.source());
				if (ze == null) continue;
				byte[] bytes;
				try (InputStream in = z.getInputStream(ze)) {
					bytes = in.readAllBytes();
				}
				if (!e.sha1().equals(AssetManifest.sha1(bytes))) continue;
				write(out, e, builder.convert(e, bytes));
				left.remove(e);
				n++;
			}
		} catch (IOException ex) {
			log.accept("skipped " + describe(jar) + ": " + ex.getMessage());
		}
		return n;
	}

	private int fromObjects(Path dir, Map<AssetManifest.Entry, Boolean> left, Path out) {
		int n = 0;
		for (AssetManifest.Entry e : List.copyOf(left.keySet())) {
			if (e.fromJar()) continue;
			Path f = dir.resolve(e.sha1().substring(0, 2)).resolve(e.sha1());
			try {
				if (!Files.isRegularFile(f)) continue;
				byte[] bytes = Files.readAllBytes(f);
				if (!e.sha1().equals(AssetManifest.sha1(bytes))) continue;
				write(out, e, bytes);
				left.remove(e);
				n++;
			} catch (IOException ex) {
				log.accept("skipped " + f.getFileName() + ": " + ex.getMessage());
			}
		}
		return n;
	}

	private static void write(Path out, AssetManifest.Entry e, byte[] bytes) throws IOException {
		Path f = out.resolve("assets").resolve(AssetBuilder.NS).resolve(e.target());
		Files.createDirectories(f.getParent());
		Files.write(f, bytes);
	}

	// ------------------------------------------------------------------------------------------------ local sources

	/** 26.4 client jars the launcher or the player already has: the config's jar first, then exact 26.4, then 26.4.x. */
	List<Path> localJars() {
		Set<Path> out = new LinkedHashSet<>();
		if (!options.localJar().isBlank()) out.add(gameDir.resolve(options.localJar()));
		if (!options.searchLauncher()) return out.stream().filter(Files::isRegularFile).toList();
		for (Path r : roots()) {
			for (Path v : versions(r.resolve("libraries/net/minecraft/client"))) out.add(v.resolve("client-" + v.getFileName() + ".jar"));
			for (Path v : versions(r.resolve("libraries/com/mojang/minecraft"))) out.add(v.resolve("minecraft-" + v.getFileName() + "-client.jar"));
			for (Path v : versions(r.resolve("versions"))) out.add(v.resolve(v.getFileName() + ".jar"));
		}
		return out.stream().filter(Files::isRegularFile).toList();
	}

	List<Path> localObjectDirs() {
		if (!options.searchLauncher()) return List.of();
		return roots().stream().map(r -> r.resolve("assets/objects")).filter(Files::isDirectory).distinct().toList();
	}

	/** The game dir, up to four parents (launcher roots), and the vanilla launcher's folder. */
	private List<Path> roots() {
		Set<Path> out = new LinkedHashSet<>();
		Path p = gameDir.toAbsolutePath().normalize();
		for (int i = 0; i < 5 && p != null; i++, p = p.getParent()) out.add(p);
		String home = System.getProperty("user.home", "");
		String appdata = System.getenv("APPDATA");
		if (appdata != null) out.add(Path.of(appdata, ".minecraft"));
		if (!home.isEmpty()) {
			out.add(Path.of(home, ".minecraft"));
			out.add(Path.of(home, "Library", "Application Support", "minecraft"));
		}
		return new ArrayList<>(out);
	}

	/** Version folders named 26.4 (first) or 26.4.x / 26.4-rc..., newest name last. */
	private static List<Path> versions(Path dir) {
		if (!Files.isDirectory(dir)) return List.of();
		List<Path> out = new ArrayList<>();
		try (DirectoryStream<Path> s = Files.newDirectoryStream(dir)) {
			for (Path v : s) {
				String n = v.getFileName().toString();
				if (n.equals(VERSION) || n.startsWith(VERSION + ".") || n.startsWith(VERSION + "-")) out.add(v);
			}
		} catch (IOException ignored) {
			return List.of();
		}
		out.sort(Comparator.comparing((Path v) -> !v.getFileName().toString().equals(VERSION)).thenComparing(Path::toString));
		return out;
	}

	private String describe(Path p) {
		Path g = gameDir.toAbsolutePath().normalize(), a = p.toAbsolutePath().normalize();
		Path home = Path.of(System.getProperty("user.home", "/")).toAbsolutePath();
		if (a.startsWith(g)) return "<game dir>/" + g.relativize(a);
		if (a.startsWith(home)) return "~/" + home.relativize(a);
		return a.getFileName().toString();
	}

	// ------------------------------------------------------------------------------------------------ download

	private void download(HttpClient http, String url, Path to, Duration timeout) throws IOException, InterruptedException {
		HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(timeout).header("User-Agent", options.userAgent()).GET().build();
		HttpResponse<Path> res = http.send(req, HttpResponse.BodyHandlers.ofFile(to));
		if (res.statusCode() != 200) throw new IOException("HTTP " + res.statusCode() + " for " + url);
	}

	private byte[] get(HttpClient http, String url) throws IOException, InterruptedException {
		HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(60)).header("User-Agent", options.userAgent()).GET().build();
		HttpResponse<byte[]> res = http.send(req, HttpResponse.BodyHandlers.ofByteArray());
		if (res.statusCode() != 200) throw new IOException("HTTP " + res.statusCode() + " for " + url);
		return res.body();
	}

	// ------------------------------------------------------------------------------------------------ files

	private static String readMarker(Path pack) {
		try {
			Path m = pack.resolve(MARKER);
			return Files.isRegularFile(m) ? Files.readString(m).trim() : null;
		} catch (IOException e) {
			return null;
		}
	}

	private static String sha1(Path f) throws IOException {
		try (InputStream in = Files.newInputStream(f)) {
			java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
			byte[] buf = new byte[1 << 16];
			for (int n; (n = in.read(buf)) > 0; ) md.update(buf, 0, n);
			return java.util.HexFormat.of().formatHex(md.digest());
		} catch (java.security.NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	static void deleteTree(Path p) throws IOException {
		if (!Files.exists(p)) return;
		try (Stream<Path> s = Files.walk(p)) {
			for (Path f : s.sorted(Comparator.reverseOrder()).toList()) Files.delete(f);
		}
	}

}
