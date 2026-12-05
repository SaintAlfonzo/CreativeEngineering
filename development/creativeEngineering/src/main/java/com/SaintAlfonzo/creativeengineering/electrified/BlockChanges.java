// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Entry point of {@code mixin/ServerLevelBlockChangeMixin}. */
public final class BlockChanges {

	private BlockChanges() {}

	public static void changed(ServerLevel level, BlockPos pos, BlockState now) {
		if (level.getServer().isSameThread()) RowData.get(level).changed(level, pos, now);
	}
}
