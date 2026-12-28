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
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;

/**
 * The small visible signs of a body temperature level (plan_cold_sweat.md 2.6), local player in first person only (in
 * third person, and on other players and mobs, {@link BodyCues} shows them, row temperature #96): visible breath in
 * chilly and colder surroundings (every 5 s), held items shaking at cold and freezing, minor sweating at warm (a water drip from the head every 2 s) and sweating at hot and burning (every half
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
		RandomSource r = player.getRandom();
		int t = player.tickCount;
		// breath follows the surroundings: one every 5 s (row temperature #145)
		Level cold = TempClientState.known ? CueRules.breath(TempClientState.CUES.getOrDefault(player.getId(), 0)) : Level.COMFORTABLE;
		if (cold != Level.COMFORTABLE && t % CueRules.PLAYER_BREATH == 0 && !player.isUnderWater()) {
			BodyCues.breath(mc, player, r, cold, 0.25);
		}
		Level level = TempEffects.activeLevel(player);
		if (level == Level.COMFORTABLE) return;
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

	/**
	 * RenderHandEvent: what is held shakes at cold and shakes more at freezing (row temperature #144); the view itself
	 * shakes only at freezing (Cold Sweat's shiver, range in default_player.json).
	 */
	public static void onRenderHand(RenderHandEvent event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) return;
		double by = CueRules.handShake(TempEffects.activeLevel(player));
		if (by <= 0) return;
		double t = player.tickCount + event.getPartialTick() + (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND ? 0 : 7);
		double wave = 0.6 + 0.4 * Math.sin(t / 9); // shivers come and go
		event.getPoseStack().translate(Math.sin(t * 2.7) * by * wave, Math.sin(t * 3.4 + 1) * by * wave, 0);
	}

	public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		TempClientState.clear();
		BodyCues.clear();
		com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.clearSynced();
	}
}
