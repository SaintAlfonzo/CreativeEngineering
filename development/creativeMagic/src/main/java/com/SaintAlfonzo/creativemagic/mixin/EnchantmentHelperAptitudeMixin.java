// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativemagic.mixin;

import com.SaintAlfonzo.creativemagic.dimension.EnchantingAptitude;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Adds the table player's Enchanting Aptitude to the item's enchantability in selectEnchantment (SRG m_220297_), only
 * while {@code EnchantmentMenuAptitudeMixin} runs a pick; loot and trades read the item's own value.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperAptitudeMixin {

	@Redirect(method = "m_220297_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentValue()I"))
	private static int creativemagic$aptitude(ItemStack stack) {
		return EnchantingAptitude.enchantability(stack.getEnchantmentValue());
	}
}
