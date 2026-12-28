// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.glass.GlassMarks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Supplementaries' thrown bricks leave waxed glass whole (row temperature #148). */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.entities.ThrowableBrickEntity", remap = false)
public abstract class SuppBrickWaxMixin {

	@Inject(method = "breakGlass", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$waxed(BlockPos pos, int chance, CallbackInfo ci) {
		if (((Entity) (Object) this).level instanceof ServerLevel level && GlassMarks.waxed(level, pos)) ci.cancel();
	}
}
