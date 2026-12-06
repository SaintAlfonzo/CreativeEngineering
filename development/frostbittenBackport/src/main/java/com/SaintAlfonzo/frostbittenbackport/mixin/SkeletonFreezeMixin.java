// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.mixin;

import com.SaintAlfonzo.frostbittenbackport.FBConfig;
import com.SaintAlfonzo.frostbittenbackport.conversion.PowderSnowConversion;
import net.minecraft.world.entity.monster.Skeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skeleton -> stray in powder snow with 26.4's rules (row {@code temperature #30}): a skeleton wearing any
 * freeze-immune armor piece (leather, the pack's warm clothing) does not start turning, and one that leaves the snow
 * (or puts such armor on) stops turning, its count reset. 1.19.2 kept going once started. Switch:
 * {@code [conversions] skeletonLeather}.
 */
@Mixin(Skeleton.class)
public abstract class SkeletonFreezeMixin {

	@Shadow private int inPowderSnowTime;

	private boolean frostbittenbackport$afflicted(Skeleton self) {
		return self.isInPowderSnow && !PowderSnowConversion.freezeImmuneArmor(self);
	}

	private static boolean frostbittenbackport$on() {
		try {
			return FBConfig.SKELETON_LEATHER.get();
		} catch (Throwable t) {
			return true;
		}
	}

	/** A running conversion stops when the skeleton is no longer afflicted. */
	@Inject(method = "tick", at = @At("HEAD"))
	private void frostbittenbackport$stopConversion(CallbackInfo ci) {
		Skeleton self = (Skeleton) (Object) this;
		if (self.level.isClientSide || !self.isFreezeConverting() || !frostbittenbackport$on()) return;
		if (!frostbittenbackport$afflicted(self)) {
			self.setFreezeConverting(false);
			inPowderSnowTime = -1;
		}
	}

	/** Armor keeps the count from starting. */
	@Redirect(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/monster/Skeleton;isInPowderSnow:Z"))
	private boolean frostbittenbackport$inSnow(Skeleton self) {
		if (!frostbittenbackport$on()) return self.isInPowderSnow;
		return frostbittenbackport$afflicted(self);
	}
}
