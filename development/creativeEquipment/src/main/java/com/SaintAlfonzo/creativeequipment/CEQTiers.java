// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

/**
 * Tool tiers of the pack (row gear-tuning #11, rulings R5 and R6). Not in Forge's TierSortingRegistry, so the mining
 * level alone decides what drops: at level 1 everything a stone tool mines, nothing that needs an iron tool. (A
 * registered tier between stone and iron would need its own tag, and every block in that tag would stop dropping for
 * stone tools.)
 */
public final class CEQTiers {

	private CEQTiers() {}

	/** All five Everything Copper tools ({@code mixin/CopperToolTierMixin}): a step between stone and iron. */
	public static final ForgeTier COPPER = new ForgeTier(1, 180, 5.0F, 1.5F, 9, BlockTags.NEEDS_STONE_TOOL,
			() -> Ingredient.of(Items.COPPER_INGOT));
}
