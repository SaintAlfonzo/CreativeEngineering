// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.shield;

import cy.jdkdigital.everythingcopper.common.item.ICopperItem;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The copper tier shield with Everything Copper installed (shields #7, R61): one more piece of copper gear. It ages,
 * waxes and scrapes through Everything Copper's own data ({@code state}, {@code waxed}), recipes and weathering station,
 * which all ask for {@link ICopperItem}. Without Everything Copper the shield is a plain {@link TierShieldItem} and this
 * class is never loaded ({@link ShieldItems}).
 */
final class CopperShieldItem extends TierShieldItem implements ICopperItem {

	private static final List<String> AGED = List.of("exposed", "weathered", "oxidized");

	private CopperShieldItem() {
		super(ShieldTier.COPPER);
	}

	static Item create() {
		return new CopperShieldItem();
	}

	/** Ages in the selected, first or off hand slot, as Everything Copper's tools; on the server only, which syncs it. */
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, level, entity, slot, selected);
		if (!level.isClientSide && (selected || slot == 0)) weatheringTick(stack, level);
	}

	/** "Waxed Weathered Copper Shield", as Everything Copper names its gear. */
	@Override
	public String getDescriptionId(ItemStack stack) {
		String age = ICopperItem.getAge(stack);
		String stage = AGED.contains(age) ? age + "_" : "";
		String wax = ICopperItem.isWaxed(stack) ? "waxed_" : "";
		return getDescriptionId().replace("copper_shield", wax + stage + "copper_shield");
	}
}
