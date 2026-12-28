// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.schematic.FrameSchematics;
import com.simibubi.create.foundation.utility.BlockHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The lowest part of a framed door brings the inner blocks of the parts above it; copycat blocks keep glow, walk-through and reinforcement. */
@Mixin(value = BlockHelper.class, remap = false)
public abstract class PrintPartsMixin {

	@Inject(method = "prepareBlockEntityData", at = @At("RETURN"), cancellable = true)
	private static void creativeframes$take(BlockState state, BlockEntity be, CallbackInfoReturnable<CompoundTag> cir) {
		if (be != null) cir.setReturnValue(FrameSchematics.extend(cir.getReturnValue(), state, be));
	}

	@Inject(method = "placeSchematicBlock", at = @At("RETURN"))
	private static void creativeframes$place(Level level, BlockState state, BlockPos pos, ItemStack stack, CompoundTag data, CallbackInfo ci) {
		FrameSchematics.placeParts(level, state, pos, data);
	}
}
