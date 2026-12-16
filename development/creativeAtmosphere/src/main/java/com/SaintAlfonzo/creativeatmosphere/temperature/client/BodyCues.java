// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.temperature.CueRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * Visible body cues on players and mobs in view (row temperature #96, CS-182; rules {@link CueRules}): water drops
 * while wet (falling water drips), white sweat droplets sliding down the body at warm and hotter, then falling and
 * splashing (falling water drips tinted white), breath puffs leaving the mouth at chilly and colder (the smoke sprites,
 * translucent; {@link BreathPuff}): a mob's own level, a player's surroundings (row temperature #145). Levels and players' wetness come from the server
 * ({@link TempClientState#CUES}); mobs' wetness is worked out here from water and rain. Vanilla particles only, tinted
 * by code. Skipped: invisible entities, spectators, the camera entity in first person (its own breath and sweat are
 * {@link TempClientFx}), anything past {@code bodyCueRange}; off with {@code bodyCues} false or Particles minimal.
 */
public final class BodyCues {

	private BodyCues() {}

	/** Mob id -> drip ticks left (CueRules#mobWetTimer). */
	private static final Map<Integer, Integer> MOB_WET = new HashMap<>();
	private static int ticks;
	private static boolean looked;
	@Nullable private static Field gravity;

	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer me = mc.player;
		ClientLevel level = mc.level;
		if (me == null || level == null || mc.isPaused()) return;
		letGo();
		if (!TempClientConfig.BODY_CUES.get()) return;
		int setting = mc.options.particles().get().getId();
		if (setting >= 2) return;
		ticks++;
		if (ticks % 200 == 0) prune(level);
		double range = TempClientConfig.BODY_CUE_RANGE.get();
		double r2 = range * range;
		boolean firstPerson = mc.options.getCameraType().isFirstPerson();
		RandomSource r = level.random;
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, me.getBoundingBox().inflate(range), LivingEntity::isAlive)) {
			if (e.isInvisible() || e.isSpectator() || e.distanceToSqr(me) > r2) continue;
			if (firstPerson && e == mc.getCameraEntity()) continue;
			int id = e.getId();
			int cue = TempClientState.CUES.getOrDefault(id, 0);
			boolean inWater = e.isInWater();
			int wet;
			if (e instanceof Player) {
				wet = CueRules.wet(cue);
			} else {
				int t = CueRules.mobWetTimer(MOB_WET.getOrDefault(id, 0), inWater, e.isInWaterOrRain() && !inWater);
				// burning, magma and hot floors dry mobs at once (row temperature #159)
				if (t > 0 && !inWater && (e.isOnFire() || com.SaintAlfonzo.creativeatmosphere.temperature.MagmaHeat.driesClient(e))) t = 0;
				if (t > 0) MOB_WET.put(id, t);
				else MOB_WET.remove(id);
				wet = CueRules.mobWetBucket(t);
			}
			if (wet > 0 && !inWater && CueRules.due(ticks, id, CueRules.withSetting(CueRules.dripEvery(wet), setting))) {
				drop(mc, e, r, wet);
			}
			Level lv = CueRules.level(cue);
			if (lv.steps() > 0 && !inWater && CueRules.due(ticks, id, CueRules.withSetting(CueRules.sweatEvery(lv), setting))) {
				sweat(mc, e, r, lv);
			}
			Level cold = CueRules.breath(cue);
			int every = cold == Level.COMFORTABLE ? 0 : e instanceof Player ? CueRules.PLAYER_BREATH : CueRules.breathEvery(cold);
			if (every > 0 && !e.isUnderWater() && CueRules.due(ticks, id, CueRules.withSetting(every, setting))) {
				breath(mc, e, r, cold, 0);
			}
		}
	}

	/** A water drop falling off the body, anywhere from the knees to the shoulders. */
	private static void drop(Minecraft mc, LivingEntity e, RandomSource r, int wet) {
		double w = e.getBbWidth(), h = e.getBbHeight();
		double x = e.getX() + (r.nextDouble() - 0.5) * w;
		double y = e.getY() + h * (0.25 + r.nextDouble() * 0.55);
		double z = e.getZ() + (r.nextDouble() - 0.5) * w;
		// frozen drops do not splash where they land (row temperature #149): falling nectar is the same drop without one
		Level around = ScreenDrops.around(e);
		boolean frozen = around == Level.FREEZING;
		Particle p = spawn(mc, frozen ? ParticleTypes.FALLING_NECTAR : ParticleTypes.FALLING_WATER, x, y, z, 0, 0, 0);
		if (p == null) return;
		int color = ScreenDrops.color(around, -1);
		if (color != -1) p.setColor((color >> 16 & 0xFF) / 255f, (color >> 8 & 0xFF) / 255f, (color & 0xFF) / 255f);
		if (frozen) {
			p.setLifetime(60);
			slow(p, 0.06f);
		}
		p.scale(CueRules.dripScale(wet));
	}

	/** A white droplet on the body surface, upper half: slides down slowly, then falls and splashes where it lands. */
	private static void sweat(Minecraft mc, LivingEntity e, RandomSource r, Level lv) {
		double a = r.nextDouble() * Math.PI * 2;
		double rad = e.getBbWidth() * 0.5 + 0.03;
		double x = e.getX() + Math.cos(a) * rad, z = e.getZ() + Math.sin(a) * rad;
		double y = e.getY() + e.getBbHeight() * (0.55 + r.nextDouble() * 0.38);
		sweatDrop(mc, x, y, z, CueRules.sweatScale(lv), 8 + r.nextInt(7));
	}

	/** A sliding drop and the tick it lets go. */
	private record Drop(Particle particle, long letGo) {}

	private static final java.util.ArrayDeque<Drop> SLIDING = new java.util.ArrayDeque<>();
	private static long now;

	/**
	 * A white sweat droplet that slides for {@code slide} ticks, then falls like any drip; vanilla's falling water turns
	 * into a splash on the ground (row temperature #133). Also the player's own in first person ({@link TempClientFx}).
	 */
	static void sweatDrop(Minecraft mc, double x, double y, double z, float scale, int slide) {
		Particle p = spawn(mc, ParticleTypes.FALLING_WATER, x, y, z, 0, -0.005, 0);
		if (p == null) return;
		p.setColor(1f, 1f, 1f);
		p.scale(scale);
		p.setLifetime(slide + 60);
		slow(p, 0.008f);
		if (SLIDING.size() < 256) SLIDING.add(new Drop(p, now + slide));
	}

	private static void letGo() {
		now++;
		SLIDING.removeIf(d -> {
			if (now < d.letGo() && d.particle().isAlive()) return false;
			slow(d.particle(), 0.06f); // vanilla's drip
			return true;
		});
	}

	/**
	 * One breath: white puffs pushed out of the mouth with the breather's own motion, which rise only once they have
	 * slowed ({@link BreathPuff}). {@code forward} blocks further out, for the player's own eyes.
	 */
	static void breath(Minecraft mc, LivingEntity e, RandomSource r, Level lv, double forward) {
		Vec3 look = e.getViewVector(1.0F), eye = e.getEyePosition();
		double fwd = e.getBbWidth() * 0.5 + 0.05 + forward;
		double size = Math.max(0.4, Math.min(1.5, e.getBbHeight() / 1.8));
		Vec3 mouth = eye.add(look.x * fwd, look.y * fwd - 0.12 * size, look.z * fwd);
		Vec3 own = new Vec3(e.getX() - e.xo, e.getY() - e.yo, e.getZ() - e.zo);
		float alpha = CueRules.breathAlpha(lv);
		for (int i = 0, n = CueRules.breathPuffs(lv); i < n; i++) {
			double push = 0.07 + 0.05 * r.nextDouble();
			Particle p = spawn(mc, BreathPuff.TYPE.get(), mouth.x, mouth.y, mouth.z,
					look.x * push + own.x + (r.nextDouble() - 0.5) * 0.015, look.y * push + own.y * 0.5 + (r.nextDouble() - 0.5) * 0.01,
					look.z * push + own.z + (r.nextDouble() - 0.5) * 0.015);
			if (p instanceof BreathPuff puff) puff.strength(alpha, (float) size);
		}
	}

	@Nullable
	private static Particle spawn(Minecraft mc, ParticleOptions type, double x, double y, double z, double vx, double vy, double vz) {
		return mc.particleEngine.createParticle(type, x, y, z, vx, vy, vz);
	}

	private static void look() {
		if (looked) return;
		looked = true;
		try {
			gravity = ObfuscationReflectionHelper.findField(Particle.class, "f_107226_"); // gravity
		} catch (RuntimeException missing) {
			gravity = null;
		}
	}

	private static void slow(Particle p, float g) {
		look();
		if (gravity == null) return;
		try {
			gravity.setFloat(p, g);
		} catch (ReflectiveOperationException | RuntimeException ignored) {
			// falls at the drip's own speed then
		}
	}

	private static void prune(ClientLevel level) {
		MOB_WET.keySet().removeIf(id -> level.getEntity(id) == null);
		TempClientState.CUES.keySet().removeIf(id -> level.getEntity(id) == null);
	}

	public static void clear() {
		MOB_WET.clear();
		SLIDING.clear();
		ticks = 0;
	}
}
