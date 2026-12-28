// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMotion;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Head covered by a snow pile (plan_cold_sweat.md 6.2, ruling SN-H2; {@code blockrunner #26}): RETURN of
 * {@code Camera#getFluidInCamera} ({@code m_167685_}) answers powder snow when the camera is under the snow of a pile
 * cell, so the view is powder snow's (fog). No suffocation: pile cells have no collision over the head. Client only.
 */
@Mixin(value = Camera.class, remap = false)
public abstract class CameraSnowFogMixin {

	@Inject(method = "m_167685_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeatmosphere$snowCovered(CallbackInfoReturnable<FogType> cir) {
		if (cir.getReturnValue() != FogType.NONE) return;
		try {
			Camera camera = (Camera) (Object) this;
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null || !camera.isInitialized() || camera.isDetached()) return;
			if (SnowPileMotion.eyesCovered(mc.level, camera.getBlockPosition(), camera.getPosition().y)) {
				cir.setReturnValue(FogType.POWDER_SNOW);
			}
		} catch (Throwable t) {
			HookFaults.once("CameraSnowFogMixin", t);
		}
	}
}
