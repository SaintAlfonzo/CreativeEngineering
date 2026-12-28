// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * "Smelts 8 items" on everything a furnace burns ([tooltips] smeltsItems): the burn time over a smelting recipe's 200
 * ticks, one decimal. Dark gray, the pack's color for measured values.
 */
@Mod.EventBusSubscriber(modid = CreativeCompat.MOD_ID, value = Dist.CLIENT)
public final class FuelTooltip {

	private static final int TICKS_PER_ITEM = 200;

	private FuelTooltip() {}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty() || !CompatConfig.TOOLTIPS.smeltsItems.get()) return;
		String count = count(ForgeHooks.getBurnTime(stack, RecipeType.SMELTING));
		if (count == null) return;
		event.getToolTip().add(Component.translatable(count.equals("1") ? "tooltip.creativecompat.smelts_one"
				: "tooltip.creativecompat.smelts", count).withStyle(ChatFormatting.DARK_GRAY));
	}

	/** Items smelted, with a decimal only when there is one; null below a tenth of an item. */
	static String count(int burnTicks) {
		int tenths = Math.round(burnTicks * 10.0F / TICKS_PER_ITEM);
		if (tenths <= 0) return null;
		return tenths % 10 == 0 ? Integer.toString(tenths / 10) : tenths / 10 + "." + tenths % 10;
	}
}
