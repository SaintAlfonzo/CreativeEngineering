// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.Freezing;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

/**
 * Water freezing (plan_cold_sweat.md 11.5, row temperature #84; {@link Freezing#onWaterTick}): water sources random
 * tick. Adds to WaterFluid.Source the overrides of Fluid.isRandomlyTicking ({@code m_6685_}, true) and Fluid.randomTick
 * ({@code m_213812_}); flowing water keeps vanilla's (no random ticks). Sections of water now take the 3 random picks per
 * tick like any section with a ticking block; each pick on water pays one float roll in Freezing.
 */
@Mixin(value = WaterFluid.Source.class, remap = false)
public abstract class WaterRandomTickMixin {

	public boolean m_6685_() {
		return true;
	}

	protected void m_213812_(Level level, BlockPos pos, FluidState state, RandomSource random) {
		try {
			Freezing.onWaterTick(level, pos, random);
		} catch (Throwable t) {
			HookFaults.once("WaterRandomTickMixin#randomTick", t);
		}
	}
}
