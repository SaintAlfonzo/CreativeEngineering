// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import biomesoplenty.init.ModParticles;
import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.mojang.math.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/**
 * Incubator particles (FTH plan 5.9, R7), sent from the server to players nearby:
 *
 * <ul>
 *   <li>Every incubator: a heartbeat of red dust at the sac every {@code pulseInterval} ticks (a beat and a weaker
 *   second beat 6 ticks later), with a {@code dripChance} of a Biomes O' Plenty blood drip under it.</li>
 *   <li>Big incubators as well: a steady blood drip under the mass every {@code bigDripInterval} ticks, with falling
 *   flesh chunks (BOP Flesh item particles, as in the conversion effect) at {@code bigChunkChance}.</li>
 *   <li>Mains as well: a slow ring of dark-red dust circling at mid height.</li>
 * </ul>
 */
public final class IncubatorParticles {

	private static final DustParticleOptions PULSE = new DustParticleOptions(new Vector3f(0.75F, 0.05F, 0.08F), 1.4F);
	private static final DustParticleOptions RING = new DustParticleOptions(new Vector3f(0.35F, 0.0F, 0.02F), 1.0F);
	private static final ResourceLocation FLESH = new ResourceLocation("biomesoplenty", "flesh");
	private static ItemParticleOption chunk;

	private IncubatorParticles() {}

	static void tick(ServerLevel level, IncubatorData.Incubator inc, Mob mob, int phase) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		RandomSource r = level.getRandom();
		double w = mob.getBbWidth();
		double h = mob.getBbHeight();
		double x = mob.getX();
		double y = mob.getY();
		double z = mob.getZ();
		int pulse = cfg.pulseInterval.get();
		double sacY = y + h * (inc.big ? 0.6 : 0.5);
		if (phase % pulse == 0 || phase % pulse == 6) {
			int count = phase % pulse == 0 ? cfg.pulseCount.get() : cfg.pulseCount.get() / 2;
			if (count > 0) level.sendParticles(PULSE, x, sacY, z, count, w * 0.3, h * 0.15, w * 0.3, 0.0);
			if (phase % pulse == 0 && r.nextDouble() < cfg.dripChance.get()) drip(level, x, y + h * (inc.big ? 0.45 : 0.3), z, w * 0.3);
		}
		if (inc.big && phase % cfg.bigDripInterval.get() == 0) {
			double dy = y + h * 0.45;
			drip(level, x, dy, z, w * 0.4);
			if (r.nextDouble() < cfg.bigChunkChance.get()) {
				ItemParticleOption c = chunk();
				if (c != null) {
					level.sendParticles(c, x + (r.nextDouble() - 0.5) * w * 0.8, dy, z + (r.nextDouble() - 0.5) * w * 0.8, 0,
							0.0, -0.05, 0.0, 1.0);
				}
			}
		}
		if (inc.isMain() && phase % cfg.ringInterval.get() == 0) {
			int points = cfg.ringPoints.get();
			double radius = w / 2.0 + 0.6;
			double base = (phase / (double) cfg.ringInterval.get()) * (Math.PI * 2 / 48.0);
			for (int i = 0; i < points; i++) {
				double a = base + i * Math.PI * 2 / points;
				level.sendParticles(RING, x + Math.cos(a) * radius, y + h * 0.5, z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
			}
		}
	}

	private static void drip(ServerLevel level, double x, double y, double z, double spread) {
		ParticleOptions blood = blood();
		if (blood != null) level.sendParticles(blood, x, y, z, 1, spread, 0.0, spread, 0.0);
	}

	@Nullable
	private static ParticleOptions blood() {
		return ModParticles.DRIPPING_BLOOD.isPresent() ? ModParticles.DRIPPING_BLOOD.get() : null;
	}

	@Nullable
	private static ItemParticleOption chunk() {
		if (chunk == null) {
			Item item = ForgeRegistries.ITEMS.getValue(FLESH);
			if (item == null || item == Items.AIR) return null;
			chunk = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item));
		}
		return chunk;
	}
}
