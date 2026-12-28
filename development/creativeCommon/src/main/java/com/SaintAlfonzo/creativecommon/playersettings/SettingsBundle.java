// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.playersettings;

import com.SaintAlfonzo.creativecommon.config.PackConfigApply;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * A player's own settings as one zip (feature_writeup/plan_update_pipeline.md R12, R14; row releases #6):
 * {@code options.txt} (keybinds, video, sounds) and the config files the pack lists as player settings
 * ({@link PackConfigApply#PLAYER_LIST}). The last server's address is left out.
 * <p>
 * A bundle comes from a server, so nothing in it is trusted: only {@code options.txt} and files on this game folder's own
 * player list are read, up to {@link #MAX_ENTRIES} files and {@link #MAX_BYTES} bytes. {@link #stage} puts them in
 * {@link #PENDING}; {@link #applyPending} moves them in place at the next start, because the running game writes
 * options.txt again when it closes. Plain Java, so tools/test_player_settings.sh runs it.
 */
public final class SettingsBundle {
	/** Largest zip a client sends and a server keeps. */
	public static final int MAX_ZIP = 1 << 20;
	static final int MAX_ENTRIES = 256;
	static final long MAX_BYTES = 8L << 20;
	static final String OPTIONS = "options.txt";
	/** Inside the zip: {@code path,version} of the pack's forced player files when the bundle was made (row releases #7). */
	static final String VERSIONS = "_versions.csv";
	/** From the game folder: restored files waiting for the next start. */
	public static final String PENDING = "config/creativecommon/restore_pending";

	/** @param sha digest of the contents, the same for the same settings */
	public record Bundle(byte[] zip, String sha, List<String> files) {
	}

	private SettingsBundle() {
	}

	/** This game folder's settings. */
	public static Bundle collect(Path game) throws IOException {
		TreeMap<String, byte[]> entries = new TreeMap<>();
		Path options = game.resolve(OPTIONS);
		if (Files.isRegularFile(options)) entries.put(OPTIONS, withoutServer(Files.readString(options, StandardCharsets.UTF_8)));
		Map<String, Integer> player = PackConfigApply.playerFiles(game);
		StringBuilder versions = new StringBuilder("path,version\n");
		for (Map.Entry<String, Integer> e : new TreeMap<>(player).entrySet()) {
			Path file = inConfig(game, e.getKey());
			if (file == null || !Files.isRegularFile(file) || Files.size(file) > MAX_ZIP) continue;
			entries.put("config/" + e.getKey(), Files.readAllBytes(file));
			if (e.getValue() > 0) versions.append(e.getKey()).append(',').append(e.getValue()).append('\n');
		}
		List<String> files = List.copyOf(entries.keySet());
		entries.put(VERSIONS, versions.toString().getBytes(StandardCharsets.UTF_8));
		MessageDigest digest = sha1();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(out)) {
			for (Map.Entry<String, byte[]> e : entries.entrySet()) {
				digest.update(e.getKey().getBytes(StandardCharsets.UTF_8));
				digest.update((byte) 0);
				digest.update(e.getValue());
				digest.update((byte) 0);
				ZipEntry entry = new ZipEntry(e.getKey());
				entry.setTime(0);
				zip.putNextEntry(entry);
				zip.write(e.getValue());
				zip.closeEntry();
			}
		}
		return new Bundle(out.toByteArray(), HexFormat.of().formatHex(digest.digest()), files);
	}

	/** Puts a received bundle into {@link #PENDING} (replacing an older one) and returns the files taken from it. */
	public static List<String> stage(Path game, byte[] zip) throws IOException {
		Map<String, byte[]> entries = read(zip);
		Map<String, Integer> player = PackConfigApply.playerFiles(game);
		Map<String, Integer> then = versions(entries.get(VERSIONS));
		Path pending = game.resolve(PENDING);
		clear(pending);
		List<String> taken = new ArrayList<>();
		for (Map.Entry<String, byte[]> e : entries.entrySet()) {
			String name = e.getKey();
			if (!name.equals(OPTIONS)) {
				if (!name.startsWith("config/")) continue;
				String rel = name.substring("config/".length());
				Integer now = player.get(rel);
				if (now == null || inConfig(game, rel) == null) continue;
				if (now > then.getOrDefault(rel, 0)) continue; // the pack replaced this file since: keep the pack's
			}
			Path to = pending.resolve(name).normalize();
			if (!to.startsWith(pending)) continue;
			Files.createDirectories(to.getParent());
			Files.write(to, e.getValue());
			taken.add(name);
		}
		return taken;
	}

	/** At game start, before any mod reads its config: moves the staged files in place. Returns them. */
	public static List<String> applyPending(Path game) throws IOException {
		Path pending = game.resolve(PENDING);
		if (!Files.isDirectory(pending)) return List.of();
		List<Path> files;
		try (Stream<Path> walk = Files.walk(pending)) {
			files = walk.filter(Files::isRegularFile).sorted().toList();
		}
		List<String> done = new ArrayList<>();
		for (Path file : files) {
			String name = pending.relativize(file).toString().replace('\\', '/');
			Path to = game.resolve(name).normalize();
			if (name.equals(OPTIONS)) {
				String merged = merge(Files.isRegularFile(to) ? Files.readString(to, StandardCharsets.UTF_8) : "",
						Files.readString(file, StandardCharsets.UTF_8));
				Files.writeString(file, merged, StandardCharsets.UTF_8);
			} else if (!to.startsWith(game.resolve("config"))) {
				continue;
			}
			Files.createDirectories(to.getParent());
			Files.move(file, to, StandardCopyOption.REPLACE_EXISTING);
			done.add(name);
		}
		clear(pending);
		return done;
	}

	/** options.txt lines are {@code key:value}. The saved ones win; keys only the current file has stay (new keybinds). */
	static String merge(String current, String saved) {
		Map<String, String> lines = new LinkedHashMap<>();
		for (String text : List.of(current, saved)) {
			for (String line : text.split("\\R")) {
				int colon = line.indexOf(':');
				if (colon > 0) lines.put(line.substring(0, colon), line.substring(colon + 1));
			}
		}
		StringBuilder out = new StringBuilder();
		lines.forEach((k, v) -> out.append(k).append(':').append(v).append('\n'));
		return out.toString();
	}

	private static byte[] withoutServer(String options) {
		StringBuilder out = new StringBuilder();
		for (String line : options.split("\\R")) {
			if (!line.isEmpty() && !line.startsWith("lastServer:")) out.append(line).append('\n');
		}
		return out.toString().getBytes(StandardCharsets.UTF_8);
	}

	private static Map<String, byte[]> read(byte[] zip) throws IOException {
		if (zip.length > MAX_ZIP) throw new IOException("bundle too large");
		Map<String, byte[]> out = new TreeMap<>();
		long total = 0;
		try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip))) {
			for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
				if (out.size() >= MAX_ENTRIES) throw new IOException("too many files in the bundle");
				byte[] data = in.readNBytes((int) (MAX_BYTES - total) + 1);
				total += data.length;
				if (total > MAX_BYTES) throw new IOException("bundle too large unpacked");
				if (!e.isDirectory()) out.put(e.getName(), data);
			}
		}
		return out;
	}

	private static Map<String, Integer> versions(byte[] csv) {
		Map<String, Integer> out = new TreeMap<>();
		if (csv == null) return out;
		for (String line : new String(csv, StandardCharsets.UTF_8).split("\\R")) {
			int comma = line.lastIndexOf(',');
			if (comma <= 0) continue;
			try {
				out.put(line.substring(0, comma), Integer.parseInt(line.substring(comma + 1).trim()));
			} catch (NumberFormatException ignored) {
				// the header line
			}
		}
		return out;
	}

	private static Path inConfig(Path game, String rel) {
		Path config = game.resolve("config").normalize();
		Path file = config.resolve(rel).normalize();
		return file.startsWith(config) && !file.equals(config) ? file : null;
	}

	private static void clear(Path dir) throws IOException {
		if (!Files.isDirectory(dir)) return;
		try (Stream<Path> walk = Files.walk(dir)) {
			for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
		}
	}

	private static MessageDigest sha1() {
		try {
			return MessageDigest.getInstance("SHA-1");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
