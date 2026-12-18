// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.temperature.client.TempGauge;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Lines of the wall Thermometer's hover label (row temperature #168, CA-38), in the layout of Create's goggle labels: a
 * title, then the temperature (the hotbar gauge's unit and mode) and the comfort level in its color. Client side.
 */
public final class ThermometerLabel {

	private ThermometerLabel() {}

	/** Create's goggle-label indent. */
	private static final String SPACING = "    ";

	/** The level and number of a reading, "Chilly 34"; null when not known. */
	public static Component value(double t) {
		if (Double.isNaN(t) || !WorldTemperature.enabled()) return null;
		TempScale.Level at = TempScale.levelOf(t, WorldTemperature.params());
		Component level = Component.translatable("creativeatmosphere.temperature.level." + at.id()).withStyle(s -> s.withColor(TempColors.rgb(at)));
		return Component.translatable("creativeatmosphere.wthit.block_heat.value", level, TempGauge.number(t));
	}

	/** Empty when the reading is not known yet or the pack temperature is off. */
	public static List<Component> lines(double t) {
		if (Double.isNaN(t) || !WorldTemperature.enabled()) return List.of();
		TempScale.Level at = TempScale.levelOf(t, WorldTemperature.params());
		MutableComponent title = Component.literal(SPACING).append(Component.translatable("block.creativeatmosphere.thermometer"));
		MutableComponent temperature = Component.literal(SPACING).append(Component.translatable("creativeatmosphere.thermometer.temperature")
				.withStyle(ChatFormatting.GRAY)).append(Component.literal(" " + TempGauge.number(t)).withStyle(ChatFormatting.WHITE));
		MutableComponent comfort = Component.literal(SPACING).append(Component.translatable("creativeatmosphere.thermometer.comfort")
				.withStyle(ChatFormatting.GRAY)).append(Component.literal(" ")).append(
						Component.translatable("creativeatmosphere.temperature.level." + at.id()).withStyle(s -> s.withColor(TempColors.rgb(at))));
		return List.of(title, temperature, comfort);
	}
}
