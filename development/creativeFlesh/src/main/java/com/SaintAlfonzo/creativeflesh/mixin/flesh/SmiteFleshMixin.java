// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.flesh;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.mob.FleshMobs;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.enchantment.DamageEnchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Smite counts flesh mobs as it counts the undead (plan_flesh_that_hates.md 3.2): {@code smiteBonusPerLevel} (2.5) per
 * level. {@code DamageEnchantment.type} 1 is Smite; {@code getDamageBonus} is {@code m_7335_}.
 */
@Mixin(value = DamageEnchantment.class, remap = false)
public abstract class SmiteFleshMixin {

	@Inject(method = "m_7335_", at = @At("HEAD"), cancellable = true, require = 1)
	private void creativeflesh$smiteFlesh(int level, MobType mobType, CallbackInfoReturnable<Float> cir) {
		if (mobType == FleshMobs.FLESH && ((DamageEnchantment) (Object) this).type == 1) {
			cir.setReturnValue(level * CFConfig.FLESH_MOBS.smiteBonusPerLevel.get().floatValue());
		}
	}
}
