// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.util.List;

import net.minecraft.core.BlockPos;

/**
 * Distance limit for the game's own structure search while a map runs it on this thread (mixin ChunkGeneratorLimitMixin).
 * The game's radius counts steps of the structure set's spacing (100 steps of a monument are 51,200 blocks) and its walk
 * ends at the first ring with a hit, so a result cut off afterwards could hide a nearer one. Here every candidate too
 * far away, or in an area the map has searched before, is skipped before its chunk is loaded.
 */
public final class SearchLimit {

	private static final ThreadLocal<SearchLimit> CURRENT = new ThreadLocal<>();

	private final BlockPos from;
	private final int blocks;
	private final List<SearchedArea> searched;
	private final long end;
	private boolean cut;

	private SearchLimit(BlockPos from, int blocks, List<SearchedArea> searched, long end) {
		this.from = from;
		this.blocks = blocks;
		this.searched = searched;
		this.end = end;
	}

	/** {@code nanos}: how long the search may take, 0 for no limit of our own. Close with {@link #close()}. */
	static SearchLimit open(BlockPos from, int blocks, List<SearchedArea> searched, long nanos) {
		SearchLimit limit = new SearchLimit(from, blocks, searched, nanos > 0 ? System.nanoTime() + nanos : 0);
		CURRENT.set(limit);
		return limit;
	}

	static void close() { CURRENT.remove(); }

	/** The limit of the search on this thread, or null. */
	public static SearchLimit current() { return CURRENT.get(); }

	/** The search on this thread ends early: finding nothing proves nothing. Also called by Creative Worldgen's own deadline. */
	public static void cutShort() {
		SearchLimit limit = CURRENT.get();
		if (limit != null) limit.cut = true;
	}

	boolean wasCut() { return cut || Thread.currentThread().isInterrupted(); }

	/** Whether a start here is worth a look: its wanted part may lie up to {@link SearchedArea#MARGIN} away. */
	public boolean wants(BlockPos start) {
		if (cut) return false;
		if (end != 0 && System.nanoTime() > end) {
			cut = true;
			return false;
		}
		double reach = (double) blocks + SearchedArea.MARGIN;
		return flat(start, from) <= reach * reach && searched.stream().noneMatch(a -> a.holds(start.getX(), start.getZ()));
	}

	public boolean reaches(BlockPos found) { return flat(found, from) <= (double) blocks * blocks; }

	static double flat(BlockPos a, BlockPos b) {
		double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
		return dx * dx + dz * dz;
	}
}
