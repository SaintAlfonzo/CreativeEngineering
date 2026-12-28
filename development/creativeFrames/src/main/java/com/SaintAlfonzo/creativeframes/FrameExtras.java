// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The four values a framed block has and a copycat block has not: reinforced, glowing, intangible (walk-through) and a locked
 * shape. They live in the block entity's Forge data, which every copycat block entity saves and sends to the client.
 */
public final class FrameExtras {

	private FrameExtras() {}

	public static boolean get(BlockEntity be, String key) {
		if (be == null) return false;
		CompoundTag data = be.getPersistentData();
		return data.contains(FrameConverter.EXTRA) && data.getCompound(FrameConverter.EXTRA).getBoolean(key);
	}

	/** Sets the value, saves it, tells clients and, for glow, the light. Returns false when it was so already. */
	public static boolean set(BlockEntity be, String key, boolean value) {
		if (get(be, key) == value) return false;
		CompoundTag data = be.getPersistentData();
		CompoundTag extra = data.getCompound(FrameConverter.EXTRA);
		if (value) extra.putBoolean(key, true);
		else extra.remove(key);
		data.put(FrameConverter.EXTRA, extra);
		be.setChanged();
		if (be.getLevel() != null) {
			be.getLevel().sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), Block.UPDATE_ALL);
			if (key.equals(FrameConverter.GLOWING)) be.getLevel().getChunkSource().getLightEngine().checkBlock(be.getBlockPos());
		}
		return true;
	}
}
