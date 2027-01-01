// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The world files in {@code <game folder>/creativepreview/}; each one is the dimension {@code creativepreview:<name>}. */
public final class PreviewWorlds {
	private static final Map<String, PreviewWorld> ALL = new LinkedHashMap<>();

	private PreviewWorlds() {
	}

	static void load() {
		Path dir = FMLPaths.GAMEDIR.get().resolve(CreativePreview.ID);
		if (!Files.isDirectory(dir)) return;
		List<Path> files;
		try (var s = Files.list(dir)) {
			files = s.filter(p -> p.toString().endsWith(".zip")).sorted().toList();
		} catch (IOException e) {
			throw new IllegalStateException("Creative Preview cannot read its world files", e);
		}
		for (Path p : files) {
			try {
				PreviewWorld w = new PreviewWorld(p);
				ALL.put(w.name, w);
				CreativePreview.LOG.info("world {}: seed {}, {} chunks, {} lakes above sea level", w.name, w.seed, w.chunks, w.lakes.size());
			} catch (IOException | RuntimeException e) {
				throw new IllegalStateException("Creative Preview cannot read " + p.getFileName(), e);
			}
		}
	}

	public static Map<String, PreviewWorld> all() {
		return ALL;
	}

	@Nullable
	public static PreviewWorld get(String name) {
		return ALL.get(name);
	}

	@Nullable
	public static PreviewWorld of(ResourceKey<Level> dimension) {
		ResourceLocation id = dimension.location();
		return id.getNamespace().equals(CreativePreview.ID) ? ALL.get(id.getPath()) : null;
	}

	public static ResourceKey<Level> key(String name) {
		return ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation(CreativePreview.ID, name));
	}

	/** One dimension file per world. */
	static Map<String, byte[]> dimensions() {
		Map<String, byte[]> m = new HashMap<>();
		for (String n : ALL.keySet())
			m.put("data/" + CreativePreview.ID + "/dimension/" + n + ".json", ("{\"type\":\"minecraft:overworld\",\"generator\":{\"type\":\""
					+ CreativePreview.ID + ":world\",\"settings\":\"minecraft:overworld\",\"world\":\"" + n + "\"}}").getBytes(StandardCharsets.UTF_8));
		return m;
	}
}
