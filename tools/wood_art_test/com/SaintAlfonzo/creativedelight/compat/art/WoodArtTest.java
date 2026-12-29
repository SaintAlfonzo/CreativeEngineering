// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.art;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The client's wood textures against the texture kit's. The kit takes equally bright palette colors in the order of a Python
 * set, which only shows with treated wood (many near-equal browns): there a pixel may be another color of the same
 * brightness. Args: the kit's output folder, then {@code namespace=jar} for each source.
 */
public final class WoodArtTest {

	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (ok) return;
		fails++;
		System.out.println("FAIL " + what);
	}

	public static void main(String[] args) throws IOException {
		Path kit = Path.of(args[0]);
		Map<String, ZipFile> jars = new HashMap<>();
		for (int i = 1; i < args.length; i++) {
			String[] a = args[i].split("=", 2);
			jars.put(a[0], new ZipFile(a[1]));
		}
		Function<String, byte[]> source = path -> {
			ZipFile jar = jars.get(path.split("/")[1]);
			ZipEntry entry = jar == null ? null : jar.getEntry(path);
			if (entry == null) return null;
			try (InputStream in = jar.getInputStream(entry)) {
				return in.readAllBytes();
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		};
		List<String> missing = new ArrayList<>();
		WoodArt art = new WoodArt(source, missing);

		Map<String, Path> sets = new HashMap<>();
		for (String set : List.of("blossom_set", "ancient_set")) sets.putAll(kitFiles(kit.resolve(set), "assets/quark/textures/"));
		compare("Blossom and Ancient", art.quarkSets(), sets);

		Map<String, Path> cherry = new HashMap<>(kitFiles(kit.resolve("cherry_set"), "assets/creativedelight/textures/"));
		for (String face : List.of("side", "top", "bottom"))
			cherry.put("assets/creativedelight/textures/block/cherry_composter_" + face + ".png", kit.resolve("composter_" + face + "/cherry.png"));
		cherry.put("assets/farmersdelight/textures/block/cherry_cutting_board.png", kit.resolve("cutting_board/cherry.png"));
		cherry.put("assets/barbequesdelight/textures/block/cherry_tray.png", kit.resolve("tray/cherry.png"));
		compare("cherry", art.cherry(), cherry);

		Map<String, Path> racks = new HashMap<>();
		for (String kind : List.of("spice_rack", "tool_rack"))
			kitFiles(kit.resolve(kind), "").forEach((name, file) ->
					racks.put("assets/creativedelight/textures/block/rack/" + name.replace(".png", "") + "_" + kind + ".png", file));
		racks.putAll(kitFiles(kit.resolve("fruit_basket"), "assets/creativedelight/textures/block/fruit_basket/"));
		compare("racks and baskets", art.racks(), racks);
		check(missing.isEmpty(), "sources not found: " + missing);

		order("bottom", List.of("creativedelight_wood_art", "x", "vanilla", "mod_resources", "file/a.zip"));
		order("top", List.of("x", "vanilla", "mod_resources", "file/a.zip", "creativedelight_wood_art"));
		order("in place", List.of("x", "vanilla", "mod_resources", "creativedelight_wood_art", "file/a.zip"));
		List<String> both = List.of("vanilla", "mod_resources", "creativedelight_wood_art", "creativedelight_crop_art", "file/a.zip");
		check(WoodArt.place(List.of("creativedelight_crop_art", "vanilla", "mod_resources", "file/a.zip", "creativedelight_wood_art"), s -> s).equals(both), "both packs");
		check(WoodArt.place(both, s -> s).equals(both), "both packs in place");
		List<String> without = List.of("vanilla", "file/a.zip");
		check(WoodArt.place(without, s -> s) == without, "a list without the pack must stay as it is");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " of " + checks + " FAILED");
	}

	private static void order(String what, List<String> packs) {
		check(WoodArt.place(packs, s -> s).equals(List.of("x", "vanilla", "mod_resources", "creativedelight_wood_art", "file/a.zip")), "pack order, " + what);
	}

	private static Map<String, Path> kitFiles(Path folder, String prefix) throws IOException {
		Map<String, Path> out = new HashMap<>();
		try (Stream<Path> files = Files.walk(folder)) {
			files.filter(Files::isRegularFile).forEach(f -> out.put(prefix + folder.relativize(f).toString().replace('\\', '/'), f));
		}
		return out;
	}

	private static void compare(String what, Map<String, byte[]> made, Map<String, Path> wanted) throws IOException {
		check(new TreeSet<>(made.keySet()).equals(new TreeSet<>(wanted.keySet())), what + ": other files than the kit's: " + diff(made, wanted));
		for (Map.Entry<String, byte[]> e : made.entrySet()) {
			Path file = wanted.get(e.getKey());
			if (file == null) continue;
			BufferedImage a = Recolour.read(e.getValue()), b = Recolour.read(Files.readAllBytes(file));
			int off = 0, ties = 0;
			boolean size = a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight();
			for (int y = 0; size && y < a.getHeight(); y++)
				for (int x = 0; x < a.getWidth(); x++) {
					int p = a.getRGB(x, y), q = b.getRGB(x, y);
					if (p == q || p >>> 24 == 0 && q >>> 24 == 0) continue;
					if (e.getKey().contains("/treated_wood_") && p >>> 24 == q >>> 24 && brightness(p) == brightness(q)) ties++;
					else off++;
				}
			check(size && off == 0, e.getKey() + (size ? ": " + off + " pixels differ" : ": other size"));
			if (ties > 0) System.out.println(e.getKey() + ": " + ties + " pixels take another color of the same brightness");
		}
		System.out.println(what + ": " + made.size() + " textures compared");
	}

	private static int brightness(int c) {
		return (c >> 16 & 0xFF) + (c >> 8 & 0xFF) + (c & 0xFF);
	}

	private static String diff(Map<String, byte[]> made, Map<String, Path> wanted) {
		TreeSet<String> out = new TreeSet<>(made.keySet());
		out.removeAll(wanted.keySet());
		TreeSet<String> left = new TreeSet<>(wanted.keySet());
		left.removeAll(made.keySet());
		return "only made " + out + ", only in the kit " + left;
	}
}
