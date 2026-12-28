// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;

/**
 * Pretty Rain's snow in a blizzard (row temperature #153): {@code blizzardSnow} times the flakes and the speed. Whether
 * the camera stands in a blizzard ({@link Precipitation#blizzard}) is looked up once a second.
 */
public final class BlizzardSnow {

	private BlizzardSnow() {}

	private static final Field XD = ObfuscationReflectionHelper.findField(Particle.class, "f_107215_");
	private static final Field YD = ObfuscationReflectionHelper.findField(Particle.class, "f_107216_");
	private static final Field ZD = ObfuscationReflectionHelper.findField(Particle.class, "f_107217_");

	private static long next = Long.MIN_VALUE;
	private static boolean blizzard;
	/** The second flake of a doubled one does not double again. */
	private static boolean adding;

	/** The factor now: 1 outside a blizzard. */
	public static double factor(ClientLevel level) {
		long now = level.getGameTime();
		if (now >= next || next - now > 20) {
			next = now + 20;
			Entity camera = Minecraft.getInstance().getCameraEntity();
			blizzard = camera != null && Precipitation.blizzard(level, camera.blockPosition());
		}
		return blizzard ? TempClientConfig.BLIZZARD_SNOW.get() : 1;
	}

	/** How many more times this flake's spawn should run; 0 while one of those runs. */
	public static int more(ClientLevel level) {
		if (adding) return 0;
		double extra = factor(level) - 1;
		int whole = (int) Math.floor(extra);
		return whole + (level.random.nextDouble() < extra - whole ? 1 : 0);
	}

	/** Multiplies a flake's speed. Its fields are protected and no accessor compiles on SRG names, hence the reflection. */
	public static void speed(ClientLevel level, Particle flake) throws IllegalAccessException {
		double k = factor(level);
		if (k != 1) flake.setParticleSpeed(XD.getDouble(flake) * k, YD.getDouble(flake) * k, ZD.getDouble(flake) * k);
	}

	public static void adding(boolean on) {
		adding = on;
	}
}
