// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.serverlauncher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/** File helpers. */
final class Disk {
	/** Never written, whatever a list says: the server's own identity, players and settings. */
	private static final List<String> PROTECTED = List.of("server.properties", "whitelist.json", "ops.json", "banned-players.json",
			"banned-ips.json", "usercache.json", "eula.txt", "automodpack/", "updater/");

	private Disk() {}

	static void checkPath(String path) throws IOException {
		boolean world = path.startsWith("@world/serverconfig/");
		String p = world ? path.substring(1) : path;
		boolean plain = !p.isEmpty() && !p.contains("\\") && !p.contains(":") && !p.startsWith("/") && !p.contains("@world");
		for (String part : p.split("/", -1)) plain &= !part.isEmpty() && !part.equals(".") && !part.equals("..");
		if (!plain || !path.equals("updater/launcher.jar") && PROTECTED.stream().anyMatch(x -> x.endsWith("/") ? p.startsWith(x) : p.equals(x))) {
			throw new IOException("the list names a file no update may write: " + path);
		}
	}

	static String sha1(byte[] data) {
		return HexFormat.of().formatHex(digest().digest(data));
	}

	static String sha1(Path file) throws IOException {
		MessageDigest d = digest();
		byte[] buffer = new byte[1 << 16];
		try (InputStream in = Files.newInputStream(file)) {
			for (int n; (n = in.read(buffer)) > 0;) d.update(buffer, 0, n);
		}
		return HexFormat.of().formatHex(d.digest());
	}

	private static MessageDigest digest() {
		try {
			return MessageDigest.getInstance("SHA-1");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Copies beside the target, then swaps it in, so a file is never half written. */
	static void put(Path from, Path to) throws IOException {
		Files.createDirectories(to.getParent());
		Path part = to.resolveSibling(to.getFileName() + ".part");
		Files.copy(from, part, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
		Files.move(part, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}

	record Size(long files, long bytes) {}

	static Size size(Path tree) throws IOException {
		long[] n = new long[2];
		walk(tree, (file, attrs) -> {
			n[0]++;
			n[1] += attrs.size();
		});
		return new Size(n[0], n[1]);
	}

	/** Copies a folder tree and compares what arrived. The game must not run. */
	static void copyTree(Path from, Path to) throws IOException {
		long[] want = new long[2];
		walk(from, (file, attrs) -> {
			Path target = to.resolve(from.relativize(file).toString());
			Files.createDirectories(target.getParent());
			Files.copy(file, target, StandardCopyOption.COPY_ATTRIBUTES);
			if (Files.size(target) != attrs.size()) throw new IOException("copied wrong: " + file);
			want[0]++;
			want[1] += attrs.size();
		});
		Files.createDirectories(to);
		Size have = size(to);
		if (have.files != want[0] || have.bytes != want[1]) throw new IOException("the copy of " + from + " is not complete");
	}

	interface Visit {
		void file(Path file, BasicFileAttributes attrs) throws IOException;
	}

	static void walk(Path tree, Visit visit) throws IOException {
		Files.walkFileTree(tree, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				if (attrs.isSymbolicLink()) throw new IOException("a link inside the folder, cannot be backed up safely: " + file);
				if (attrs.isRegularFile() && !file.getFileName().toString().equals("session.lock")) visit.file(file, attrs);
				return FileVisitResult.CONTINUE;
			}
		});
	}

	static void deleteTree(Path tree) throws IOException {
		if (!Files.exists(tree)) return;
		Files.walkFileTree(tree, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				Files.delete(file);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult postVisitDirectory(Path dir, IOException e) throws IOException {
				if (e != null) throw e;
				Files.delete(dir);
				return FileVisitResult.CONTINUE;
			}
		});
	}
}
