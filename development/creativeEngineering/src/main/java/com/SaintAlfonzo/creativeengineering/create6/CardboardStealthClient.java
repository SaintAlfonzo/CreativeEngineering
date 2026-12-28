// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A player hidden in cardboard (#224) looks like Dustrial Decor's cardboard box (D31) and sees dark edges. From Create
 * 6's CardboardArmorHandlerClient and CardboardArmorStealthOverlay (MIT, NOTICE-thirdparty-create6.txt), without its art.
 */
public final class CardboardStealthClient {
	private static final float BOX = 0.8F;
	private static float shade;
	private static float lastShade;

	private CardboardStealthClient() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
		if (!(event.getEntity() instanceof AbstractClientPlayer player) || !CardboardStealth.hides(player)) return;
		event.setCanceled(true);
		Minecraft mc = Minecraft.getInstance();
		if (player == mc.player && mc.options.getCameraType().isFirstPerson()) return;

		float partialTick = event.getPartialTick();
		PoseStack ms = event.getPoseStack();
		ms.pushPose();
		Vec3 offset = event.getRenderer().getRenderOffset(player, partialTick);
		ms.translate(-offset.x, -offset.y, -offset.z);
		if (player.isOnGround()) {
			// hops while it walks
			double moved = player.position().subtract(player.xo, player.yo, player.zo).length();
			ms.translate(0, Math.min(Math.abs(Mth.cos((player.tickCount + partialTick) / 2)) * 0.125, moved * 5), 0);
		}
		ms.mulPose(Vector3f.YP.rotationDegrees(-Mth.rotLerp(partialTick, player.yRotO, player.getYRot())));
		ms.scale(BOX, BOX, BOX);
		ms.translate(-0.5, 0, -0.5);
		Block box = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("dustrial_decor", "cardboard_box"));
		mc.getBlockRenderer().renderSingleBlock(box.defaultBlockState(), ms, event.getMultiBufferSource(), event.getPackedLight(),
				OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
		ms.popPose();
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		lastShade = shade;
		shade += ((CardboardStealth.hides(Minecraft.getInstance().player) ? 1 : 0) - shade) * 0.25F;
		if (shade < 0.01F) shade = 0;
	}

	static void registerOverlay(RegisterGuiOverlaysEvent event) {
		event.registerAbove(VanillaGuiOverlay.HELMET.id(), "cardboard_stealth", CardboardStealthClient::edges);
	}

	/** Dark edges in first person, as from inside a box. */
	private static void edges(ForgeGui gui, PoseStack ms, float partialTick, int width, int height) {
		float value = Mth.lerp(partialTick, lastShade, shade);
		if (value <= 0 || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
		int dark = (int) (value * 0xD0) << 24;
		int band = height / 4;
		ms.pushPose();
		Edges.INSTANCE.gradient(ms, width, band, dark, 0);
		ms.translate(0, height - band, 0);
		Edges.INSTANCE.gradient(ms, width, band, 0, dark);
		ms.popPose();
		// the sides: the same band, turned
		ms.pushPose();
		ms.translate(0, height, 0);
		ms.mulPose(Vector3f.ZP.rotationDegrees(-90));
		Edges.INSTANCE.gradient(ms, height, band, dark, 0);
		ms.translate(0, width - band, 0);
		Edges.INSTANCE.gradient(ms, height, band, 0, dark);
		ms.popPose();
	}

	/** Opens the vanilla gradient, which is protected. */
	private static final class Edges extends GuiComponent {
		static final Edges INSTANCE = new Edges();

		void gradient(PoseStack ms, int width, int height, int top, int bottom) {
			fillGradient(ms, 0, 0, width, height, top, bottom);
		}
	}
}
