// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import net.minecraft.world.level.ChunkPos;

/** The drawn tracks, one ABGR pixel per block column, in square sections. A pixel's alpha is the track's height. */
final class TrainMapPixels {
	/** Blocks on a side of a section. */
	static final int SIZE = 128;
	private static final int BITS = 7;

	private final Long2ObjectMap<int[]> sections = new Long2ObjectOpenHashMap<>();

	/** Sections by {@link ChunkPos#asLong(int, int)} of their place. */
	Long2ObjectMap<int[]> sections() {
		return sections;
	}

	private static int index(int x, int z) {
		return (z & SIZE - 1) << BITS | x & SIZE - 1;
	}

	void set(int x, int z, int color) {
		sections.computeIfAbsent(ChunkPos.asLong(x >> BITS, z >> BITS), key -> new int[SIZE * SIZE])[index(x, z)] = color;
	}

	/** Both corners included. */
	void fill(int x1, int z1, int x2, int z2, int color) {
		for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) set(x, z, color);
	}

	int get(int x, int z) {
		int[] section = sections.get(ChunkPos.asLong(x >> BITS, z >> BITS));
		return section == null ? 0 : section[index(x, z)];
	}

	boolean isEmpty(int x, int z) {
		return get(x, z) == 0;
	}

	/** Whether the pixel has this color, at any height. */
	boolean is(int x, int z, int color) {
		return rgb(get(x, z)) == rgb(color);
	}

	/** The height of the track at a pixel; 0 on the black outline and off the tracks. */
	int heightAt(int x, int z) {
		int pixel = get(x, z);
		return rgb(pixel) == 0 ? 0 : pixel >>> 24;
	}

	static int rgb(int color) {
		return color & 0xFFFFFF;
	}

	static int withHeight(int height, int color) {
		return height << 24 | rgb(color);
	}
}
