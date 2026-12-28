// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.CRC32;

/**
 * What of the game folder a tooltip or a color can depend on, as {@link SearchTextStore#parts}: jars and resource packs
 * by size and time, scripts and pack assets by folder, configs by content (many mods write theirs again at each start).
 */
public final class FolderState {
	/** Below config/: written during play or holding nothing a tooltip shows. */
	private static final List<String> SKIP = List.of("jei/", "xaero", "creativecommon/", "simplehats_hatdl/", "worldedit/", "ftb");
	private static final long LARGEST_CONFIG = 1 << 19;

	private FolderState() {
	}

	public static void read(Path game, Map<String, String> parts) throws IOException {
		files(game, "mods", parts);
		files(game, "resourcepacks", parts);
		for (String dir : List.of("assets", "client_scripts", "startup_scripts", "server_scripts", "data")) {
			Path p = game.resolve("kubejs").resolve(dir);
			if (Files.isDirectory(p)) parts.put("kubejs/" + dir, tree(p));
		}
		Path config = game.resolve("config");
		if (!Files.isDirectory(config)) return;
		Files.walkFileTree(config, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes a) throws IOException {
				String rel = config.relativize(file).toString().replace('\\', '/');
				if (a.size() <= LARGEST_CONFIG && rel.matches(".*\\.(toml|json|json5|cfg|properties)") && SKIP.stream().noneMatch(rel::startsWith)) {
					byte[] text = Files.readAllBytes(file);
					if (rel.endsWith(".properties")) text = settings(text);
					CRC32 crc = new CRC32();
					crc.update(text);
					parts.put("config/" + rel, text.length + ":" + Long.toHexString(crc.getValue()));
				}
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFileFailed(Path file, IOException e) {
				return FileVisitResult.CONTINUE;
			}
		});
	}

	/** The lines that set something, sorted: java.util.Properties writes the date of the start as a comment, in no fixed order. */
	static byte[] settings(byte[] file) {
		return new String(file, StandardCharsets.ISO_8859_1).lines().map(String::strip)
				.filter(l -> !l.isEmpty() && l.charAt(0) != '#' && l.charAt(0) != '!').sorted()
				.collect(Collectors.joining("\n")).getBytes(StandardCharsets.ISO_8859_1);
	}

	/** Each file or folder directly in {@code dir}. */
	private static void files(Path game, String dir, Map<String, String> parts) throws IOException {
		Path p = game.resolve(dir);
		if (!Files.isDirectory(p)) return;
		try (Stream<Path> list = Files.list(p)) {
			for (Path f : list.toList()) {
				String name = dir + "/" + f.getFileName();
				if (Files.isDirectory(f)) {
					if (!dir.equals("mods")) parts.put(name, tree(f));
				} else {
					parts.put(name, Files.size(f) + ":" + Files.getLastModifiedTime(f).toMillis());
				}
			}
		}
	}

	/** One value for all files below a folder: the sum does not depend on the order the disk lists them in. */
	private static String tree(Path root) throws IOException {
		long[] sum = new long[2];
		Files.walkFileTree(root, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes a) {
				long h = root.relativize(file).toString().hashCode();
				h = h * 0x9E3779B97F4A7C15L + a.size();
				h = h * 0x9E3779B97F4A7C15L + a.lastModifiedTime().toMillis();
				sum[0]++;
				sum[1] += h ^ (h >>> 29);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFileFailed(Path file, IOException e) {
				return FileVisitResult.CONTINUE;
			}
		});
		return sum[0] + ":" + Long.toHexString(sum[1]);
	}
}
