// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair.client;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.voidair.VoidAir;
import com.SaintAlfonzo.creativeatmosphere.voidair.VoidAirGear;
import com.SaintAlfonzo.creativeatmosphere.voidair.VoidRules;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * The air bar in the void (feature_writeup/void_air.md): the bubbles of {@code textures/gui/void_bubble*.png} in the place
 * of Forge's own air bar, which is canceled for that frame, so there is never a second bar. With the eyes in water the
 * vanilla bar (or Upgrade Aquatic's turtle one) draws as always. While a tank supplies the air, Create's own backtank timer
 * shows as under water ({@code CreateAirDisplayMixin}).
 */
public final class VoidAirHud {

	private static final ResourceLocation FULL = new ResourceLocation(CreativeAtmosphere.MOD_ID, "textures/gui/void_bubble.png");
	private static final ResourceLocation POPPING = new ResourceLocation(CreativeAtmosphere.MOD_ID, "textures/gui/void_bubble_popping.png");
	/** The key Create's backtank timer reads; Create clears it each client tick. */
	private static final String CREATE_AIR = "VisualBacktankAir";

	private VoidAirHud() {}

	public static void register(boolean create) {
		MinecraftForge.EVENT_BUS.addListener(VoidAirHud::onAirBar);
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> VoidAir.setClientState(VoidAir.State.NONE));
		if (create) MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, VoidAirHud::onLivingTick);
	}

	private static void onAirBar(RenderGuiOverlayEvent.Pre event) {
		if (event.getOverlay() != VanillaGuiOverlay.AIR_LEVEL.type() || VoidAir.clientState() == VoidAir.State.NONE) return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.getCameraEntity() != player || player.isEyeInFluidType(ForgeMod.WATER_TYPE.get())) return;
		if (!(mc.gui instanceof ForgeGui gui) || mc.options.hideGui || !gui.shouldDrawSurvivalElements()) return;
		int air = player.getAirSupply();
		int max = player.getMaxAirSupply();
		if (VoidAir.clientState() == VoidAir.State.TANK && air >= max) return;
		event.setCanceled(true);
		gui.setupOverlayRenderState(true, false);
		int left = event.getWindow().getGuiScaledWidth() / 2 + 91;
		int top = event.getWindow().getGuiScaledHeight() - gui.rightHeight;
		int full = VoidRules.fullBubbles(air, max);
		int all = VoidRules.bubbles(air, max);
		RenderSystem.setShaderTexture(0, FULL);
		for (int i = 0; i < all; i++) {
			if (i == full) RenderSystem.setShaderTexture(0, POPPING);
			GuiComponent.blit(event.getPoseStack(), left - i * 8 - 9, top, 0.0F, 0.0F, 9, 9, 9, 9);
		}
		RenderSystem.disableBlend();
		gui.rightHeight += 10;
	}

	private static void onLivingTick(LivingEvent.LivingTickEvent event) {
		if (VoidAir.clientState() != VoidAir.State.TANK || !event.getEntity().level.isClientSide
				|| !(event.getEntity() instanceof LocalPlayer player)) return;
		player.getPersistentData().putInt(CREATE_AIR, VoidAirGear.airLeft(player));
	}
}
