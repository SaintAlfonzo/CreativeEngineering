// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import java.util.function.Function;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import com.momosoftworks.coldsweat.api.temperature.modifier.TempModifier;
import com.momosoftworks.coldsweat.api.util.Temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

/**
 * Cold Sweat modifier {@code creativeatmosphere:world}: adds the pack's world temperature (WorldTemperature at the
 * entity's eyes), converted to Cold Sweat's MC units by TempScale.toColdSweat, to the WORLD trait. It runs first, on the
 * 0.0 start value; Cold Sweat's own biome, height, shade, cave, block, entity and season modifiers are off in
 * config/coldsweat/main.toml (EX-7), so this replaces them.
 */
public class PackWorldModifier extends TempModifier {

	@Override
	protected Function<Double, Double> calculate(LivingEntity entity, Temperature.Trait trait) {
		if (!WorldTemperature.enabled()) return temp -> temp;
		double t = WorldTemperature.at(entity.level, new BlockPos(entity.getEyePosition()));
		double mc = TempScale.toColdSweat(t, WorldTemperature.params());
		return temp -> temp + mc;
	}
}
