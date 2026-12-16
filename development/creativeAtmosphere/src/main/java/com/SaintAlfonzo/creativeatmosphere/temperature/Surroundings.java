// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;

/**
 * What a player's surroundings are after the world temperature (plan_cold_sweat.md 2.2 factors 4 and 5; phase 5): the
 * fluid the player is in (2.10), heat and cold sources (2.11, {@link BlockHeat}), wetness (2.9, {@link Wetness}) and
 * waterskins held in the hotbar or offhand (the Cold Sweat bridge sets {@link #held}). Once a second from
 * {@link BodyTemperature#onPlayerTick}, before clothing ({@link Clothing#target}).
 */
public final class Surroundings {

	private Surroundings() {}

	/** Held waterskins: fills {@code out} with each one's water, returns how many (Cold Sweat bridge). */
	public interface Held {
		int waters(ServerPlayer player, double[] out);
	}

	@Nullable public static volatile Held held;

	public static double of(ServerPlayer player, BlockPos eyes, double world) {
		return of(player, eyes, world, 0);
	}

	/**
	 * The rain line of a world reading: its weather share when rain falls there (thunder's share in a rain storm
	 * included), else 0. Prismarine cuts it (CSW-69, row temperature #54).
	 */
	public static double rainShare(WorldTemperature.Reading r) {
		TempCurves.Inputs in = r.inputs;
		if (in == null || !in.sky || in.rain <= 0 || in.precip != TempCurves.Precip.RAIN) return 0;
		return r.breakdown.weather;
	}

	/** As {@link #of(ServerPlayer, BlockPos, double)}; {@code rain} is the rain line already in {@code world}. */
	public static double of(ServerPlayer player, BlockPos eyes, double world, double rain) {
		TempParams p = WorldTemperature.params();
		HeatParams h = BlockHeat.heat();
		Level level = player.level;
		// armor families that change these steps: prismarine (water and rain), metal (radiant heat); CS-107
		ClothingRules.Family[] worn = Clothing.worn(player);
		// 3: the rain line of the world value stays: prismarine cuts rain wetness only, not the rain in the world value
		// (CS-169); the wetness step below takes its share
		double s = world;
		// 4: the fluid the player is in
		boolean water = false;
		double heated = Double.NaN;
		if (player.isInLava()) {
			s = TempParams.MAX; // lava: burning (2.10)
		} else if (player.isInWater()) {
			water = true;
			double sub = player.isEyeInFluid(FluidTags.WATER) ? 1 : 0.5;
			heated = WaterTemp.heatedWater(level, player.blockPosition());
			s = ClothingRules.prismarine(s, HeatRules.inFluid(s, WaterTemp.at(level, player.blockPosition()), sub), worn, p);
		} else {
			FluidState feet = level.getFluidState(player.blockPosition());
			FluidState top = level.getFluidState(eyes);
			FluidState in = !top.isEmpty() ? top : feet;
			if (!in.isEmpty()) {
				double t = FluidHeat.fixed(in.getType());
				if (!Double.isNaN(t)) s = HeatRules.inFluid(s, t, !top.isEmpty() ? 1 : 0.5);
			}
		}
		// 5: sources (water: those under it heat it through blocks)
		double before = s;
		s = ClothingRules.radiant(s, BlockHeat.forPlayer(player, water ? player.blockPosition() : eyes, s, water), worn, p);
		// drying reads only the sources with no wall in between (CS-68, row temperature #72)
		double dry = ClothingRules.radiant(before, BlockHeat.dryingForPlayer(player, before), worn, p);
		// wetness (2.9), then held waterskins
		s = ClothingRules.prismarine(s, Wetness.second(player, s, dry, p, h), worn, p);
		Held hook = held;
		if (hook != null) {
			double[] waters = new double[10];
			int n = hook.waters(player, waters);
			s = HeatRules.held(s, waters, n, h);
		}
		// heated water (CS-163): the step value itself, not a blend with the surroundings (wetness above still runs)
		s = HeatRules.heatedOverride(s, heated);
		return TempScale.clamp(s);
	}
}
