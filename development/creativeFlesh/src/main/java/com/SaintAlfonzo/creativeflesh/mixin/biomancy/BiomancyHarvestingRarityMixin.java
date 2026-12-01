// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.github.elenterius.biomancy.enchantment.DespoilEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Harvesting ({@code biomancy:despoil}) is Uncommon, not Rare (plan_creative_flesh.md R15): the enchanting table weight
 * {@link Enchantment#getRarity} reports. Items, levels, costs and the Silk Touch clash stay upstream.
 */
@Mixin(value = Enchantment.class, remap = false)
public abstract class BiomancyHarvestingRarityMixin {

	@Inject(method = "m_44699_", at = @At("HEAD"), cancellable = true)
	private void creativeflesh$uncommon(CallbackInfoReturnable<Enchantment.Rarity> cir) {
		if ((Object) this instanceof DespoilEnchantment) cir.setReturnValue(Enchantment.Rarity.UNCOMMON);
	}
}
