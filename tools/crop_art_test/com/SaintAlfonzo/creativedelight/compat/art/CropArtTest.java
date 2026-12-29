// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.art;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.zip.CRC32;

/**
 * Crop looks built from Fancy Crops 1.2 and from vanilla (B132). The checksums are those of the seven approved textures that
 * used to ship; args: vanilla client jar, Fancy Crops zip (may be absent), Vintage and Delightful member resources, [folder
 * to write the results to].
 */
public final class CropArtTest {

	private static final Map<String, Long> APPROVED = new TreeMap<>(Map.of(
			"fruitsdelight/textures/block/attached_cantaloupe_stem.png", 1638410898L,
			"fruitsdelight/textures/block/cantaloupe_stem.png", 2924004740L,
			"vintagedelight/textures/block/oat_stage0.png", 4268153155L,
			"vintagedelight/textures/block/oat_stage7.png", 1458020315L,
			"vintagedelight/textures/block/oat_stage7a.png", 1227007583L,
			"vintagedelight/textures/block/oat_stage7b.png", 2581589875L,
			"delightful/textures/block/mini_pumpkin_plant.png", 2960568842L
	));
	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (ok) return;
		fails++;
		System.out.println("FAIL " + what);
	}

	/** Visible pixels and size only: a PNG writer may drop the color of empty ones. */
	private static long sum(byte[] png) throws IOException {
		BufferedImage i = Recolour.read(png);
		CRC32 crc = new CRC32();
		crc.update((i.getWidth() + "x" + i.getHeight()).getBytes(StandardCharsets.UTF_8));
		for (int y = 0; y < i.getHeight(); y++) {
			for (int x = 0; x < i.getWidth(); x++) {
				int c = i.getRGB(x, y);
				if (c >>> 24 == 0) c = 0;
				for (int s = 24; s >= 0; s -= 8) crc.update(c >>> s);
			}
		}
		return crc.getValue();
	}

	private static Function<String, byte[]> in(Path... roots) {
		return path -> {
			for (Path root : roots) {
				Path file = root.resolve(path);
				try {
					if (Files.isRegularFile(file)) return Files.readAllBytes(file);
				} catch (IOException e) {
					throw new IllegalStateException(e);
				}
			}
			return null;
		};
	}

	public static void main(String[] args) throws IOException {
		if (args[0].equals("sum")) {
			for (int i = 1; i < args.length; i++) System.out.println(args[i] + " " + sum(Files.readAllBytes(Path.of(args[i]))));
			return;
		}
		Function<String, byte[]> mods = in(Path.of(args[2]), Path.of(args[3]));
		CropArtRecipes.Crops all = new CropArtRecipes.Crops(true, true, true);
		try (FileSystem jar = FileSystems.newFileSystem(Path.of(args[0]))) {
			Map<String, byte[]> vanilla = CropArtRecipes.build(all, in(jar.getPath("/")), false, mods);
			complete("vanilla", vanilla);
			write(args, "vanilla", vanilla);
			check(new String(vanilla.get("assets/vintagedelight/models/block/tall_oat_crop.json"), StandardCharsets.UTF_8).contains("minecraft:block/crop"),
					"ripe oats without Fancy Crops use the vanilla crop model");
			check(CropArtRecipes.build(new CropArtRecipes.Crops(false, false, true), in(jar.getPath("/")), false, mods).size() == 1,
					"nothing is made for a crop that is not in the game");
		}
		Path fancy = Path.of(args[1]);
		if (Files.isRegularFile(fancy)) {
			try (FileSystem zip = FileSystems.newFileSystem(fancy)) {
				Map<String, byte[]> made = CropArtRecipes.build(all, in(zip.getPath("/")), true, mods);
				complete("Fancy Crops", made);
				write(args, "fancy", made);
				for (Map.Entry<String, Long> e : APPROVED.entrySet()) {
					check(sum(made.get("assets/" + e.getKey())) == e.getValue(), "the approved look: " + e.getKey());
				}
			}
		} else {
			System.out.println("SKIP no Fancy Crops zip: the approved looks are not compared");
		}
		try {
			CropArtRecipes.build(all, path -> null, true, mods);
			check(false, "a copy without the files must fail as a whole");
		} catch (IOException e) {
			check(true, "");
		}
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}

	private static void complete(String what, Map<String, byte[]> files) {
		check(files.size() == 17, what + ": 7 textures and 10 models, not " + files.size());
		files.forEach((path, bytes) -> {
			if (path.endsWith(".json")) check(!new String(bytes, StandardCharsets.UTF_8).contains("tintindex"), what + ": no tint in " + path);
		});
	}

	private static void write(String[] args, String name, Map<String, byte[]> files) throws IOException {
		if (args.length < 5) return;
		for (Map.Entry<String, byte[]> e : files.entrySet()) {
			Path to = Path.of(args[4], name, e.getKey());
			Files.createDirectories(to.getParent());
			Files.write(to, e.getValue());
		}
	}
}
