// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.art;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModList;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Client only. Reads what {@link CropArtRecipes} needs: Fancy Crops from the player's resourcepacks folder (on or off in the
 * resource pack screen, zip or folder), else vanilla. Served above the mods' own files, whose looks it replaces
 * (CompartmentPacks); built again on every resource reload, so a copy added later shows after F3+T.
 */
public final class CropArt {

	private CropArt() {}

	public static boolean wanted() {
		return ModList.get().isLoaded("fruitsdelight") || ModList.get().isLoaded("vintagedelight") || ModList.get().isLoaded("delightful");
	}

	public static Map<String, byte[]> files() {
		CropArtRecipes.Crops crops = new CropArtRecipes.Crops(ModList.get().isLoaded("fruitsdelight"),
				ModList.get().isLoaded("vintagedelight"), ModList.get().isLoaded("delightful"));
		Path copy = playersCopy(Minecraft.getInstance().getResourcePackDirectory().toPath());
		if (copy != null) {
			try {
				Map<String, byte[]> out = fromCopy(copy, crops);
				CreativeDelight.LOGGER.info("[crop art] {} files made from {}", out.size(), copy.getFileName());
				return out;
			} catch (IOException | RuntimeException e) {
				CreativeDelight.LOGGER.warn("[crop art] {} does not have the art of Fancy Crops 1.2, vanilla's is used: {}", copy.getFileName(), e.toString());
			}
		}
		try {
			Map<String, byte[]> out = CropArtRecipes.build(crops, CompartmentArt::file, false, CompartmentArt::file);
			CreativeDelight.LOGGER.info("[crop art] {} files made from vanilla", out.size());
			return out;
		} catch (IOException | RuntimeException e) {
			CreativeDelight.LOGGER.error("[crop art] not made", e);
			return Map.of();
		}
	}

	private static Map<String, byte[]> fromCopy(Path copy, CropArtRecipes.Crops crops) throws IOException {
		if (Files.isDirectory(copy)) return CropArtRecipes.build(crops, path -> read(copy.resolve(path)), true, CompartmentArt::file);
		try (FileSystem zip = FileSystems.newFileSystem(copy)) {
			return CropArtRecipes.build(crops, path -> read(zip.getPath(path)), true, CompartmentArt::file);
		}
	}

	private static byte[] read(Path file) {
		try {
			return Files.isRegularFile(file) ? Files.readAllBytes(file) : null;
		} catch (IOException e) {
			return null;
		}
	}

	/** By file name, else by what its pack.mcmeta says; null without one. */
	private static Path playersCopy(Path folder) {
		if (!Files.isDirectory(folder)) return null;
		try (Stream<Path> list = Files.list(folder)) {
			List<Path> packs = list.sorted().toList();
			for (Path pack : packs) {
				if (named(pack.getFileName().toString())) return pack;
			}
			for (Path pack : packs) {
				if (named(meta(pack))) return pack;
			}
		} catch (IOException e) {
			CreativeDelight.LOGGER.warn("[crop art] {}: {}", folder, e.toString());
		}
		return null;
	}

	private static boolean named(String text) {
		return text.toLowerCase(Locale.ROOT).replaceAll("[ _-]", "").contains("fancycrops");
	}

	private static String meta(Path pack) {
		byte[] meta = null;
		if (Files.isDirectory(pack)) {
			meta = read(pack.resolve("pack.mcmeta"));
		} else if (pack.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip")) {
			try (FileSystem zip = FileSystems.newFileSystem(pack)) {
				meta = read(zip.getPath("pack.mcmeta"));
			} catch (IOException | RuntimeException e) {
				return "";
			}
		}
		return meta == null ? "" : new String(meta, StandardCharsets.UTF_8);
	}
}
