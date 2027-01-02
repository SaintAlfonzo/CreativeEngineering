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
	/** Blocks from bottom to top: y -64 to 384 (RIV-150). */
	public static final int HEIGHT = 448;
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
			m.put("data/" + CreativePreview.ID + "/dimension/" + n + ".json", ("{\"type\":\"" + CreativePreview.ID + ":tall\",\"generator\":{\"type\":\""
					+ CreativePreview.ID + ":world\",\"settings\":\"minecraft:overworld\",\"world\":\"" + n + "\"}}").getBytes(StandardCharsets.UTF_8));
		m.put("data/" + CreativePreview.ID + "/dimension_type/tall.json", ("{\"ultrawarm\":false,\"natural\":true,\"piglin_safe\":false,\"respawn_anchor_works\":false,\"bed_works\":true,\"has_raids\":true,"
				+ "\"has_skylight\":true,\"has_ceiling\":false,\"coordinate_scale\":1.0,\"ambient_light\":0.0,\"logical_height\":" + HEIGHT + ",\"effects\":\"minecraft:overworld\",\"infiniburn\":\"#minecraft:infiniburn_overworld\","
				+ "\"min_y\":-64,\"height\":" + HEIGHT + ",\"monster_spawn_light_level\":0,\"monster_spawn_block_light_limit\":0}").getBytes(StandardCharsets.UTF_8));
		if (!ALL.isEmpty())      // the place to wait in: nothing at all, whatever other packs make of the overworld (RIV-154)
			m.put("data/minecraft/dimension/overworld.json", "{\"type\":\"minecraft:overworld\",\"generator\":{\"type\":\"minecraft:flat\",\"settings\":{\"biome\":\"minecraft:the_void\",\"lakes\":false,\"features\":false,\"layers\":[],\"structure_overrides\":[]}}}".getBytes(StandardCharsets.UTF_8));
		return m;
	}
}
