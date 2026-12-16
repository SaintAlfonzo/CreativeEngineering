// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.effect;

import com.SaintAlfonzo.creativeequipment.CEQConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * A short warning on Everything Copper gear that can poison as it is now (R71, {@code ui/tooltips #14}): worn, held, or
 * through its attacks. Nothing on clean or waxed gear, nor where the matching poisoning is switched off.
 */
public final class CopperPoisoningTooltip {

	private CopperPoisoningTooltip() {}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		int stage = CopperPoisoningHandler.stage(stack);
		if (stage < 0 || !CEQConfig.SPEC.isLoaded() || !CEQConfig.COPPER_POISONING.tooltip.get()) return;
		if (CopperPoisoningHandler.isTool(stack) && CEQConfig.COPPER_POISONING.hits.get()
				&& CEQConfig.COPPER_POISONING.hitChance[stage].get() > 0) line(event, "attack");
		if (CopperPoisoningHandler.isOxidized(stack) && CEQConfig.COPPER_POISONING.enabled.get()
				&& CEQConfig.COPPER_POISONING.chancePerPiece.get() > 0) {
			line(event, stack.getItem() instanceof ArmorItem ? "worn" : "held");
		}
	}

	private static void line(ItemTooltipEvent event, String how) {
		event.getToolTip().add(Component.translatable("creativeequipment.tooltip.copper_poisoning." + how).withStyle(ChatFormatting.DARK_RED));
	}
}
