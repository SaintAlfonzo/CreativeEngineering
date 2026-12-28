// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.effect.PhantomRules;

import net.minecraft.world.level.levelgen.PhantomSpawner;

/**
 * Phantoms come after a longer time without sleep ([phantoms] insomniaMultiplier, TODO mob-and-block-tweaks #14).
 * {@code PhantomSpawner.tick} ({@code m_7995_}) clamps the player's Time Since Rest ({@code Mth.clamp}, {@code m_14045_},
 * its only call there) and rolls it against a fixed 72000; the value goes in divided. The statistic itself is untouched.
 */
@Mixin(PhantomSpawner.class)
public abstract class PhantomSpawnerRestMixin {

	@ModifyArg(method = "m_7995_", remap = false, index = 0,
			at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraft/util/Mth;m_14045_(III)I"))
	private int creativecommon$longerInsomnia(int ticksSinceRest) {
		return PhantomRules.spawnerRest(ticksSinceRest, CommonConfig.PHANTOMS.insomniaMultiplier.get());
	}
}
