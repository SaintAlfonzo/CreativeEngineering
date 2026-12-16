// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.CueRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules.Feature;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempEffects;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;

/**
 * The small visible signs of a body temperature level (plan_cold_sweat.md 2.6), local player in first person only (in
 * third person, and on other players and mobs, {@link BodyCues} shows them, row temperature #96): visible breath at
 * chilly and colder (a puff in front of the face every 2 s), minor sweating at warm (a water drip from the head every 2 s) and sweating at hot and burning (every half
 * second). Vanilla particles, no textures. Shivering, the ice overlay, view sway and heat blur are Cold Sweat's own
 * (ColdSweatVisuals).
 */
public final class TempClientFx {

	private TempClientFx() {}

	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.isPaused() || player.isSpectator() || player.isInvisible()) return;
		// first person only; in third person the player's own cues are BodyCues' (row temperature #96)
		if (!mc.options.getCameraType().isFirstPerson() || mc.getCameraEntity() != player) return;
		Level level = TempEffects.activeLevel(player);
		if (level == Level.COMFORTABLE) return;
		RandomSource r = player.getRandom();
		int t = player.tickCount;
		if (EffectRules.has(level, Feature.BREATH) && t % 40 == 0 && !player.isUnderWater()) {
			Vec3 eye = player.getEyePosition();
			Vec3 look = player.getLookAngle();
			Vec3 at = eye.add(look.scale(0.6)).add(0, -0.15, 0);
			for (int i = 0; i < 2; i++) {
				mc.level.addParticle(ParticleTypes.POOF, at.x, at.y, at.z, look.x * 0.02 + (r.nextDouble() - 0.5) * 0.01,
						0.005, look.z * 0.02 + (r.nextDouble() - 0.5) * 0.01);
			}
		}
		// spicy food cancels sweating with the other heat penalties (2.13)
		boolean spicy = com.SaintAlfonzo.creativeatmosphere.temperature.FoodTemp.spicy(player);
		int sweatEvery = EffectRules.active(level, Feature.SWEAT, spicy) ? 10
				: EffectRules.active(level, Feature.SWEAT_MINOR, spicy) ? 40 : 0;
		if (sweatEvery > 0 && t % sweatEvery == 0 && !player.isInWater()) {
			double a = r.nextDouble() * Math.PI * 2;
			double x = player.getX() + Math.cos(a) * 0.3, z = player.getZ() + Math.sin(a) * 0.3;
			double y = player.getEyeY() - 0.05 - r.nextDouble() * 0.2;
			BodyCues.sweatDrop(mc, x, y, z, CueRules.sweatScale(level), 2 + r.nextInt(3));
		}
	}

	public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		TempClientState.clear();
		BodyCues.clear();
		com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.clearSynced();
	}
}
