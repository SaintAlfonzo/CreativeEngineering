// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** tools/test_jei_search_cache.sh: the stored search texts come back whole, and what makes them stale. */
public final class SearchTextStoreTest {
	private static int bad, all;

	private static void check(String what, Object want, Object got) {
		all++;
		if (want.equals(got)) return;
		bad++;
		System.out.println("FAIL " + what + ": want " + want + ", got " + got);
	}

	private static void write(Path p, String s) throws Exception {
		Files.createDirectories(p.getParent());
		Files.writeString(p, s);
		Files.setLastModifiedTime(p, FileTime.fromMillis(1_000_000));
	}

	private static List<String> diff(Path g, Map<String, String> before) throws Exception {
		Map<String, String> now = new TreeMap<>();
		FolderState.read(g, now);
		return SearchTextStore.changed(before, now, n -> true);
	}

	public static void main(String[] args) throws Exception {
		Path g = Files.createTempDirectory("jeicache");
		Path file = g.resolve("config/creativecompat/cache.gz");
		check("no file", true, SearchTextStore.load(file) == null);

		SearchTextStore s = new SearchTextStore();
		String longKey = "minecraft:written_book" + "{\"\u00e9\"}".repeat(20_000);
		s.parts.put("language", "en_us");
		s.tooltips.put("minecraft:stone", new String[] {"shared", "stone line"});
		s.tooltips.put(longKey, new String[] {"shared", ""});
		s.tooltips.put("minecraft:dirt", new String[0]);
		s.colors.put("minecraft:stone", new int[] {0xFF7F7F7F, 1});
		s.save(file);
		SearchTextStore r = SearchTextStore.load(file);
		check("parts", s.parts, r.parts);
		check("tooltips", 3, r.tooltips.size());
		check("strings in order", List.of("shared", "stone line"), Arrays.asList(r.tooltips.get("minecraft:stone")));
		check("key over 64 KiB", List.of("shared", ""), Arrays.asList(r.tooltips.get(longKey)));
		check("no strings", 0, r.tooltips.get("minecraft:dirt").length);
		check("colors", true, Arrays.equals(new int[] {0xFF7F7F7F, 1}, r.colors.get("minecraft:stone")));

		byte[] whole = Files.readAllBytes(file);
		Files.write(file, Arrays.copyOf(whole, whole.length / 2));
		boolean refused = false;
		try {
			SearchTextStore.load(file);
		} catch (java.io.IOException e) {
			refused = true;
		}
		check("half a file is refused", true, refused);

		write(g.resolve("mods/a.jar"), "a");
		write(g.resolve("resourcepacks/pack/x.png"), "x");
		write(g.resolve("kubejs/client_scripts/t.js"), "t");
		write(g.resolve("config/m.toml"), "v = 1");
		write(g.resolve("config/jei/world/w.ini"), "w");
		write(g.resolve("config/p.properties"), "#Settings\n#first start\na=1\nb=2\n");
		Map<String, String> before = new TreeMap<>();
		FolderState.read(g, before);
		check("nothing changed", List.of(), diff(g, before));
		Files.setLastModifiedTime(g.resolve("config/m.toml"), FileTime.fromMillis(2_000_000));
		check("a config written again with the same text", List.of(), diff(g, before));
		write(g.resolve("config/p.properties"), "#Settings\n#second start\r\nb=2\na=1\n");
		check("a .properties file with a new date line and another order", List.of(), diff(g, before));
		write(g.resolve("config/p.properties"), "#Settings\n#second start\na=1\nb=3\n");
		check("a .properties file with a new value", List.of("config/p.properties"), diff(g, before));
		write(g.resolve("config/p.properties"), "a=1\nb=2\n");
		write(g.resolve("config/jei/world/w.ini"), "other");
		check("JEI's own files do not count", List.of(), diff(g, before));
		write(g.resolve("config/m.toml"), "v = 2");
		write(g.resolve("mods/b.jar"), "b");
		Files.delete(g.resolve("mods/a.jar"));
		write(g.resolve("resourcepacks/pack/y.png"), "y");
		write(g.resolve("kubejs/client_scripts/t.js"), "t2");
		check("config, new and gone jar, pack folder, script",
				List.of("config/m.toml", "kubejs/client_scripts", "mods/a.jar", "mods/b.jar", "resourcepacks/pack"), diff(g, before));

		System.out.println(bad == 0 ? "ALL " + all + " OK" : bad + " of " + all + " FAILED");
		if (bad > 0) System.exit(1);
	}
}
