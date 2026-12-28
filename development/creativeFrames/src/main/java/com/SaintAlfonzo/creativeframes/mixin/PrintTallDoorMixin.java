// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.schematic.FrameSchematics;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Schematicannon prints a tall framed door as one door. */
@Mixin(value = SchematicannonBlockEntity.class, remap = false)
public abstract class PrintTallDoorMixin {

	@Shadow
	public int replaceMode;
	@Shadow
	public boolean replaceBlockEntities;

	@Inject(method = "shouldPlace", at = @At("HEAD"), cancellable = true)
	private void creativeframes$room(BlockPos pos, BlockState state, BlockEntity be, BlockState there, BlockState other, boolean cube, CallbackInfoReturnable<Boolean> cir) {
		if (FrameSchematics.printedByLowest(state)
				|| !FrameSchematics.roomAbove(((BlockEntity) (Object) this).getLevel(), pos, state, replaceMode, replaceBlockEntities)) cir.setReturnValue(false);
	}
}
