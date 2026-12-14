// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.HashMap;
import java.util.Map;

import com.SaintAlfonzo.creativeelements.ElementsConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Projectile temperature (CS-171, row temperature #104; plan_cold_sweat.md 11.6): a player hit by a stray's arrow, an
 * ice projectile or a snowball is cooled toward the middle of cold, by a Parched's arrow warmed toward the middle of
 * warm: at most [temperature.sources] projectilePoints a hit, never past the target ({@link HeatRules#projectile}).
 * Projectiles by entity id ("id=points"), arrows by the mob that shot them ("shooter id>points").
 */
public final class ProjectileTemp {

	private ProjectileTemp() {}

	private record Table(Map<ResourceLocation, Double> byType, Map<ResourceLocation, Double> byShooter) {}

	private static volatile Table table;
	private static volatile Object source;

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(ProjectileTemp::onImpact);
	}

	private static Table table() {
		Object src = ElementsConfig.TEMPERATURE.heat.projectiles.get();
		Table t = table;
		if (t != null && src == source) return t;
		Map<ResourceLocation, Double> type = new HashMap<>(), shooter = new HashMap<>();
		for (String s : ElementsConfig.TEMPERATURE.heat.projectiles.get()) {
			int gt = s.indexOf('>'), eq = s.indexOf('=');
			int at = gt >= 0 ? gt : eq;
			if (at <= 0) continue;
			ResourceLocation id = ResourceLocation.tryParse(s.substring(0, at).trim());
			double v;
			try {
				v = Double.parseDouble(s.substring(at + 1).trim());
			} catch (NumberFormatException bad) {
				continue;
			}
			if (id != null) (gt >= 0 ? shooter : type).put(id, v);
		}
		t = new Table(type, shooter);
		table = t;
		source = src;
		return t;
	}

	/** The target a projectile pulls a hit player toward, NaN for none. */
	static double target(Projectile p) {
		Table t = table();
		Double v = t.byType.get(ForgeRegistries.ENTITY_TYPES.getKey(p.getType()));
		if (v != null) return v;
		Entity owner = p.getOwner();
		if (p instanceof AbstractArrow && owner != null) {
			v = t.byShooter.get(ForgeRegistries.ENTITY_TYPES.getKey(owner.getType()));
			if (v != null) return v;
		}
		return Double.NaN;
	}

	private static void onImpact(ProjectileImpactEvent event) {
		if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof ServerPlayer player)) return;
		if (!WorldTemperature.enabled() || event.isCanceled() || TestImmunity.immune(player)) return;
		if (player.isCreative() || player.isSpectator() || player.isBlocking()) return;
		double target = target(event.getProjectile());
		if (Double.isNaN(target)) return;
		double body = BodyTemperature.get(player);
		BodyTemperature.set(player, HeatRules.projectile(body, target, ElementsConfig.TEMPERATURE.heat.projectilePoints.get(),
				TempScale.comfortableCenter(WorldTemperature.params())));
	}
}
