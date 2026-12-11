// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.mixin;

import com.SaintAlfonzo.frostbittenbackport.worldgen.IceCaveBiomes;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The ice caves' extended parameter list on the overworld's multi-noise source ({@link IceCaveBiomes}; row {@code creative-split #8}). */
@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin implements IceCaveBiomes.Extended {
	@Shadow
	@Final
	private Climate.ParameterList<Holder<Biome>> parameters;

	@Unique
	private Climate.ParameterList<Holder<Biome>> frostbittenbackport$extended;

	@Override
	public Climate.ParameterList<Holder<Biome>> frostbittenbackport$parameters() {
		return parameters;
	}

	@Override
	public void frostbittenbackport$extend(Climate.ParameterList<Holder<Biome>> list) {
		frostbittenbackport$extended = list;
	}

	@Inject(method = "getNoiseBiome(Lnet/minecraft/world/level/biome/Climate$TargetPoint;)Lnet/minecraft/core/Holder;", at = @At("HEAD"), cancellable = true)
	private void frostbittenbackport$iceCaves(Climate.TargetPoint target, CallbackInfoReturnable<Holder<Biome>> cir) {
		if (frostbittenbackport$extended != null) cir.setReturnValue(frostbittenbackport$extended.findValue(target));
	}
}
