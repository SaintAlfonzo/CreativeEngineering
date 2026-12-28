// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Blocky Siege's cannon, mortar and giant cannon count their fuse down in a block tick that the block schedules when it is
 * placed and then again in every tick. World generation places blocks without that first tick, so the weapons of ships and
 * camps took the flint and steel, burned and never fired (mod-integration #215). Called after the mod has handled a click
 * or a redstone signal: a lit weapon without a pending tick gets one, and it keeps itself going from there.
 */
public final class SiegeFuse {

	private SiegeFuse() {}

	public static void lit(LevelAccessor world, double x, double y, double z) {
		if (!(world instanceof ServerLevel level)) return;
		BlockPos pos = new BlockPos(x, y, z);
		BlockEntity weapon = level.getBlockEntity(pos);
		if (weapon == null || !weapon.getPersistentData().getBoolean("firing")) return;
		Block block = weapon.getBlockState().getBlock();
		if (!level.getBlockTicks().hasScheduledTick(pos, block)) level.scheduleTick(pos, block, 1);
	}
}
