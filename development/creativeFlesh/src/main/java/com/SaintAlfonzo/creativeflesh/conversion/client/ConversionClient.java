// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.conversion.client;

import com.SaintAlfonzo.creativeflesh.conversion.ConversionNet;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Client side of {@link ConversionNet} (FTH plan 4.1, 4.3). Loaded only through {@code DistExecutor}.
 *
 * <p>Effect: red dust spread through the old hitbox and Biomes O' Plenty Flesh item-break particles, scaled up, thrown
 * out a little and falling with the particle's own gravity. Shake: {@link #CONVERTING} in the client entity's persistent
 * data (never saved or synced; gone with the entity), read by {@code ConvertingShakeMixin}.
 */
public final class ConversionClient {

	/** Client-only flag in the entity's persistent data: the standing-conversion shake. */
	public static final String CONVERTING = "creativeflesh.converting";

	private static final ResourceLocation FLESH = new ResourceLocation("biomesoplenty", "flesh");
	private static final Vector3f DARK_RED = new Vector3f(0.55F, 0.02F, 0.03F);
	private static final Vector3f RED = new Vector3f(0.75F, 0.08F, 0.08F);

	private ConversionClient() {}

	public static void effect(ConversionNet.Effect effect) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null) return;
		RandomSource random = level.getRandom();
		AABB box = effect.box();
		for (int i = 0; i < effect.dust(); i++) {
			DustParticleOptions dust = new DustParticleOptions(random.nextBoolean() ? RED : DARK_RED,
					1.0F + random.nextFloat());
			level.addParticle(dust, x(box, random), y(box, random), z(box, random), 0.0, 0.0, 0.0);
		}
		Item item = ForgeRegistries.ITEMS.getValue(FLESH);
		ItemStack stack = new ItemStack(item == null || item == Items.AIR ? Items.ROTTEN_FLESH : item);
		ItemParticleOption chunk = new ItemParticleOption(ParticleTypes.ITEM, stack);
		for (int i = 0; i < effect.chunks(); i++) {
			Particle p = mc.particleEngine.createParticle(chunk, x(box, random), y(box, random), z(box, random),
					(random.nextDouble() - 0.5) * 0.15, random.nextDouble() * 0.1, (random.nextDouble() - 0.5) * 0.15);
			if (p != null) p.scale(effect.chunkScale());
		}
	}

	public static void converting(ConversionNet.Converting msg) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		Entity entity = level.getEntity(msg.entityId());
		if (entity == null) return;
		if (msg.on()) entity.getPersistentData().putBoolean(CONVERTING, true);
		else entity.getPersistentData().remove(CONVERTING);
	}

	private static double x(AABB box, RandomSource r) {
		return box.minX + r.nextDouble() * (box.maxX - box.minX);
	}

	private static double y(AABB box, RandomSource r) {
		return box.minY + r.nextDouble() * (box.maxY - box.minY);
	}

	private static double z(AABB box, RandomSource r) {
		return box.minZ + r.nextDouble() * (box.maxZ - box.minZ);
	}
}
