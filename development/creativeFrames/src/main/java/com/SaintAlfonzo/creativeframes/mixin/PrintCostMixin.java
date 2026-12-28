// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.schematic.FrameSchematics;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Asks for what {@link PrintPartsMixin} prints on top. */
@Mixin(value = ItemRequirement.class, remap = false)
public abstract class PrintCostMixin {

	@Inject(method = "of(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lcom/simibubi/create/content/schematics/requirement/ItemRequirement;", at = @At("RETURN"), cancellable = true)
	private static void creativeframes$cost(BlockState state, BlockEntity be, CallbackInfoReturnable<ItemRequirement> cir) {
		if (be != null) cir.setReturnValue(FrameSchematics.cost(cir.getReturnValue(), state, be));
	}
}
