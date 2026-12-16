// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import java.util.ArrayList;
import java.util.List;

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
 * Fuel amount tooltip (plan_cold_sweat.md 2.13, row temperature #18): one line on every item Cold Sweat's Hearth,
 * Boiler or Icebox burns, read from its fuel lists (config/coldsweat/item.toml), for example "Fuel: Hearth 55 heat,
 * Boiler 55". Fires only on the client (ItemTooltipEvent).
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
		List<Component> parts = new ArrayList<>();
		try {
			int hearth = fuel(ConfigSettings.HEARTH_FUEL, stack);
			if (hearth != 0) {
				parts.add(Component.translatable(hearth > 0 ? "creativeatmosphere.fuel.hearth.heat" : "creativeatmosphere.fuel.hearth.cold",
						Math.abs(hearth)));
			}
			int boiler = fuel(ConfigSettings.BOILER_FUEL, stack);
			if (boiler != 0) parts.add(Component.translatable("creativeatmosphere.fuel.boiler", Math.abs(boiler)));
			int icebox = fuel(ConfigSettings.ICEBOX_FUEL, stack);
			if (icebox != 0) parts.add(Component.translatable("creativeatmosphere.fuel.icebox", Math.abs(icebox)));
		} catch (RuntimeException | LinkageError e) {
			return; // Cold Sweat's settings not loaded yet
		}
		if (parts.isEmpty()) return;
		var line = Component.translatable("creativeatmosphere.fuel.title").append(" ");
		for (int i = 0; i < parts.size(); i++) {
			if (i > 0) line.append(", ");
			line.append(parts.get(i));
		}
		event.getToolTip().add(line.withStyle(ChatFormatting.GRAY));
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
