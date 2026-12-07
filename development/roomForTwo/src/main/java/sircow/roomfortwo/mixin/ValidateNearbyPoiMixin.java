// SPDX-License-Identifier: GPL-3.0-only
// Room For Two fork (row room-for-two-fork #5): vanilla erases a villager's HOME (and frees the bed) when its bed is
// occupied while it is awake. A bed occupied only by the villager's partner (MCA couples sharing for the night) stays
// its home. MCA's ExtendedForgetCompletedPointOfInterestTask extends ValidateNearbyPoi, so this covers MCA villagers.
package sircow.roomfortwo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.ValidateNearbyPoi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sircow.roomfortwo.sleep.SleepPlanner;

@Mixin({ValidateNearbyPoi.class})
public class ValidateNearbyPoiMixin {
	@Inject(method = {"bedIsOccupied"}, at = {@At("RETURN")}, cancellable = true)
	private void roomfortwo$partnerInBed(ServerLevel level, BlockPos pos, LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && SleepPlanner.partnersOnly(level, pos, entity)) {
			cir.setReturnValue(false);
		}
	}
}
