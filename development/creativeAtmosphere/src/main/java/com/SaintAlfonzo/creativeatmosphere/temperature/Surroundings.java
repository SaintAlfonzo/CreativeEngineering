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
		return of(player, eyes, world, 0, Double.NaN);
	}

	/**
	 * The rain line of a world reading: its weather share when rain falls there (thunder's share in a rain storm
	 * included), else 0. Prismarine cuts it (CSW-69, row temperature #54).
	 */
	public static double rainShare(WorldTemperature.Reading r) {
		TempCurves.Inputs in = r.inputs;
		if (in == null || r.room != null || !in.sky || in.rain <= 0 || in.precip != TempCurves.Precip.RAIN) return 0;
		return r.breakdown.weather;
	}

	/**
	 * As {@link #of(ServerPlayer, BlockPos, double)}; {@code rain} is the rain line already in {@code world}, {@code room}
	 * the share of a room's heaters and coolers in it (NaN: not in a room). In a room block sources count by its air
	 * instead of by distance, so the step below only keeps them for drying.
	 */
	public static double of(ServerPlayer player, BlockPos eyes, double world, double rain, double room) {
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
			heated = WaterTemp.heatedWater(level, player.blockPosition());
			double sub = Wetness.depth(player, h), t = WaterTemp.at(level, player.blockPosition());
			s = ClothingRules.prismarine(s, HeatRules.inFluid(s, t, sub), worn, p);
		} else {
			FluidState feet = level.getFluidState(player.blockPosition());
			FluidState top = level.getFluidState(eyes);
			FluidState in = !top.isEmpty() ? top : feet;
			if (!in.isEmpty()) {
				double t = FluidHeat.fixed(in.getType());
				if (!Double.isNaN(t)) s = HeatRules.inFluid(s, t, !top.isEmpty() ? 1 : 0.5);
			}
		}
		Influences.set(player, Influences.Kind.FLUID, s - world);
		// wetness (2.9) keeps its share of the pull of the water the player left (row temperature #142); in water the
		// deeper of the two counts, never both. It comes before the sources, as the water itself, so a fire still warms
		double before = s;
		double wet = Wetness.enabled() ? Wetness.effective(player) : 0;
		if (wet > 0) {
			boolean wetter = water && wet > Wetness.depth(player, h);
			double from = wetter ? world : s;
			if (!water || wetter) s = ClothingRules.prismarine(from, HeatRules.wet(from, wet, Wetness.waterTemp(player), h), worn, p);
		}
		Influences.set(player, Influences.Kind.WET, s - before);
		// 5: sources (water: those under it heat it through blocks)
		double own = s;
		s = ClothingRules.radiant(own, BlockHeat.forPlayer(player, water ? player.blockPosition() : eyes, own, water, !Double.isNaN(room) && !water), worn, p);
		// drying reads only the sources with no wall in between (CS-68, row temperature #72)
		double dry = ClothingRules.radiant(before, BlockHeat.dryingForPlayer(player, before), worn, p);
		// magma beside, under or near the player, and heated floors (CA-2; rows temperature #120, #134, #146, #158)
		MagmaHeat.Feel magma = MagmaHeat.feel(player, water, p, h);
		s = HeatRules.atLeast(s, magma.touch());
		s = ClothingRules.radiant(s, HeatRules.atLeast(s, magma.near()), worn, p);
		dry = HeatRules.atLeast(dry, magma.near());
		Wetness.second(player, dry, magma.dries(), p, h);
		Influences.set(player, Influences.Kind.SOURCES, s - own + (Double.isNaN(room) ? 0 : room));
		double bare = s;
		// held waterskins
		Held hook = held;
		if (hook != null) {
			double[] waters = new double[10];
			int n = hook.waters(player, waters);
			s = HeatRules.held(s, waters, n, h);
		}
		Influences.set(player, Influences.Kind.WATERSKIN, s - bare);
		// heated water (CS-163): the step value itself, not a blend with the surroundings (wetness above still runs)
		s = HeatRules.heatedOverride(s, heated);
		if (!Double.isNaN(heated)) Influences.set(player, Influences.Kind.SOURCES, s - own);
		return TempScale.clamp(s);
	}
}
