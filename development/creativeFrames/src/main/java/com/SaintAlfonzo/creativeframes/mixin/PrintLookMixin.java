// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.schematic.FrameSchematics;
import com.simibubi.create.compat.framedblocks.FramedBlocksInSchematics;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sign text, plant, framed item, target color and collapsed corners are printed, plant and item are asked for. */
@Mixin(value = FramedBlocksInSchematics.class, remap = false)
public abstract class PrintLookMixin {

	@Inject(method = "prepareBlockEntityData", at = @At("RETURN"))
	private static void creativeframes$look(BlockState state, BlockEntity be, CallbackInfoReturnable<CompoundTag> cir) {
		if (be != null && cir.getReturnValue() != null) FrameSchematics.keepLook(cir.getReturnValue(), be);
	}

	@Inject(method = "getRequiredItems", at = @At("RETURN"), cancellable = true)
	private static void creativeframes$cost(BlockState state, BlockEntity be, CallbackInfoReturnable<ItemRequirement> cir) {
		if (be != null) cir.setReturnValue(cir.getReturnValue().union(FrameSchematics.lookCost(be)));
	}
}
