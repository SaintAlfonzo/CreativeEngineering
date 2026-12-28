// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.conversion.UnconvertedDeathEvent;
import com.SaintAlfonzo.creativeflesh.mob.FleshMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Incubators and lifeforce (FTH plan section 5, plan_creative_flesh.md D7): the Forge events. State lives in
 * {@link IncubatorData} per level; spawn spots and emerging in {@link IncubatorSpawning}; particles in
 * {@link IncubatorParticles}; Herpad and Cradle summons in {@link IncubatorSummons}.
 *
 * <ul>
 *   <li>Join: an incubator registers (a sub of its chunk's claimer, or a new main), becomes persistent; a Big
 *   Incubator floats and, loaded from disk, is nudged next tick (5.10). A mob saved mid-emergence gets its AI back.</li>
 *   <li>Leave: a killed or discarded incubator is removed (a main's oldest sub takes over); a spawned mob that is
 *   discarded (despawned) refunds its cost to its spawner's main, a killed one only drops its record.</li>
 *   <li>{@link UnconvertedDeathEvent}: LF to the claimer of the death chunk (5.4).</li>
 *   <li>Level tick: passive gain every second for mains whose chunk is loaded, spawn tries, buffs, promotion,
 *   particles, emerging.</li>
 *   <li>{@code LivingSpawnEvent.CheckSpawn}: no natural flesh mob spawn in a claimed chunk (R5; the D10 hook).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IncubatorEvents {

	/** New Big Incubator UUID -> the small main it is promoted for (5.8), filled just before the spawn is added. */
	private static final Map<UUID, UUID> PROMOTING = new HashMap<>();
	/** Big Incubators loaded from disk, nudged on the next tick of their level. */
	private static final Map<UUID, ResourceKey<Level>> NUDGE = new HashMap<>();

	private IncubatorEvents() {}

	static boolean on() {
		return CFConfig.INCUBATORS.enabled.get();
	}

	public static boolean isIncubator(Entity entity) {
		return IncubatorPool.isIncubator(entity.getType());
	}

	public static boolean isBig(Entity entity) {
		return IncubatorPool.BIG_INCUBATOR.equals(EntityType.getKey(entity.getType()));
	}

	// ---- join, leave -----------------------------------------------------------------------------------------------

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level)) return;
		Entity entity = event.getEntity();
		if (entity instanceof Mob mob && mob.getPersistentData().contains(IncubatorSpawning.EMERGING_TAG)
				&& !IncubatorSpawning.isEmerging(mob)) {
			IncubatorSpawning.finish(mob);
		}
		if (!on() || !isIncubator(entity) || !(entity instanceof Mob mob)) return;
		mob.setPersistenceRequired();
		boolean big = isBig(mob);
		if (big) {
			mob.setNoGravity(true);
			mob.setDeltaMovement(Vec3.ZERO);
			if (event.loadedFromDisk()) NUDGE.put(mob.getUUID(), level.dimension());
		}
		IncubatorData data = IncubatorData.get(level);
		UUID promotedFor = PROMOTING.remove(mob.getUUID());
		IncubatorData.Incubator old = promotedFor == null ? null : data.byId(promotedFor);
		if (old != null && data.byId(mob.getUUID()) == null) {
			data.promote(old, mob.getUUID(), mob.blockPosition(), CFConfig.INCUBATORS.promoteCost.get());
		} else {
			data.register(mob.getUUID(), mob.blockPosition(), big);
		}
	}

	@SubscribeEvent
	public static void onLeave(EntityLeaveLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level)) return;
		Entity entity = event.getEntity();
		Entity.RemovalReason reason = entity.getRemovalReason();
		if (reason == null) return;
		boolean gone = reason.shouldDestroy() || reason == Entity.RemovalReason.CHANGED_DIMENSION;
		if (!gone || !(entity instanceof Mob)) return;
		IncubatorData data = IncubatorData.get(level);
		if (data.isEmpty()) return;
		if (isIncubator(entity)) {
			data.remove(entity.getUUID());
			return;
		}
		Map.Entry<IncubatorData.Incubator, Double> paid = data.forgetSpawn(entity.getUUID());
		if (paid == null || reason != Entity.RemovalReason.DISCARDED) return;
		if (entity.getPersistentData().getBoolean(IncubatorSummons.BURST_TAG)) return;
		IncubatorData.Incubator main = data.mainOf(paid.getKey());
		if (main != null) data.addLf(main, paid.getValue() * CFConfig.INCUBATORS.despawnRefund.get());
	}

	// ---- lifeforce in (5.4) ----------------------------------------------------------------------------------------

	@SubscribeEvent
	public static void onUnconvertedDeath(UnconvertedDeathEvent event) {
		if (!on()) return;
		LivingEntity victim = event.getEntity();
		if (!(victim.level instanceof ServerLevel level)) return;
		IncubatorData data = IncubatorData.get(level);
		if (data.isEmpty()) return;
		IncubatorData.Incubator main = data.claimerAt(victim.blockPosition());
		if (main == null || main.id.equals(victim.getUUID())) return;
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		double lf = FleshMobs.isFlesh(victim)
				? IncubatorPool.cost(victim.getType()) * cfg.fleshDeathShare.get()
				: victim.getMaxHealth() * cfg.lfPerHealth.get();
		data.addLf(main, lf);
	}

	// ---- no damage while emerging, no natural spawns in claims -----------------------------------------------------

	@SubscribeEvent
	public static void onAttack(LivingAttackEvent event) {
		if (IncubatorSpawning.isEmerging(event.getEntity()) && !event.getSource().isBypassInvul()) event.setCanceled(true);
	}

	/**
	 * R5: in a claimed chunk only incubators spawn flesh mobs. Natural spawns of flesh mobs are off since D2 (FTH plan
	 * 3.1); this denies them in claims for when D10 brings the natural pool back.
	 */
	@SubscribeEvent
	public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		if (!on()) return;
		switch (event.getSpawnReason()) {
			case NATURAL, CHUNK_GENERATION -> { }
			default -> { return; }
		}
		if (!FleshMobs.isFleshType(event.getEntity().getType())) return;
		if (!(event.getLevel() instanceof ServerLevelAccessor accessor)) return;
		ServerLevel level = accessor.getLevel();
		if (IncubatorData.get(level).claimerAt(new BlockPos(event.getX(), event.getY(), event.getZ())) != null) {
			event.setResult(Event.Result.DENY);
		}
	}

	// ---- level tick ------------------------------------------------------------------------------------------------

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		IncubatorSpawning.tickEmerging(level);
		if (!on()) return;
		nudges(level);
		IncubatorData data = IncubatorData.get(level);
		if (data.isEmpty()) return;
		long time = level.getGameTime();
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		for (IncubatorData.Incubator inc : data.all()) {
			if (data.byId(inc.id) == null) continue;
			if (inc.isMain() && time % 20 == 0 && level.hasChunk(inc.pos.getX() >> 4, inc.pos.getZ() >> 4)) {
				data.addLf(inc, data.gainPerMinute(inc) / 60.0);
			}
			if (!(level.getEntity(inc.id) instanceof Mob mob) || !mob.isAlive()) continue;
			BlockPos pos = mob.blockPosition();
			if (!pos.equals(inc.pos)) data.register(inc.id, pos, inc.big);
			int phase = (int) ((time + (inc.id.getLeastSignificantBits() & 0xFFFF)) & Integer.MAX_VALUE);
			int interval = cfg.spawnInterval.get();
			if (phase % interval == 0) IncubatorSummons.trySpawn(level, data, inc, mob, false);
			else if (phase % interval == interval / 2) IncubatorSummons.trySpawn(level, data, inc, mob, true);
			if (inc.isMain()) {
				if (phase % cfg.buffInterval.get() == 0) buffs(level, inc, mob);
				if (phase % 100 == 0 && !inc.big) IncubatorSummons.tryPromote(level, data, inc, mob);
			}
			if (cfg.particles.get()) IncubatorParticles.tick(level, inc, mob, phase);
		}
	}

	private static void nudges(ServerLevel level) {
		if (NUDGE.isEmpty()) return;
		Iterator<Map.Entry<UUID, ResourceKey<Level>>> it = NUDGE.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ResourceKey<Level>> e = it.next();
			if (e.getValue() != level.dimension()) continue;
			it.remove();
			if (level.getEntity(e.getKey()) instanceof Mob mob && mob.isAlive()) IncubatorSummons.nudge(level, mob);
		}
	}

	/** 5.7: Strength, Regeneration and Resistance (ambient, no particles) to flesh mobs in range of a main. */
	private static void buffs(ServerLevel level, IncubatorData.Incubator main, Mob mob) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		int radius = main.big ? cfg.bigBuffRadius.get() : cfg.smallBuffRadius.get();
		if (radius <= 0) return;
		int strength = main.big ? cfg.bigStrength.get() : cfg.smallStrength.get();
		int regen = main.big ? cfg.bigRegeneration.get() : cfg.smallRegeneration.get();
		int resistance = main.big ? cfg.bigResistance.get() : cfg.smallResistance.get();
		if (strength + regen + resistance == 0) return;
		int duration = cfg.buffDuration.get();
		double r2 = (double) radius * radius;
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(radius),
				e -> e.isAlive() && FleshMobs.isFlesh(e) && e.distanceToSqr(mob) <= r2)) {
			give(target, MobEffects.DAMAGE_BOOST, strength, duration);
			give(target, MobEffects.REGENERATION, regen, duration);
			give(target, MobEffects.DAMAGE_RESISTANCE, resistance, duration);
		}
	}

	private static void give(LivingEntity target, MobEffect effect, int level, int duration) {
		if (level <= 0) return;
		target.addEffect(new MobEffectInstance(effect, duration, level - 1, true, false));
	}

	/** Marks a Big Incubator about to be added as the promotion of {@code oldMain}. */
	static void promoting(UUID newBig, UUID oldMain) {
		PROMOTING.put(newBig, oldMain);
	}

	static void notPromoting(UUID newBig) {
		PROMOTING.remove(newBig);
	}
}
