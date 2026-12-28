// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempTooltip;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.client.event.RenderTooltipEvent;

/**
 * The Soul Sprout's own line is the pack's ({@link TempTooltip}: a pull on the 0 to 100 scale, temperature #174). Cold
 * Sweat's "When Consumed: -20 Body Temperature" under it, which the pack replaces (ColdSweatBridge), is taken out.
 */
final class SproutTooltip {

	private SproutTooltip() {}

	/** GatherComponents, LOWEST and registered last (TempClient): after Cold Sweat's own LOWEST listener. */
	static void gather(RenderTooltipEvent.GatherComponents event) {
		if (!TempTooltip.isSoulSprout(event.getItemStack())) return;
		event.getTooltipElements().removeIf(SproutTooltip::coldSweatFood);
	}

	private static boolean coldSweatFood(Either<FormattedText, TooltipComponent> line) {
		return line.left().isPresent() && line.left().get() instanceof Component c && c.getContents() instanceof TranslatableContents t
				&& (t.getKey().equals("tooltip.cold_sweat.section.consumed") || t.getKey().equals("tooltip.cold_sweat.temperature_effect"));
	}
}
