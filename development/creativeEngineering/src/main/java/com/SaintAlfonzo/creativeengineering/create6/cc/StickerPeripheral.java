// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.content.contraptions.chassis.StickerBlock;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;

import dan200.computercraft.api.lua.LuaFunction;
import net.minecraft.world.level.block.state.BlockState;

/** From Create 6's StickerPeripheral (MIT). */
public final class StickerPeripheral extends SyncedPeripheral<StickerBlockEntity> {
	StickerPeripheral(StickerBlockEntity sticker) {
		super(sticker);
	}

	@LuaFunction
	public final boolean isExtended() {
		return blockEntity.isBlockStateExtended();
	}

	@LuaFunction(mainThread = true)
	public final boolean isAttachedToBlock() {
		return blockEntity.isBlockStateExtended() && blockEntity.isAttachedToBlock();
	}

	@LuaFunction(mainThread = true)
	public final boolean extend() {
		return set(true);
	}

	@LuaFunction(mainThread = true)
	public final boolean retract() {
		return set(false);
	}

	@LuaFunction(mainThread = true)
	public final boolean toggle() {
		return set(!blockEntity.isBlockStateExtended());
	}

	private boolean set(boolean extended) {
		BlockState state = blockEntity.getBlockState();
		if (blockEntity.isRemoved() || !(state.getBlock() instanceof StickerBlock) || state.getValue(StickerBlock.EXTENDED) == extended) return false;
		blockEntity.getLevel().setBlock(blockEntity.getBlockPos(), state.setValue(StickerBlock.EXTENDED, extended), 2);
		return true;
	}

	@Override
	public String getType() {
		return "Create_Sticker";
	}
}
