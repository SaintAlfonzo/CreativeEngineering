// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.level.ChunkDataEvent;

/**
 * Per-chunk surface height for the underground line (plan_cold_sweat.md 2.5, row temperature #4): the average of the
 * chunk's 256 ground heights, taken when the chunk generates, before structures, trees and other features
 * ({@code mixin/ChunkGeneratorSurfaceMixin}, at the start of the features step, from the OCEAN_FLOOR_WG heightmap: the
 * ground, not water). It lives on the chunk object ({@code mixin/ChunkAccessSurfaceMixin}), is carried from the
 * ProtoChunk to the LevelChunk ({@code mixin/LevelChunkSurfaceMixin}) and is saved in the chunk's NBT ({@link #NBT}).
 *
 * Chunks generated before this existed get it on first use ({@link #get}): the lower of OCEAN_FLOOR (no water, but
 * leaves) and MOTION_BLOCKING_NO_LEAVES (no leaves, but water) per column, so neither trees nor seas lift it; player
 * builds already there do count. The chunk is then marked to be saved.
 */
public final class SurfaceHeights {

	private SurfaceHeights() {}

	/** Chunk NBT key (Level-wide data of the chunk, beside "Heightmaps"). */
	public static final String NBT = "creativeatmosphere_surface_y";
	/** The key before the merge into Creative Atmosphere. */
	private static final String OLD_NBT = "creativeelements_surface_y";
	public static final int UNKNOWN = Integer.MIN_VALUE;

	/** Added to ChunkAccess by mixin/ChunkAccessSurfaceMixin. */
	public interface Holder {
		int creativeatmosphere$surfaceY();

		void creativeatmosphere$setSurfaceY(int y);
	}

	private static Holder holder(ChunkAccess chunk) {
		if (chunk instanceof ImposterProtoChunk imposter) chunk = imposter.getWrapped();
		return (Holder) chunk;
	}

	/** mixin/ChunkGeneratorSurfaceMixin: the features step is about to run on this chunk. */
	public static void beforeFeatures(ChunkAccess chunk) {
		Holder h = holder(chunk);
		if (h.creativeatmosphere$surfaceY() != UNKNOWN) return;
		long sum = 0;
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				sum += chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
			}
		}
		h.creativeatmosphere$setSurfaceY((int) Math.round(sum / 256.0));
	}

	/** The chunk's surface height, worked out now for a chunk that has none (generated before this existed). */
	public static int get(LevelChunk chunk) {
		Holder h = holder(chunk);
		int y = h.creativeatmosphere$surfaceY();
		if (y != UNKNOWN) return y;
		long sum = 0;
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				sum += Math.min(chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z),
						chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
			}
		}
		y = (int) Math.round(sum / 256.0);
		h.creativeatmosphere$setSurfaceY(y);
		if (!chunk.getLevel().isClientSide) chunk.setUnsaved(true);
		return y;
	}

	/** The saved value, or {@link #UNKNOWN}. */
	public static int peek(ChunkAccess chunk) {
		return holder(chunk).creativeatmosphere$surfaceY();
	}

	public static void onSave(ChunkDataEvent.Save event) {
		int y = holder(event.getChunk()).creativeatmosphere$surfaceY();
		if (y != UNKNOWN) event.getData().putInt(NBT, y);
	}

	public static void onLoad(ChunkDataEvent.Load event) {
		if (event.getData().contains(NBT)) holder(event.getChunk()).creativeatmosphere$setSurfaceY(event.getData().getInt(NBT));
		else if (event.getData().contains(OLD_NBT)) holder(event.getChunk()).creativeatmosphere$setSurfaceY(event.getData().getInt(OLD_NBT));
	}
}
