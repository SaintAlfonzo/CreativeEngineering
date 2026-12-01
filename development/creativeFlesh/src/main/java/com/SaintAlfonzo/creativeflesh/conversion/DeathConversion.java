// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.conversion;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.mob.FleshMobs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Death conversion (FTH plan 4.2, R1, R3, R9): a victim killed by a flesh mob ({@code source.getEntity()}, so the Flesh
 * Pillager's {@code creativeflesh.slash} and projectiles count) inside the Visceral Heap and not burning comes back as
 * the flesh mob {@link FleshConversions#targetOf} names. Players: the death and the Corpse mod's corpse go on untouched
 * and a Flesh Humanoid spawns at the death spot.
 *
 * <p>Order: {@code LivingDeathEvent} at LOWEST (skipped when canceled) only records the death; at the end of the server
 * tick the new mob is spawned and a non-player victim's body is discarded. By then {@code die()} has dropped the
 * victim's loot and XP as usual (kept, not replaced), so only the death animation is cut. Every death that does not
 * convert posts {@link UnconvertedDeathEvent} (the D7 lifeforce hook).
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DeathConversion {

	private record Pending(ResourceKey<Level> dimension, LivingEntity victim, ResourceLocation target, Vec3 pos,
			float yRot, float xRot, AABB box) {}

	private static final List<Pending> PENDING = new ArrayList<>();

	private DeathConversion() {}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onDeath(LivingDeathEvent event) {
		LivingEntity victim = event.getEntity();
		if (!(victim.level instanceof ServerLevel level)) return;
		DamageSource source = event.getSource();
		ResourceLocation target = convertsTo(level, victim, source);
		if (target == null) {
			MinecraftForge.EVENT_BUS.post(new UnconvertedDeathEvent(victim, source));
			return;
		}
		for (Pending p : PENDING) if (p.victim() == victim) return;
		PENDING.add(new Pending(level.dimension(), victim, target, victim.position(), victim.getYRot(),
				victim.getXRot(), victim.getBoundingBox()));
	}

	/** What this death converts to, or null (FTH plan 4.2 conditions). */
	private static ResourceLocation convertsTo(ServerLevel level, LivingEntity victim, DamageSource source) {
		if (!CFConfig.CONVERSION.death.get()) return null;
		if (!FleshMobs.isFlesh(source.getEntity()) || FleshMobs.isFlesh(victim)) return null;
		if (victim.isOnFire() || !FleshConversions.inHeap(level, victim.blockPosition())) return null;
		if (victim instanceof Player player && player.isSpectator()) return null;
		return FleshConversions.targetOf(victim);
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
		MinecraftServer server = event.getServer();
		List<Pending> batch = new ArrayList<>(PENDING);
		PENDING.clear();
		for (Pending p : batch) {
			ServerLevel level = server.getLevel(p.dimension());
			if (level == null) continue;
			LivingEntity victim = p.victim();
			Mob mob = FleshConversions.spawn(level, p.target(), p.pos(), p.yRot(), p.xRot(), MobSpawnType.CONVERSION);
			if (mob == null) {
				CreativeFlesh.LOGGER.warn("[creativeflesh] death conversion of {} to {} failed", victim, p.target());
				continue;
			}
			FleshConversions.carryOver(victim, mob);
			if (!(victim instanceof Player) && !victim.isRemoved()) victim.discard();
			FleshConversions.effect(level, p.box());
		}
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		PENDING.clear();
	}
}
