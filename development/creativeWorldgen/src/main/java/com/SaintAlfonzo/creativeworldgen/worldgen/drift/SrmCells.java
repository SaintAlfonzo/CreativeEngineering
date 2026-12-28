// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.drift;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Snow! Real Magic snowy plants for drifts (WD-H3): a small plant on a drift column's own ground becomes a snow cell
 * holding the plant, with the cell's layers. Loaded only when Snow! Real Magic is (SnowDriftFeature checks first).
 */
final class SrmCells {
	private SrmCells() {}

	/** True when Snow! Real Magic can hold the plant in a snow cell. */
	static boolean canHold(BlockState plant) {
		return snownee.snow.Hooks.canContainState(plant);
	}

	/** True when Snow! Real Magic took the plant into a snow cell of {@code layers} (1 to 8). */
	static boolean hold(WorldGenLevel level, BlockPos pos, BlockState plant, int layers) {
		if (!snownee.snow.Hooks.canContainState(plant)) return false;
		return snownee.snow.Hooks.convert(level, pos.immutable(), plant, Math.max(1, Math.min(8, layers)), 2, true);
	}
}
