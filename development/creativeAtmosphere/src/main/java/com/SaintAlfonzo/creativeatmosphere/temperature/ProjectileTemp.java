// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Projectile temperature (CS-171, CS-198, row temperature #104; plan_cold_sweat.md 11.6, 11.16): a player hit by a
 * stray's arrow, an ice projectile, a snowball or a falling icicle is cooled toward the middle of cold, by a Parched's
 * arrow warmed toward the middle of warm: each line's points a hit (snowball 3, the rest 6; [temperature.sources]
 * projectilePoints when a line names none), never past the target ({@link HeatRules#projectile}). Projectiles and
 * falling blocks by entity id ("id=target[,points]"), arrows by the mob that shot them ("shooter id>target[,points]").
 * Melee hits by a mob holding an item ("mob id@item id=target[,points]"): a stray's icicle cools 6 like the ice
 * projectiles (CS-209).
 * Throwing a snowball or an ice ball puts the item on a cooldown like an ender pearl ([temperature.sources]
 * throwCooldowns: snowball 5 ticks, ice ball 10).
 */
public final class ProjectileTemp {

	private ProjectileTemp() {}

	/** A target value and the most one hit moves the body (NaN: projectilePoints). */
	record Pull(double target, double points) {}

	private record Table(Map<ResourceLocation, Pull> byType, Map<ResourceLocation, Pull> byShooter,
						 Map<String, Pull> byHeld, Map<ResourceLocation, Integer> cooldowns) {}

	private static volatile Table table;
	private static volatile Object source, cooldownSource;

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(ProjectileTemp::onImpact);
		MinecraftForge.EVENT_BUS.addListener(ProjectileTemp::onHurt);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProjectileTemp::onThrow);
	}

	private static Table table() {
		Object src = AtmosphereConfig.TEMPERATURE.heat.projectiles.get();
		Object cds = AtmosphereConfig.TEMPERATURE.heat.throwCooldowns.get();
		Table t = table;
		if (t != null && src == source && cds == cooldownSource) return t;
		Map<ResourceLocation, Pull> type = new HashMap<>(), shooter = new HashMap<>();
		Map<String, Pull> held = new HashMap<>();
		for (String s : AtmosphereConfig.TEMPERATURE.heat.projectiles.get()) {
			int gt = s.indexOf('>'), eq = s.indexOf('='), atSign = s.indexOf('@');
			if (atSign > 0 && eq > atSign) {
				// melee: "mob id@held item id=target[,points]" (CS-209)
				ResourceLocation mob = ResourceLocation.tryParse(s.substring(0, atSign).trim());
				ResourceLocation item = ResourceLocation.tryParse(s.substring(atSign + 1, eq).trim());
				Pull pull = parsePull(s.substring(eq + 1));
				if (mob != null && item != null && pull != null) held.put(mob + "@" + item, pull);
				continue;
			}
			int at = gt >= 0 ? gt : eq;
			if (at <= 0) continue;
			ResourceLocation id = ResourceLocation.tryParse(s.substring(0, at).trim());
			Pull pull = parsePull(s.substring(at + 1));
			if (id != null && pull != null) (gt >= 0 ? shooter : type).put(id, pull);
		}
		Map<ResourceLocation, Integer> cooldowns = new HashMap<>();
		for (String s : AtmosphereConfig.TEMPERATURE.heat.throwCooldowns.get()) {
			int eq = s.indexOf('=');
			if (eq <= 0) continue;
			ResourceLocation id = ResourceLocation.tryParse(s.substring(0, eq).trim());
			try {
				int ticks = Integer.parseInt(s.substring(eq + 1).trim());
				if (id != null && ticks > 0) cooldowns.put(id, ticks);
			} catch (NumberFormatException bad) {
				// skipped
			}
		}
		t = new Table(type, shooter, held, cooldowns);
		table = t;
		source = src;
		cooldownSource = cds;
		return t;
	}

	/** "target" or "target,points"; null when unreadable. */
	@Nullable
	static Pull parsePull(String text) {
		String[] parts = text.split(",");
		try {
			double target = Double.parseDouble(parts[0].trim());
			double points = parts.length > 1 ? Double.parseDouble(parts[1].trim()) : Double.NaN;
			return new Pull(target, points);
		} catch (NumberFormatException bad) {
			return null;
		}
	}

	/** What a projectile pulls a hit player toward, null for none. */
	@Nullable
	static Pull pull(Entity p) {
		Table t = table();
		Pull v = t.byType.get(ForgeRegistries.ENTITY_TYPES.getKey(p.getType()));
		if (v != null) return v;
		Entity owner = p instanceof Projectile pr ? pr.getOwner() : null;
		if (p instanceof AbstractArrow && owner != null) return t.byShooter.get(ForgeRegistries.ENTITY_TYPES.getKey(owner.getType()));
		return null;
	}

	private static void onImpact(ProjectileImpactEvent event) {
		if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof ServerPlayer player)) return;
		if (event.isCanceled() || player.isBlocking()) return;
		apply(player, event.getProjectile());
	}

	/** Immersive Weathering's falling icicle: its damage names no entity, only this message id. */
	private static final String FALLING_ICICLE = "fallingIcicle";
	private static final ResourceLocation FALLING_ICICLE_TYPE = new ResourceLocation("immersive_weathering", "falling_icicle");

	/**
	 * Falling blocks (Immersive Weathering's falling icicle) are no projectiles: they count when they hurt. A mob's
	 * melee hit counts by the item in its main hand (a stray's icicle, CS-209).
	 */
	private static void onHurt(LivingHurtEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		Entity direct = event.getSource().getDirectEntity();
		if (direct == null) {
			if (FALLING_ICICLE.equals(event.getSource().getMsgId())) apply(player, table().byType.get(FALLING_ICICLE_TYPE));
			return;
		}
		if (direct instanceof Projectile) return;
		if (direct instanceof net.minecraft.world.entity.LivingEntity mob) {
			if (event.getSource().isProjectile() || player.isBlocking()) return;
			apply(player, held(mob));
			return;
		}
		apply(player, pull(direct));
	}

	/** What a mob's melee hit pulls toward, by the item it holds; null for none. */
	@Nullable
	static Pull held(net.minecraft.world.entity.LivingEntity mob) {
		Table t = table();
		if (t.byHeld.isEmpty()) return null;
		ResourceLocation item = ForgeRegistries.ITEMS.getKey(mob.getMainHandItem().getItem());
		ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
		return item == null || type == null ? null : t.byHeld.get(type + "@" + item);
	}

	private static void apply(ServerPlayer player, Entity projectile) {
		apply(player, pull(projectile));
	}

	private static void apply(ServerPlayer player, @Nullable Pull pull) {
		if (pull == null) return;
		if (!WorldTemperature.enabled() || TestImmunity.immune(player)) return;
		if (player.isCreative() || player.isSpectator()) return;
		double points = Double.isNaN(pull.points) ? AtmosphereConfig.TEMPERATURE.heat.projectilePoints.get() : pull.points;
		double body = BodyTemperature.get(player);
		BodyTemperature.set(player, HeatRules.projectile(body, pull.target, points,
				TempScale.comfortableCenter(WorldTemperature.params())));
	}

	/** Cooldown on throw (CS-198): applied before the throw, so this throw goes and the next waits. */
	private static void onThrow(PlayerInteractEvent.RightClickItem event) {
		if (event.isCanceled() || event.getLevel().isClientSide) return;
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty()) return;
		Integer ticks = table().cooldowns.get(ForgeRegistries.ITEMS.getKey(stack.getItem()));
		if (ticks == null || event.getEntity().getCooldowns().isOnCooldown(stack.getItem())) return;
		event.getEntity().getCooldowns().addCooldown(stack.getItem(), ticks);
	}
}
