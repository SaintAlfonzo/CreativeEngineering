// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import java.util.List;

import com.SaintAlfonzo.creativecommon.CommonClientConfig;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.SaintAlfonzo.creativecommon.effect.WireHold;
import com.SaintAlfonzo.creativecommon.effect.Shocked;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Shocked on the local player ({@code effect/Shocked}): ignores the keys its level blocks and narrows the view. Looking
 * around is stopped by {@code mixin/EntityTurnShockedMixin}, moving items by {@code mixin/MultiPlayerGameModeShockedMixin}.
 */
public final class ShockedClient {

	private static int lastLevel;
	private static float zoom = 1, lastZoom = 1;
	/** Tier of the live wire hold on the local player (effect/WireHold), 0 when free. */
	private static int holdTier;
	/** Jump and crouch keys were down last tick: only a new press breaks a hold (R94). */
	private static boolean jumpWasDown, crouchWasDown;

	private ShockedClient() {}

	/** True when Shocked stops the thing that starts at acting level {@code from} ({@link ShockRules}). */
	public static boolean blocks(int from) {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && Shocked.acting(player) >= from;
	}

	/** The server held the local player at {@code tier} (1 to 3), or freed it (0). A key already down must be pressed again. */
	public static void held(int tier) {
		holdTier = tier;
		jumpWasDown = crouchWasDown = true;
	}

	/** Closes an open container or inventory screen. False when none is open. */
	public static boolean closeContainerScreen() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || !(minecraft.screen instanceof AbstractContainerScreen<?>)) return false;
		minecraft.player.closeContainer();
		return true;
	}

	@SubscribeEvent
	public static void onMove(MovementInputUpdateEvent event) {
		if (!blocks(ShockRules.WALK)) return;
		event.getInput().forwardImpulse = 0;
		event.getInput().leftImpulse = 0;
		event.getInput().up = event.getInput().down = event.getInput().left = event.getInput().right = false;
		event.getInput().shiftKeyDown = false;
	}

	@SubscribeEvent
	public static void onScroll(InputEvent.MouseScrollingEvent event) {
		if (Minecraft.getInstance().screen == null && blocks(ShockRules.LOOK)) event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
		if (!blocks(ShockRules.USE)) return;
		event.setSwingHand(false);
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.START) return;
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) holdTier = 0;
		if (holdTier > 0) {
			// raw keys: Shocked may stop the crouch itself, but a press still breaks the hold, in the air too (R94)
			boolean jump = minecraft.options.keyJump.isDown(), crouch = minecraft.options.keyShift.isDown();
			if (jump && !jumpWasDown || crouch && !crouchWasDown) {
				if (ShockRules.jumpBreaksHold(holdTier)) WireHold.sendFree();
			}
			jumpWasDown = jump;
			crouchWasDown = crouch;
		}
		int level = minecraft.player == null ? 0 : Shocked.level(minecraft.player);
		if (level >= ShockRules.USE && lastLevel < ShockRules.USE) closeContainerScreen();
		lastLevel = level;
		lastZoom = zoom;
		zoom = Mth.lerp(0.4F, zoom, target(level));
		if (level > 0 && blocks(ShockRules.LOOK)) {
			for (KeyMapping key : minecraft.options.keyHotbarSlots) drain(key);
			drain(minecraft.options.keySwapOffhand);
			if (blocks(ShockRules.USE)) drain(minecraft.options.keyDrop);
		}
	}

	/** Key presses waiting for this tick's key handling. */
	private static void drain(KeyMapping key) {
		while (key.consumeClick()) ;
	}

	private static float target(int level) {
		List<? extends Double> steps = CommonClientConfig.SHOCKED.zoom.get();
		return level == 0 || steps.isEmpty() ? 1 : steps.get(Math.min(level, steps.size()) - 1).floatValue();
	}

	@SubscribeEvent
	public static void onFov(ViewportEvent.ComputeFov event) {
		float now = Mth.lerp((float) event.getPartialTick(), lastZoom, zoom);
		if (now < 0.999F && event.usedConfiguredFov()) event.setFOV(event.getFOV() * now);
	}
}
