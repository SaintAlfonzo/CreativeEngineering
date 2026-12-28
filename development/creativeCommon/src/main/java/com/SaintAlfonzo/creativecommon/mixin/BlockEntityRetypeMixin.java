// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.swap.BlockEntityRetype;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Every block entity built from a saved tag (chunks, pending chunk tags, contraptions) goes through
 * {@code BlockEntity.loadStatic}. The tag's type id is corrected first when the block it sits on was cut and swapped
 * ({@link BlockEntityRetype}), so the contents of a cut chest or drawer are found by the oak block that replaced it.
 */
@Mixin(value = BlockEntity.class, remap = false)
public abstract class BlockEntityRetypeMixin {

	@ModifyVariable(method = "m_155241_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/block/entity/BlockEntity;", // loadStatic
			at = @At("HEAD"), argsOnly = true, remap = false)
	private static CompoundTag creativecommon$retypeCutBlocks(CompoundTag tag, BlockPos pos, BlockState state) {
		return BlockEntityRetype.onLoad(pos, state, tag);
	}
}
