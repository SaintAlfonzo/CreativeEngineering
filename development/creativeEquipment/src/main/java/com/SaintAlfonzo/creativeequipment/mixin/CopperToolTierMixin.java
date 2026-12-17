// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.CEQTiers;
import cy.jdkdigital.everythingcopper.common.item.CopperAxeItem;
import cy.jdkdigital.everythingcopper.common.item.CopperHoeItem;
import cy.jdkdigital.everythingcopper.common.item.CopperPickaxeItem;
import cy.jdkdigital.everythingcopper.common.item.CopperShovelItem;
import cy.jdkdigital.everythingcopper.common.item.CopperSwordItem;
import cy.jdkdigital.everythingcopper.common.item.ICopperItem;
import net.minecraft.world.item.Tier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Everything Copper builds its five tools on {@link ICopperItem#COPPER_TIER} (mining level 2, speed 7, 180 uses, damage
 * bonus 1.8, enchantability 18). This swaps in {@link CEQTiers#COPPER} as the constructor's tier argument comes in. Any
 * other tier passed in is left alone.
 */
@Mixin({CopperSwordItem.class, CopperPickaxeItem.class, CopperAxeItem.class, CopperShovelItem.class, CopperHoeItem.class})
public class CopperToolTierMixin {

	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
	private static Tier creativeequipment$copperTier(Tier tier) {
		return tier == ICopperItem.COPPER_TIER ? CEQTiers.COPPER : tier;
	}
}
