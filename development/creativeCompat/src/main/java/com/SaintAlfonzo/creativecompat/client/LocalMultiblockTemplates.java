// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.CreativeCompat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Multiblock layouts from the client's own files: the pack's {@code kubejs/data} first, as on the server, then the jar
 * of the mod the layout belongs to. Used by {@code IeClientTemplateMixin} until the server has sent its copy.
 */
public final class LocalMultiblockTemplates {

	private LocalMultiblockTemplates() {}

	/** The layout, or null when neither place has a readable file. */
	public static StructureTemplate read(ResourceLocation loc) {
		String file = "data/" + loc.getNamespace() + "/structures/" + loc.getPath() + ".nbt";
		Path path = FMLPaths.GAMEDIR.get().resolve("kubejs").resolve(file);
		if (!Files.exists(path)) {
			var mod = ModList.get().getModFileById(loc.getNamespace());
			if (mod == null) return null;
			path = mod.getFile().findResource(file.split("/"));
			if (!Files.exists(path)) return null;
		}
		try (InputStream in = Files.newInputStream(path)) {
			StructureTemplate template = new StructureTemplate();
			template.load(NbtIo.readCompressed(in));
			return template;
		} catch (IOException e) {
			CreativeCompat.LOGGER.warn("Multiblock layout {} could not be read: {}", loc, e.toString());
			return null;
		}
	}
}
