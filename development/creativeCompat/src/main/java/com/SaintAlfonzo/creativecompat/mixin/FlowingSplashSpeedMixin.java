// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.FlowingSplash;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.particle.WaterDropParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Splash particles on flowing water start slower and so rise less ({@link FlowingSplash}); every other splash is unchanged. */
@Mixin(SplashParticle.class)
public abstract class FlowingSplashSpeedMixin extends WaterDropParticle {

	protected FlowingSplashSpeedMixin(ClientLevel level, double x, double y, double z) {
		super(level, x, y, z);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void creativecompat$slow(CallbackInfo ci) {
		if (!FlowingSplash.active) return;
		double speed = FlowingSplash.speed();
		this.xd *= speed;
		this.yd *= speed;
		this.zd *= speed;
	}
}
