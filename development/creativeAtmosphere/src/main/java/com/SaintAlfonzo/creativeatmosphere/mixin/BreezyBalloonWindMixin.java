// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import codyhuh.breezy.common.entity.HotAirBalloonEntity;
import codyhuh.breezy.common.network.NewWindSavedData;
import com.SaintAlfonzo.creativeatmosphere.weather.BalloonWind;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Balloons fly twice as fast sideways in rain and three times in thunder ({@link BalloonWind}); the lift is unchanged. */
@Mixin(value = HotAirBalloonEntity.class, remap = false)
public abstract class BreezyBalloonWindMixin {

	@Inject(method = "getTargetDirection", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeatmosphere$weather(NewWindSavedData data, CallbackInfoReturnable<Vec3> cir) {
		try {
			int f = BalloonWind.factor(((HotAirBalloonEntity) (Object) this).level);
			if (f != 1) cir.setReturnValue(cir.getReturnValue().multiply(f, 1.0, f));
		} catch (Throwable t) {
			HookFaults.once("BreezyBalloonWindMixin", t);
		}
	}
}
