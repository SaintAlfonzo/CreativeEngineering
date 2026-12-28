// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import com.SaintAlfonzo.creativecommon.CreativeCommon;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModFileInfo;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The tip files without a resource manager, for the server: the assets of every jar, the built-in packs of this one
 * ({@link LoadingTipPacks}) and the pack's {@code kubejs/assets/}. The same files the client reads, so each tip is
 * written once.
 */
final class TipSources {
	private static final Logger LOGGER = LogUtils.getLogger();
	static final String FOLDER = "loading_tips";

	private TipSources() {}

	static TipFiles.Result read() {
		Map<ResourceLocation, JsonElement> files = new HashMap<>();
		for (IModFileInfo mod : ModList.get().getModFiles()) addAssets(mod.getFile().findResource("assets"), files);
		for (String pack : LoadingTipPacks.folders()) {
			addAssets(ModList.get().getModFileById(CreativeCommon.MODID).getFile().findResource("resourcepacks", pack, "assets"), files);
		}
		addAssets(FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("assets"), files);
		return TipFiles.read(files);
	}

	/** Every {@code <namespace>/loading_tips/<name>.json} below an assets folder; a later folder wins, as in packs. */
	static void addAssets(Path assets, Map<ResourceLocation, JsonElement> files) {
		if (!Files.isDirectory(assets)) return;
		try (DirectoryStream<Path> namespaces = Files.newDirectoryStream(assets)) {
			for (Path namespace : namespaces) {
				Path folder = namespace.resolve(FOLDER);
				if (!Files.isDirectory(folder)) continue;
				try (DirectoryStream<Path> tips = Files.newDirectoryStream(folder)) { // no glob: jar file systems have no matcher
					for (Path file : tips) if (file.getFileName().toString().endsWith(".json")) add(namespace.getFileName().toString().replace("/", ""), file, files);
				}
			}
		} catch (IOException e) {
			LOGGER.warn("Loading tips: could not list {}: {}", assets, e.toString());
		}
	}

	private static void add(String namespace, Path file, Map<ResourceLocation, JsonElement> files) {
		String name = file.getFileName().toString();
		ResourceLocation id = ResourceLocation.tryParse(namespace + ":" + name.substring(0, name.length() - ".json".length()));
		if (id == null) return;
		try (Reader in = Files.newBufferedReader(file)) {
			files.put(id, JsonParser.parseReader(in));
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Loading tips: skipped {}: {}", id, e.toString());
		}
	}
}
