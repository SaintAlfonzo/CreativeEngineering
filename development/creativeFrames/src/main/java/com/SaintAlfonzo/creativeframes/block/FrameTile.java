// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import com.SaintAlfonzo.creativeframes.FrameRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.api.block.FramedBlockEntity;

/** The block entity of this mod's framed blocks: FramedBlocks' own, plus the key a netherite one is locked to. */
public class FrameTile extends FramedBlockEntity {

	private static final String PASSWORD = "Password";

	private String password;
	/** Clicks on a lead one so far; forgotten after a second. */
	int clicks;

	public FrameTile(BlockPos pos, BlockState state) {
		super(FrameRegistry.FRAME_TILE.get(), pos, state);
	}

	public String password() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
		setChanged();
	}

	@Override
	public void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		if (password != null) tag.putString(PASSWORD, password);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		password = tag.contains(PASSWORD) ? tag.getString(PASSWORD) : null;
	}

	/** A Blueprint copies the look, not the lock. */
	@Override
	public CompoundTag writeToBlueprint() {
		CompoundTag tag = super.writeToBlueprint();
		tag.remove(PASSWORD);
		return tag;
	}
}
