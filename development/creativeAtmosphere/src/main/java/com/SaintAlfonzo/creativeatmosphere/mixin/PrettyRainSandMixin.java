// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sand winds (row {@code misc-gameplay #12}): Pretty Rain blew sand over sandy ground in any rain; now only in thunder,
 * 1.5 times as high and 1.5 to 2 times as far from the player as its rain and snow ({@code particleRadius} is one
 * setting for all three, so only the dust and tumbleweeds move out here).
 */
@Pseudo
@Mixin(targets = "com.leclowndu93150.particlerain.WeatherParticleSpawner", remap = false)
public abstract class PrettyRainSandMixin {

	@Shadow(remap = false)
	public static boolean doesThisBlockHaveDustBlowing(Biome.Precipitation precipitation, ClientLevel level, BlockPos pos, Holder<Biome> biome) {
		throw new AssertionError();
	}

	@Unique
	private static boolean creativeatmosphere$is(ParticleOptions type, String path) {
		ResourceLocation id = ForgeRegistries.PARTICLE_TYPES.getKey(type.getType());
		return id != null && id.getNamespace().equals("particlerain") && id.getPath().equals(path);
	}

	@Inject(method = "doesThisBlockHaveDustBlowing", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$thunderOnly(Biome.Precipitation precipitation, ClientLevel level, BlockPos pos,
			Holder<Biome> biome, CallbackInfoReturnable<Boolean> cir) {
		if (!level.isThundering()) cir.setReturnValue(false);
	}

	@Redirect(method = "spawnParticle", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/client/multiplayer/ClientLevel;m_7106_(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private static void creativeatmosphere$farther(ClientLevel level, ParticleOptions type, double x, double y, double z,
			double vx, double vy, double vz) {
		try {
			Entity cam = Minecraft.getInstance().getCameraEntity();
			if (cam != null && (creativeatmosphere$is(type, "dust") || creativeatmosphere$is(type, "shrub"))) {
				double f = 1.5 + 0.5 * level.random.nextDouble();
				double fx = cam.getX() + (x - cam.getX()) * f, fz = cam.getZ() + (z - cam.getZ()) * f;
				BlockPos far = new BlockPos(fx, y, fz);
				if (level.hasChunk(far.getX() >> 4, far.getZ() >> 4)
						&& doesThisBlockHaveDustBlowing(Biome.Precipitation.NONE, level, far, level.getBiome(far))) {
					double ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, far.getX(), far.getZ());
					if (Math.abs(ground - y) < 12.0) {
						x = fx;
						y = ground;
						z = fz;
					}
				}
				// the dust band reaches about 3.5 blocks up from the ground
				if (creativeatmosphere$is(type, "dust")) y += level.random.nextDouble() * 1.75;
			}
		} catch (Throwable t) {
			HookFaults.once("PrettyRainSandMixin", t);
		}
		level.addParticle(type, x, y, z, vx, vy, vz);
	}
}
