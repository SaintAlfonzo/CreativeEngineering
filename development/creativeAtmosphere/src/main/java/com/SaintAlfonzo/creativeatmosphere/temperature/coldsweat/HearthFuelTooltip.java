// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;


import com.momosoftworks.coldsweat.config.ConfigSettings;
import com.momosoftworks.coldsweat.data.codec.configuration.FuelData;
import com.momosoftworks.coldsweat.util.serialization.DynamicHolder;
import com.google.common.collect.Multimap;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * Fuel amount tooltip (plan_cold_sweat.md 2.13, row temperature #18): a line on every item Cold Sweat's Hearth, Boiler
 * or Icebox burns, read from its fuel lists (config/coldsweat/item.toml), for example "Boiler/Hearth Fuel: 10 Heat" or
 * "Icebox/Hearth Fuel: 10 Cold" (temperature #173). Fires only on the client (ItemTooltipEvent).
 */
public final class HearthFuelTooltip {

	private HearthFuelTooltip() {}

	static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty()) return;
		var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
		if (id != null && id.getNamespace().equals("cold_sweat") && java.util.Set.of("hearth", "boiler", "icebox").contains(id.getPath())) {
			event.getToolTip().add(Component.translatable("creativeatmosphere.hearth.runs." + id.getPath()).withStyle(ChatFormatting.GRAY));
			event.getToolTip().add(Component.translatable("creativeatmosphere.hearth.redstone").withStyle(ChatFormatting.GRAY));
		}
		int hearth, boiler, icebox;
		try {
			hearth = fuel(ConfigSettings.HEARTH_FUEL, stack);
			boiler = fuel(ConfigSettings.BOILER_FUEL, stack);
			icebox = fuel(ConfigSettings.ICEBOX_FUEL, stack);
		} catch (RuntimeException | LinkageError e) {
			return; // Cold Sweat's settings not loaded yet
		}
		lines(event, "heat", "boiler", Math.abs(boiler), Math.max(hearth, 0));
		lines(event, "cold", "icebox", Math.abs(icebox), Math.max(-hearth, 0));
	}

	/** One line for the machine and the Hearth together when both take the item for the same amount, else one each. */
	private static void lines(ItemTooltipEvent event, String kind, String machine, int amount, int hearth) {
		if (amount != 0 && amount == hearth) {
			line(event, machine + "_hearth", kind, amount);
			return;
		}
		if (amount != 0) line(event, machine, kind, amount);
		if (hearth != 0) line(event, "hearth", kind, hearth);
	}

	private static void line(ItemTooltipEvent event, String machines, String kind, int amount) {
		event.getToolTip().add(Component.translatable("creativeatmosphere.fuel." + machines,
				Component.translatable("creativeatmosphere.fuel.amount." + kind, amount)).withStyle(ChatFormatting.GRAY));
	}

	private static int fuel(DynamicHolder<Multimap<Item, FuelData>> holder, ItemStack stack) {
		Multimap<Item, FuelData> map = holder.get();
		if (map == null) return 0;
		for (FuelData data : map.get(stack.getItem())) {
			if (data != null && data.test(stack)) return data.fuel(stack);
		}
		return 0;
	}
}
