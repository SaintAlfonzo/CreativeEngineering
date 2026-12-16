// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Map;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Server side of the visible body cues (row temperature #96, CS-182; rules {@link CueRules}): each player's and mob's
 * cue byte (shown level and wet bucket), sent to the entity and everyone tracking it only when it changes
 * ({@link TempSync.Cue}), and to a player who starts tracking it. Players: once a second from
 * {@link TempEffects}; mobs: at each temperature reading ({@link MobTemperature}). Server thread only.
 */
public final class TempCues {

	private TempCues() {}

	private static final Map<Entity, Integer> SENT = new WeakHashMap<>();

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(TempCues::onStartTracking);
		MinecraftForge.EVENT_BUS.addListener(TempCues::onRespawn);
	}

	/** Sends the cue when it changed; 0 clears it on the clients. */
	static void set(Entity entity, int cue) {
		Integer old = SENT.get(entity);
		if (old == null ? cue == 0 : old == cue) return;
		if (cue == 0) SENT.remove(entity);
		else SENT.put(entity, cue);
		TempSync.sendCue(entity, cue);
	}

	/** A player once a second: the body level (none while effects are off for them) and their wetness. */
	static void player(ServerPlayer player, Level level, boolean on, boolean spicy) {
		boolean sweats = EffectRules.active(level, EffectRules.Feature.SWEAT_MINOR, spicy)
				|| EffectRules.active(level, EffectRules.Feature.SWEAT, spicy);
		Level shown = on ? CueRules.shown(level, true, sweats) : Level.COMFORTABLE;
		int wet = WorldTemperature.enabled() && Wetness.enabled() ? CueRules.wetBucket(Wetness.effective(player)) : 0;
		// breath follows the surroundings, not the body (row temperature #145)
		double world = BodyTemperature.lastWorld(player);
		int breath = on && !Double.isNaN(world) ? -TempScale.levelOf(world, WorldTemperature.params()).steps() : 0;
		set(player, CueRules.pack(shown, wet, breath));
	}

	/** A mob at a reading: its felt level, shown only by warm-blooded kinds (never undead or golems). */
	static void mob(Mob mob, MobRules.Kind kind, Level level) {
		boolean living = mob.getMobType() != MobType.UNDEAD && !(mob instanceof AbstractGolem);
		Level shown = CueRules.shown(level, living && CueRules.breathes(kind), living && CueRules.sweats(kind));
		set(mob, CueRules.pack(shown, 0));
	}

	private static void onStartTracking(PlayerEvent.StartTracking event) {
		if (!(event.getEntity() instanceof ServerPlayer to)) return;
		Integer cue = SENT.get(event.getTarget());
		if (cue != null && cue != 0) TempSync.sendCueTo(to, event.getTarget(), cue);
	}

	/** A respawned player is a new entity with the old id: clear the clients' cue, the next second sends the new one. */
	private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			SENT.remove(player);
			TempSync.sendCue(player, 0);
		}
	}
}
