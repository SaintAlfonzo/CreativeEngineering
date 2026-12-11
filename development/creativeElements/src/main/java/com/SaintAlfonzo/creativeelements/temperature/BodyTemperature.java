// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Body temperature (plan_cold_sweat.md 2.1, EX-11; row temperature #1): each player's own 0 to 100 value, drifting
 * toward the world temperature at the player's eyes once a second: 1 level per 15 s by default, faster standing in
 * snow, with sky access and with no armor; slower per worn armor piece (warm clothing more, cool clothing less). Kept
 * in the player's persistent data, server side; a respawned player starts comfortable. Effects (phase 3) read
 * {@link #get} / {@link #level}; phase 4: clothing, insulation and Cold Sweat's Hearth, Boiler and Icebox move the
 * target the body drifts to ({@link Clothing}); levels read {@link #felt} (food and acclimation in).
 */
public final class BodyTemperature {

	private BodyTemperature() {}

	public static final String BODY = "creativeelements:body_temperature";
	/** The last world temperature the body drifted toward (what the HUD will compare against). */
	public static final String WORLD = "creativeelements:world_temperature";
	/** The last drift target: the surroundings after clothing, insulation and Hearth-type sources (row temperature #8). */
	public static final String TARGET = "creativeelements:target_temperature";

	/** The player's body temperature (server side; comfortable before the first drift). */
	public static double get(Player player) {
		CompoundTag data = player.getPersistentData();
		return data.contains(BODY) ? data.getDouble(BODY) : TempScale.comfortableCenter(WorldTemperature.params());
	}

	/**
	 * The value levels are read from (phase 4): the body plus food (Warmed, Chilled, Spicy; row temperature #19), minus
	 * the acclimation shift (CS-59).
	 */
	public static double felt(Player player) {
		double body = get(player);
		return Acclimation.felt(player, body + FoodTemp.offset(player, body));
	}

	public static TempScale.Level level(Player player) {
		return TempScale.levelOf(felt(player), WorldTemperature.params());
	}

	/** The temperature the body last drifted to (surroundings after clothing and heat sources), or NaN before the first. */
	public static double lastTarget(Player player) {
		CompoundTag data = player.getPersistentData();
		return data.contains(TARGET) ? data.getDouble(TARGET) : Double.NaN;
	}

	/** The world temperature last used for the drift, or NaN before the first. */
	public static double lastWorld(Player player) {
		CompoundTag data = player.getPersistentData();
		return data.contains(WORLD) ? data.getDouble(WORLD) : Double.NaN;
	}

	public static void set(Player player, double value) {
		player.getPersistentData().putDouble(BODY, TempScale.clamp(value));
	}

	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % 20 != 0) return;
		Player player = event.player;
		if (!WorldTemperature.enabled()) {
			if (player instanceof net.minecraft.server.level.ServerPlayer sp) TempEffects.second(sp);
			return;
		}
		TempParams p = WorldTemperature.params();
		BlockPos eyes = new BlockPos(player.getEyePosition());
		double world = WorldTemperature.at(player.level, eyes);
		// phase 5: the fluid the player is in, heat and cold sources, wetness and held waterskins (Surroundings);
		// acclimation keeps following the world temperature itself
		double around = player instanceof net.minecraft.server.level.ServerPlayer sp0 ? Surroundings.of(sp0, eyes, world) : world;
		player.getPersistentData().putDouble(WORLD, around);
		// phase 4: clothing, insulation and the Hearth move what the body drifts to (2.7, 2.13); acclimation follows
		// the surroundings themselves (CS-59)
		double target = Clothing.target(player, around);
		player.getPersistentData().putDouble(TARGET, target);
		if (!player.isCreative() && !player.isSpectator()) Acclimation.tick(player, world, 1.0);
		double factor = factor(player, eyes, p);
		// a full Felsic set: the body never falls past chilly (row temperature #90)
		set(player, ClothingRules.felsicFloor(TempCurves.drift(get(player), target, 1.0, factor, p), Clothing.fullFelsic(player), p));
		// phase 3: the level effect, damage, grace and the HUD state follow the new value (TempEffects)
		if (player instanceof net.minecraft.server.level.ServerPlayer sp) TempEffects.second(sp);
	}

	/** The drift speed share for the player now (EX-11, CS-52; rows temperature #67, #59). */
	public static double factor(Player player, BlockPos eyes, TempParams p) {
		Level level = player.level;
		BlockPos feet = player.blockPosition();
		boolean inSnow = level.getBlockState(feet).is(BlockTags.SNOW) || level.getBlockState(feet.below()).is(BlockTags.SNOW)
				|| player.isInWater() || !level.getFluidState(feet).isEmpty();
		boolean sky = level.canSeeSky(eyes);
		// worn pieces, cosmetic slots overriding (Clothing; CS-61)
		int[] n = Clothing.pieceCounts(Clothing.worn(player));
		return TempCurves.driftFactor(inSnow, player.isInPowderSnow, player.isOnFire(), player.isInLava(), sky, n[0], n[1], p);
	}

	/** Death: the new body starts comfortable (persistent data is not copied); dimension changes keep it. */
	public static void onClone(PlayerEvent.Clone event) {
		CompoundTag old = event.getOriginal().getPersistentData();
		if (!event.isWasDeath()) {
			if (old.contains(BODY)) event.getEntity().getPersistentData().putDouble(BODY, old.getDouble(BODY));
		}
		// acclimation is kept through death too (CS-61)
		Acclimation.copy(old, event.getEntity().getPersistentData());
	}
}
