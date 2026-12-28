// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.alexsmobs;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Drinking Fish Oil no longer gives Oiled (potions/effects #12); the rest of the drink is unchanged. */
@Pseudo
@Mixin(targets = "com.github.alexthe666.alexsmobs.item.ItemFishOil", remap = false)
public abstract class FishOilNoOiledMixin {

	@Redirect(method = "m_5922_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/entity/LivingEntity;m_7292_(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
	private boolean creativedelight$noOiled(LivingEntity drinker, MobEffectInstance oiled) {
		return false;
	}
}
