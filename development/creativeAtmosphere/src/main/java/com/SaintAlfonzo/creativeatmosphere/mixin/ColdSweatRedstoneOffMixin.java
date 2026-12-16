// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.momosoftworks.coldsweat.common.blockentity.HearthBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Hearth, Boiler and Icebox run by themselves (Cold Sweat's automatic mode, config/coldsweat/world.toml) and any
 * redstone signal turns them off (ruling R19, row temperature #41): HEAD of
 * {@code HearthBlockEntity#getInsulationFor(double, double, double)}, what one player inside gets. In automatic mode fuel
 * burns only for a player who gets something, so a signal also saves the fuel. Applies only with Cold Sweat.
 */
@Mixin(value = HearthBlockEntity.class, remap = false)
public abstract class ColdSweatRedstoneOffMixin {

	@Inject(method = "getInsulationFor(DDD)Lcom/momosoftworks/coldsweat/common/blockentity/HearthBlockEntity$Insulation;",
			at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$signalTurnsOff(double temp, double min, double max,
			CallbackInfoReturnable<HearthBlockEntity.Insulation> cir) {
		BlockEntity be = (BlockEntity) (Object) this;
		if (be.getLevel() != null && be.getLevel().hasNeighborSignal(be.getBlockPos())) cir.setReturnValue(HearthBlockEntity.Insulation.NONE);
	}
}
