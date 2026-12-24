// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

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

	public static final String BODY = "creativeatmosphere:body_temperature";
	/** The last world temperature the body drifted toward (what the HUD will compare against). */
	public static final String WORLD = "creativeatmosphere:world_temperature";
	/** The last drift target: the surroundings after clothing, insulation and Hearth-type sources (row temperature #8). */
	public static final String TARGET = "creativeatmosphere:target_temperature";

	/** The player's body temperature (server side; comfortable before the first drift). */
	public static double get(Player player) {
		CompoundTag data = player.getPersistentData();
		return data.contains(BODY) ? data.getDouble(BODY) : TempScale.comfortableCenter(WorldTemperature.params());
	}

	/**
	 * The value levels are read from (phase 4): the body plus food (Warmed, Chilled; row temperature #19), minus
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

	/** A soul sprout pull still running (CS-195): points left, seconds left, and the points it has moved the body so far (signed). */
	public static final String SPROUT_POINTS = "creativeatmosphere:soul_sprout_points";
	public static final String SPROUT_MOVED = "creativeatmosphere:soul_sprout_moved";
	public static final String SPROUT_SECONDS = "creativeatmosphere:soul_sprout_seconds";

	/**
	 * A soul sprout was eaten (row temperature #102, CS-195): {@code points} toward warm's middle over
	 * soulSproutSeconds; another sprout adds its points and starts the seconds again. 0 seconds = at once.
	 */
	public static void addSoulSprout(Player player, double points, TempParams p) {
		if (p.soulSproutSeconds <= 0) {
			set(player, ClothingRules.soulSprout(get(player), points, p));
			return;
		}
		CompoundTag data = player.getPersistentData();
		data.putDouble(SPROUT_POINTS, data.getDouble(SPROUT_POINTS) + Math.max(0, points));
		data.putInt(SPROUT_SECONDS, p.soulSproutSeconds);
	}

	/**
	 * One second of a running soul sprout pull (CS-195). Returns the points it has moved the body so far (0 with no pull),
	 * which this second's drift leaves alone ({@link ClothingRules#soulSproutOver}): the sprout's points come on top of
	 * the drift.
	 */
	static double soulSproutSecond(Player player, TempParams p) {
		CompoundTag data = player.getPersistentData();
		if (!data.contains(SPROUT_POINTS)) return 0;
		int left = data.getInt(SPROUT_SECONDS);
		double remaining = data.getDouble(SPROUT_POINTS), step = ClothingRules.soulSproutStep(remaining, left);
		double before = get(player), after = ClothingRules.soulSprout(before, step, p);
		double moved = data.getDouble(SPROUT_MOVED) + after - before;
		set(player, after);
		if (left <= 1 || remaining - step <= 1e-9) {
			data.remove(SPROUT_POINTS);
			data.remove(SPROUT_SECONDS);
			data.remove(SPROUT_MOVED);
		} else {
			data.putDouble(SPROUT_POINTS, remaining - step);
			data.putInt(SPROUT_SECONDS, left - 1);
			data.putDouble(SPROUT_MOVED, moved);
		}
		return moved;
	}

	/** Seconds between two body drift steps (CS-136). */
	static final int DRIFT_SECONDS = 3;

	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % 20 != 0) return;
		Player player = event.player;
		if (!WorldTemperature.enabled()) {
			if (player instanceof net.minecraft.server.level.ServerPlayer sp) TempEffects.second(sp);
			return;
		}
		TempParams p = WorldTemperature.params();
		BlockPos eyes = new BlockPos(player.getEyePosition());
		WorldTemperature.Reading reading = WorldTemperature.felt(player.level, eyes);
		double world = reading.total();
		// phase 5: the fluid the player is in, heat and cold sources, wetness and held waterskins (Surroundings);
		// acclimation keeps following the world temperature itself
		Influences.begin(player, reading);
		double around = player instanceof net.minecraft.server.level.ServerPlayer sp0
				? Surroundings.of(sp0, eyes, world, Surroundings.rainShare(reading), reading.room == null ? Double.NaN : reading.breakdown.heat) : world;
		player.getPersistentData().putDouble(WORLD, around);
		// phase 4: clothing, insulation and the Hearth move what the body drifts to (2.7, 2.13); acclimation follows
		// the surroundings themselves (CS-59)
		double target = Clothing.target(player, around);
		player.getPersistentData().putDouble(TARGET, target);
		Clothing.influences(player, around);
		if (!player.isCreative() && !player.isSpectator()) Acclimation.tick(player, world, 1.0);
		double factor = factor(player, eyes, p);
		double sprout = soulSproutSecond(player, p);
		// a full Felsic set: the body never falls past chilly (row temperature #90)
		// the body drifts once every DRIFT_SECONDS at that many steps (CS-136: every 3 s at 3x the step)
		int spicy = FoodTemp.spicySeconds(player);
		// Fire Resistance's limit waits for Spicy's end (CA-15)
		boolean frost = FrostImmunity.has(player), fire = spicy == 0 && player.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
		if (player.tickCount % (20 * DRIFT_SECONDS) < 20) {
			double before = get(player);
			double drifted = TempCurves.drift(before - sprout, target, DRIFT_SECONDS, factor, p);
			double after = ClothingRules.soulSproutOver(drifted, sprout, p);
			CompoundTag data = player.getPersistentData();
			if (data.contains(SPROUT_MOVED)) data.putDouble(SPROUT_MOVED, after - drifted);
			after = ClothingRules.felsicFloor(after, Clothing.felsicShare(player, p), p);
			if (spicy > 0) after = ClothingRules.spicyHold(before, after, p);
			set(player, ClothingRules.immunityHold(before, after, frost, fire, p));
		}
		// each second: Spicy's rise to mid hot, Frost Immunity and Fire Resistance back to their limit (row temperature #130)
		if (spicy > 0) set(player, ClothingRules.spicyStep(get(player), spicy, p));
		if (frost || fire) set(player, ClothingRules.immunityStep(get(player), frost, fire, p));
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
		// powder snow by the block too: isInPowderSnow is set only when the entity moves (checkInsideBlocks) and cleared
		// every baseTick, so a player standing still in it read false most seconds (CSW-68, row temperature #67)
		boolean powder = player.isInPowderSnow || player.wasInPowderSnow
				|| level.getBlockState(feet).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)
				|| level.getBlockState(eyes).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW);
		return TempCurves.driftFactor(inSnow || powder, powder, player.isOnFire(), player.isInLava(), sky, n[0], n[1], p);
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
