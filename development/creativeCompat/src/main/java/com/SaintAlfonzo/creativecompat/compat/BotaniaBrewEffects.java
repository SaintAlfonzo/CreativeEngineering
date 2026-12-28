package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import vazkii.botania.api.brew.Brew;
import vazkii.botania.api.brew.BrewItem;

/**
 * The effects of Botania's brew items (vials, flasks, incense, the Tainted Blood Pendant), which are neither potion NBT
 * nor food properties. Loaded only with Botania present ({@link CompoundEffectTooltip}).
 */
final class BotaniaBrewEffects {

	private BotaniaBrewEffects() {}

	static List<MobEffectInstance> of(ItemStack stack) {
		if (!(stack.getItem() instanceof BrewItem item)) return List.of();
		Brew brew = item.getBrew(stack);
		return brew == null ? List.of() : brew.getPotionEffects(stack);
	}
}
