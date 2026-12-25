// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.recolor;

import com.SaintAlfonzo.creativecommon.shared.BuiltInPacks;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Sprites recolored while the game loads, from art that may not be shared changed (rows metal-and-materials #3 and
 * structure-contents #7; plan_scratchpad_1214 R33, R98, D106): shape and colors come from the player's own installed
 * files, nothing of them is in our jars or written to disk. A missing file means the sprite keeps its own look, with one log
 * line. Client only.
 *
 * <p>The pack stands above the player's resource packs ({@link BuiltInPacks#addOnTop}): Updated Engineering is one of them
 * and has the same ingot paths.
 */
public final class RecolorPack {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String PACK_ID = "creativecommon_recolors";
	/** A player's file of this resource pack: {@code Updated_Engineering_v1.7.zip}. */
	private static final String UPDATED_ENGINEERING = "updated_engineering";
	private static final String IE_INGOT = "assets/immersiveengineering/textures/item/metal_ingot_";
	private static final String PHILIPS = "assets/philipsruins/textures/block/";

	/** The owner's color lists for Immersive Engineering's silver and nickel; the two darkest are left out. */
	static final int[] SILVER = {0x2f3944, 0x4d4c51, 0x6a6977, 0x777891, 0x8d91a6, 0x9eadcc, 0xc7d8e6, 0xccddf7, 0xf7f7f7};
	static final int[] NICKEL = {0x353535, 0x444135, 0x594b3c, 0x776c61, 0x918568, 0x8a8e77, 0xad9d8c, 0xc1b99b, 0xefd8c2};

	@FunctionalInterface
	private interface Art {
		/** The file's bytes, or null when the player does not have it. */
		@Nullable
		byte[] read() throws IOException;
	}

	@FunctionalInterface
	private interface Colors {
		@Nullable
		List<Integer> read() throws IOException;
	}

	/** One sprite: shown only with {@code mod}, at {@code path}. */
	private record Look(String mod, String path, String shapeFrom, Art shape, String colorsFrom, Colors colors, double preserve) {}

	private static final List<Look> LOOKS = List.of(
			new Look("projectred_core", "assets/projectred_core/textures/item/red_ingot.png",
					"Updated Engineering", () -> resourcePackFile(UPDATED_ENGINEERING, IE_INGOT + "electrum.png"),
					"ProjectRed", () -> colorsOf("projectred_core", "assets/projectred_core/textures/item/red_ingot.png"), 0.0),
			new Look("immersiveengineering", IE_INGOT + "silver.png",
					"Updated Engineering", () -> resourcePackFile(UPDATED_ENGINEERING, IE_INGOT + "silver.png"),
					"a list", () -> PaletteSwap.palette(SILVER, 2), 0.0),
			new Look("immersiveengineering", IE_INGOT + "nickel.png",
					"Updated Engineering", () -> resourcePackFile(UPDATED_ENGINEERING, IE_INGOT + "nickel.png"),
					"a list", () -> PaletteSwap.palette(NICKEL, 2), 0.0),
			new Look("philipsruins", PHILIPS + "chiseled_bone_bricks.png",
					"Philips Ruins", () -> BuiltInPacks.modFile("philipsruins", PHILIPS + "chiseled_bone_bricks.png"),
					"Philips Ruins", () -> colorsOf("philipsruins", PHILIPS + "fractured_bone_bricks.png"), 0.25));

	@Nullable private static Map<String, byte[]> files;

	private RecolorPack() {}

	/** From the mod constructor, on a client. */
	public static void register(IEventBus modBus) {
		modBus.addListener((AddPackFindersEvent event) -> BuiltInPacks.addOnTop(event, PACK_ID,
				"Sprites recolored from your installed mods and packs", RecolorPack::files));
	}

	/** Built once per game start, on the first read. */
	private static synchronized Map<String, byte[]> files() {
		if (files == null) files = build();
		return files;
	}

	private static Map<String, byte[]> build() {
		long start = System.nanoTime();
		Map<String, byte[]> out = new HashMap<>();
		for (Look look : LOOKS) {
			if (!ModList.get().isLoaded(look.mod())) continue;
			try {
				byte[] shape = look.shape().read();
				List<Integer> colors = look.colors().read();
				if (shape == null || colors == null || colors.isEmpty()) {
					LOGGER.info("[creativecommon] {} keeps its own look, no art in {}", look.path(), shape == null ? look.shapeFrom() : look.colorsFrom());
					continue;
				}
				out.put(look.path(), PaletteSwap.png(PaletteSwap.swap(PaletteSwap.read(shape), colors, look.preserve())));
			} catch (IOException | RuntimeException e) {
				LOGGER.warn("[creativecommon] {} keeps its own look: {}", look.path(), e.toString());
			}
		}
		LOGGER.info("[creativecommon] {} of {} recolored sprites made in {} ms", out.size(), LOOKS.size(),
				(System.nanoTime() - start) / 1_000_000);
		return out;
	}

	@Nullable
	private static List<Integer> colorsOf(String modId, String path) throws IOException {
		byte[] png = BuiltInPacks.modFile(modId, path);
		return png == null ? null : PaletteSwap.palette(PaletteSwap.read(png), 0);
	}

	/**
	 * One file of the player's resource pack (zip or folder) whose name starts with {@code packName}, or null. Read from the
	 * folder, so it does not matter whether the pack is turned on.
	 */
	@Nullable
	private static byte[] resourcePackFile(String packName, String path) throws IOException {
		Path folder = Minecraft.getInstance().getResourcePackDirectory().toPath();
		if (!Files.isDirectory(folder)) return null;
		try (DirectoryStream<Path> packs = Files.newDirectoryStream(folder)) {
			for (Path pack : packs) {
				if (!pack.getFileName().toString().toLowerCase(Locale.ROOT).replace(' ', '_').startsWith(packName)) continue;
				byte[] bytes = Files.isDirectory(pack) ? folderFile(pack, path) : zipFile(pack, path);
				if (bytes != null) return bytes;
			}
		}
		return null;
	}

	@Nullable
	private static byte[] folderFile(Path pack, String path) throws IOException {
		Path file = pack.resolve(path);
		return Files.isRegularFile(file) ? Files.readAllBytes(file) : null;
	}

	@Nullable
	private static byte[] zipFile(Path pack, String path) throws IOException {
		if (!pack.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip")) return null;
		try (ZipFile zip = new ZipFile(pack.toFile())) {
			ZipEntry entry = zip.getEntry(path);
			if (entry == null) return null;
			try (InputStream in = zip.getInputStream(entry)) {
				return in.readAllBytes();
			}
		}
	}
}
