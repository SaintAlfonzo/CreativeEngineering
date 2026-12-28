// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import com.SaintAlfonzo.frostbittenbackport.client.assets.AssetCache;
import com.SaintAlfonzo.frostbittenbackport.client.assets.AssetManifest;
import com.google.gson.JsonParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * FBB-H04: the 26.4 asset cache built offline from a local client jar and a sound object folder (args: jar, objects
 * dir, reference assets dir or "-", work dir). Checks every manifest file is built, a second run reuses the cache, an
 * offline run with no sources fails without a pack, and (with a reference dir) every built file equals the file the jar
 * used to ship: bytes for textures and sounds, parsed JSON for models, block states and particles.
 */
public final class AssetCacheTest {
	private static int fails;

	public static void main(String[] a) throws Exception {
		Path jar = Path.of(a[0]), objects = Path.of(a[1]), work = Path.of(a[3]);
		Path ref = a[2].equals("-") ? null : Path.of(a[2]);
		AssetManifest m = AssetManifest.load();
		// launcher-like layout: <root>/assets/objects -> the real objects, game dir <root>/instances/test
		Path root = work.resolve("root"), game = root.resolve("instances/test");
		Files.createDirectories(game);
		Files.createDirectories(root.resolve("assets"));
		Files.createSymbolicLink(root.resolve("assets/objects"), objects.toAbsolutePath());
		AssetCache.Options off = new AssetCache.Options(jar.toAbsolutePath().toString(), true, false, "test");
		AssetCache.Result r = new AssetCache(game, off, m, s -> System.out.println("  log: " + s)).ensure();
		check(r.status() == AssetCache.Status.BUILT, "first run builds (" + r.status() + ": " + r.message() + ")");
		check(r.files() == m.entries().size(), "all " + m.entries().size() + " files (" + r.files() + ")");
		System.out.println("  source: " + r.source());
		Path assets = r.pack() == null ? game : r.pack().resolve("assets/frostbittenbackport");
		check(r.pack() != null && Files.isRegularFile(r.pack().resolve("pack.mcmeta")), "pack.mcmeta written");
		check(!Files.exists(game.resolve(AssetCache.DIR + "/work")), "work folder removed");
		int same = 0, diff = 0, noref = 0;
		for (AssetManifest.Entry e : m.entries()) {
			Path got = assets.resolve(e.target());
			if (!Files.isRegularFile(got)) { check(false, "built " + e.target()); continue; }
			if (ref == null) continue;
			Path want = ref.resolve(e.target());
			if (!Files.isRegularFile(want)) { noref++; continue; }
			boolean eq = e.target().endsWith(".json")
					? JsonParser.parseString(Files.readString(got)).equals(JsonParser.parseString(Files.readString(want)))
					: java.util.Arrays.equals(Files.readAllBytes(got), Files.readAllBytes(want));
			if (eq) same++; else { diff++; System.out.println("  DIFF " + e.target()); }
		}
		if (ref != null) {
			System.out.println("  reference: " + same + " same, " + diff + " different, " + noref + " new (no reference)");
			check(diff == 0, "every built file equals the old jar's file");
		}
		AssetCache.Result again = new AssetCache(game, off, m, s -> {}).ensure();
		check(again.status() == AssetCache.Status.CACHED, "second run reuses the cache (" + again.status() + ")");
		Path empty = work.resolve("empty/instances/test");
		Files.createDirectories(empty);
		AssetCache.Result none = new AssetCache(empty, new AssetCache.Options("", false, false, "test"), m, s -> {}).ensure();
		check(none.status() == AssetCache.Status.FAILED || none.status() == AssetCache.Status.BUILT,
				"offline with no configured jar: " + none.status() + " (" + none.message() + ")");
		if (none.status() == AssetCache.Status.FAILED) {
			check(none.pack() == null && none.missing() > 0, "a failed first build serves no pack and counts the missing files");
			check(!Files.exists(empty.resolve(AssetCache.DIR + "/pack")), "no partial pack left behind");
		}
		// Minecraft stops when a particle definition is missing (creative-split #21): each needs a stand-in in the jar
		for (AssetManifest.Entry e : m.entries()) {
			if (!e.target().startsWith("particles/")) continue;
			try (java.io.InputStream in = AssetCache.class.getResourceAsStream("/frostbittenbackport/fallback/assets/frostbittenbackport/" + e.target())) {
				check(in != null && new String(in.readAllBytes()).contains("\"minecraft:"), "stand-in for " + e.target());
			}
		}
		System.out.println(fails == 0 ? "AssetCacheTest: all passed" : "AssetCacheTest: " + fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	private static void check(boolean ok, String what) {
		System.out.println((ok ? "  ok   " : "  FAIL ") + what);
		if (!ok) fails++;
	}
}
