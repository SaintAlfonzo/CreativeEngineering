// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.TestImmunity;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;

/**
 * No air in the void (feature_writeup/void_air.md, row {@code misc-gameplay #7}): above the Nether roof, below the
 * Overworld and everywhere in the End a survival player's own air bar runs down, then it hurts until the player breathes.
 * Players only.
 *
 * <ul>
 * <li><b>One air supply.</b> The vanilla one, so a breath held in water counts in the void and the other way round. Vanilla
 * refills it out of water; mixin {@code VoidAirRefillMixin} stops that through {@link #holds}. In water vanilla drowning
 * runs alone and this rule waits.</li>
 * <li><b>Gear.</b> A Create diving helmet and a backtank with air ({@link VoidAirGear}), one unit a second as under water.
 * PneumaticCraft's scuba upgrade needs nothing here: it refills the same air supply from the helmet's pressure whenever that
 * drops under half. Water Breathing, Respiration and the like do nothing.</li>
 * <li><b>Falling out of the world.</b> Forgiving Void puts the player back at the top and marks it until it lands. While it
 * falls with that mark a "below" rule still counts, and damage from here gets through the invulnerability the loop gives.</li>
 * <li><b>The End.</b> Void damage starts at {@code endVoidY}, vanilla's amount, down to where vanilla's own begins.
 * Replaces Create: Gravity's oxygen rule (mixin {@code CreateGravityOxygenMixin}).</li>
 * </ul>
 */
public final class VoidAir {

	public static final DamageSource VOID_AIR = new DamageSource(CreativeAtmosphere.MOD_ID + ".void_air").bypassArmor();
	/** Forgiving Void's mark on a player it sent back to the top, until the landing. */
	private static final String LOOPING = "ForgivingVoidIsFalling";
	/** Vanilla's void damage, and how far below the world it starts. */
	private static final float VOID_DAMAGE = 4.0F;
	private static final int VANILLA_VOID = 64;

	/** What the player's client is told: no void here, breathing from a tank, or running out. */
	public enum State { NONE, TANK, OUT }

	private static final class Breath {
		final VoidRules.Countdown countdown = new VoidRules.Countdown();
		State state = State.NONE;
	}

	private static final Map<UUID, Breath> BREATHS = new HashMap<>(); // server thread
	private static volatile State clientState = State.NONE;

	private static List<? extends String> parsedFrom;
	private static Map<String, List<VoidRules.Rule>> rules = Map.of();

	private VoidAir() {}

	public static void register() {
		VoidAirSync.register();
		MinecraftForge.EVENT_BUS.addListener(VoidAir::onPlayerTick);
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> freshAir(e.getEntity()));
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> freshAir(e.getEntity()));
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> BREATHS.remove(e.getEntity().getUUID()));
	}

	public static State clientState() {
		return clientState;
	}

	public static void setClientState(State state) {
		clientState = state;
	}

	private static boolean on() {
		return AtmosphereConfig.SPEC.isLoaded() && AtmosphereConfig.VOID_AIR.enabled.get();
	}

	/** The rules of a dimension, parsed again when the config list changes. */
	private static synchronized List<VoidRules.Rule> rulesOf(Level level) {
		List<? extends String> lines = AtmosphereConfig.VOID_AIR.rules.get();
		if (lines != parsedFrom) {
			Map<String, List<VoidRules.Rule>> byDimension = new HashMap<>();
			for (VoidRules.Rule r : VoidRules.parseAll(lines, p -> CreativeAtmosphere.LOGGER.warn("[void_air] rules, line left out: {}", p))) {
				byDimension.computeIfAbsent(r.dimension(), k -> new java.util.ArrayList<>()).add(r);
			}
			rules = byDimension;
			parsedFrom = lines;
		}
		return rules.isEmpty() ? List.of() : rules.getOrDefault(level.dimension().location().toString(), List.of());
	}

	/** Whether this level has a rule of ours: Create: Gravity's oxygen rule is off there. */
	public static boolean ruled(Level level) {
		return on() && !rulesOf(level).isEmpty();
	}

	private static boolean exempt(Player player) {
		return player.isCreative() || player.isSpectator() || player.getAbilities().invulnerable || !player.isAlive() || TestImmunity.immune(player);
	}

	/** Falling after Forgiving Void's return to the top; a glide or a ride ends it. */
	private static boolean looping(Player player) {
		return player.getPersistentData().getBoolean(LOOPING) && !player.isFallFlying() && !player.isPassenger();
	}

	private static VoidRules.Rule ruleFor(ServerPlayer player) {
		List<VoidRules.Rule> here = rulesOf(player.level);
		if (here.isEmpty()) return null;
		boolean looping = looping(player);
		for (VoidRules.Rule r : here) {
			if (r.covers(player.getY(), player.level.getMinBuildHeight(), looping)) return r;
		}
		return null;
	}

	/** Eyes in water or another fluid one drowns in: vanilla has the air bar. */
	private static boolean drowning(Entity player) {
		return player instanceof Player p && p.canDrownInFluidType(p.getEyeInFluidType());
	}

	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER || !(event.player instanceof ServerPlayer player)) return;
		try {
			tick(player);
		} catch (Throwable t) {
			HookFaults.once("VoidAir", t);
		}
	}

	private static void tick(ServerPlayer player) {
		boolean counts = on() && !exempt(player);
		VoidRules.Rule rule = counts ? ruleFor(player) : null;
		Breath breath = BREATHS.get(player.getUUID());
		if (rule == null) {
			if (breath != null) {
				show(player, breath, State.NONE);
				BREATHS.remove(player.getUUID());
			}
		} else {
			if (breath == null) BREATHS.put(player.getUUID(), breath = new Breath());
			breathe(player, breath, rule);
		}
		if (counts && player.isAlive() && player.level.dimension() == Level.END && player.getY() < AtmosphereConfig.VOID_AIR.endVoidY.get()
				&& player.getY() >= player.level.getMinBuildHeight() - VANILLA_VOID) {
			hurt(player, DamageSource.OUT_OF_WORLD, VOID_DAMAGE);
		}
	}

	private static void breathe(ServerPlayer player, Breath breath, VoidRules.Rule rule) {
		if (drowning(player)) {
			breath.countdown.rest();
			return;
		}
		if (ModList.get().isLoaded("create") && VoidAirGear.breathe(player)) {
			breath.countdown.rest();
			show(player, breath, State.TANK);
			return;
		}
		show(player, breath, State.OUT);
		int air = breath.countdown.drain(player.getAirSupply(), player.getMaxAirSupply(), rule);
		if (air != player.getAirSupply()) player.setAirSupply(air);
		if (breath.countdown.hurts(air, rule)) hurt(player, VOID_AIR, rule.damage());
	}

	/**
	 * Forgiving Void keeps a falling player "changing dimension", which also makes it invulnerable to everything; that is
	 * lifted for our damage. A real dimension change keeps its protection.
	 */
	private static void hurt(ServerPlayer player, DamageSource source, float amount) {
		boolean lift = player.isChangingDimension() && player.getPersistentData().getBoolean(LOOPING);
		DimensionFlag flag = (DimensionFlag) player;
		if (lift) flag.creativeatmosphere$setChangingDimension(false);
		try {
			player.hurt(source, amount);
		} finally {
			if (lift && player.isAlive()) flag.creativeatmosphere$setChangingDimension(true);
		}
	}

	private static void show(ServerPlayer player, Breath breath, State state) {
		if (breath.state == state) return;
		breath.state = state;
		VoidAirSync.send(player, state);
	}

	/** Joining or respawning where there is no air starts with a full breath. */
	private static void freshAir(Player entity) {
		BREATHS.remove(entity.getUUID());
		if (!(entity instanceof ServerPlayer player) || !on()) return;
		try {
			// eyes in water are not known before the first tick: ask the block
			boolean water = !player.level.getFluidState(new net.minecraft.core.BlockPos(player.getEyePosition())).isEmpty();
			if (ruleFor(player) != null && !water) player.setAirSupply(player.getMaxAirSupply());
		} catch (Throwable t) {
			HookFaults.once("VoidAir", t);
		}
	}

	/** Mixin {@code VoidAirRefillMixin}, both sides: whether vanilla's refill of this entity's air waits. */
	public static boolean holds(Entity entity) {
		if (!(entity instanceof Player player)) return false;
		State state;
		if (player.level.isClientSide) {
			state = player.isLocalPlayer() ? clientState : State.NONE;
		} else {
			Breath breath = BREATHS.isEmpty() ? null : BREATHS.get(player.getUUID());
			state = breath == null ? State.NONE : breath.state;
		}
		return state == State.OUT && !drowning(player); // a bubble column still gives air
	}
}
