// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import com.momosoftworks.coldsweat.common.blockentity.HearthBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.level.BlockEvent;

/**
 * Cold Sweat 2.4.5 reads a Hearth's, Boiler's or Icebox's smokestack only on the block entity's first tick, so one
 * placed (or broken) later never switches it on or off (CSW-04, CSW-40, CSW-67; ruling CS-173, rows temperature #41,
 * #58). This hook rechecks it when a block at, above or two above the block entity changes, through Cold Sweat's own
 * public {@code checkForSmokestack()}. Server side only; registered by {@link ColdSweatBridge} (Cold Sweat loaded).
 */
public final class SmokestackRecheck {

	private SmokestackRecheck() {}

	static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
		LevelAccessor acc = event.getLevel();
		if (acc.isClientSide() || !(acc instanceof Level level)) return;
		BlockPos pos = event.getPos();
		for (int dy = 0; dy <= 2; dy++) {
			BlockPos at = pos.below(dy);
			if (!level.isLoaded(at)) continue;
			BlockEntity be = level.getBlockEntity(at);
			if (be instanceof HearthBlockEntity hearth) hearth.checkForSmokestack();
		}
	}
}
