// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.SoapyAir;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create's fans wash the blocks behind a wet sponge beside a soap block ({@link SoapyAir}); items go through SoapyWashingType. */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class CreateFanSoapyAirMixin {

	@Shadow @Final public IAirCurrentSource source;
	@Shadow public Direction direction;
	@Shadow public boolean pushing;
	@Shadow public float maxDistance;

	@Inject(method = "tick", at = @At("TAIL"), remap = false)
	private void creativecompat$wash(CallbackInfo ci) {
		Level level = source.getAirCurrentWorld();
		if (level == null || level.isClientSide || direction == null || !pushing) return;
		SoapyAir.blow(level, source.getAirCurrentPos(), direction, (int) maxDistance, false);
	}
}
