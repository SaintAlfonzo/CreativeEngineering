// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.trees;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per level: the day each fruit tree last grew a branch, by the tree's lowest log ({@link FruitTreeGrowth}). Saved as
 * {@code data/creativedelight_fruit_trees.dat}. A tree not seen for {@link #FORGET_DAYS} is dropped on load and starts
 * over as a new one.
 */
public final class FruitTreeDays extends SavedData {

	private static final String NAME = "creativedelight_fruit_trees";
	private static final long FORGET_DAYS = 400;
	private static final int MAX_CELLS = 50_000;
	static final long NONE = Long.MIN_VALUE;

	private final Long2LongOpenHashMap days = new Long2LongOpenHashMap();
	/** Not saved: 8x8x8 cell and tree kind -> the day time before which its leaves skip the tree search. */
	private final Long2LongOpenHashMap nextCheck = new Long2LongOpenHashMap();

	private FruitTreeDays() {
		days.defaultReturnValue(NONE);
		nextCheck.defaultReturnValue(NONE);
	}

	public static FruitTreeDays of(ServerLevel level) {
		long today = FruitTreeGrowth.day(level);
		return level.getDataStorage().computeIfAbsent(tag -> load(tag, today), FruitTreeDays::new, NAME);
	}

	private static FruitTreeDays load(CompoundTag tag, long today) {
		FruitTreeDays data = new FruitTreeDays();
		long[] bases = tag.getLongArray("bases");
		long[] last = tag.getLongArray("days");
		for (int i = 0; i < bases.length && i < last.length; i++) {
			if (today - last[i] <= FORGET_DAYS) data.days.put(bases[i], last[i]);
		}
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		long[] bases = new long[days.size()];
		long[] last = new long[days.size()];
		int i = 0;
		for (var e : days.long2LongEntrySet()) {
			bases[i] = e.getLongKey();
			last[i++] = e.getLongValue();
		}
		tag.putLongArray("bases", bases);
		tag.putLongArray("days", last);
		return tag;
	}

	/** The day this tree last grew, or {@link #NONE}. */
	long last(BlockPos base) {
		return days.get(base.asLong());
	}

	void grew(BlockPos base, long day) {
		days.put(base.asLong(), day);
		setDirty();
	}

	private static long cell(BlockPos pos, FruitTrees.Tree tree) {
		return BlockPos.asLong(pos.getX() >> 3, pos.getY() >> 3, pos.getZ() >> 3) * 31L + tree.index();
	}

	/** Whether leaves of this cell may look for their tree now. A clock set back by more than a day asks again. */
	boolean due(BlockPos pos, FruitTrees.Tree tree, long now) {
		long next = nextCheck.get(cell(pos, tree));
		return next == NONE || now >= next || next - now > 24000L;
	}

	void checkAgainAt(BlockPos pos, FruitTrees.Tree tree, long time) {
		if (nextCheck.size() >= MAX_CELLS) nextCheck.clear();
		nextCheck.put(cell(pos, tree), time);
	}
}
