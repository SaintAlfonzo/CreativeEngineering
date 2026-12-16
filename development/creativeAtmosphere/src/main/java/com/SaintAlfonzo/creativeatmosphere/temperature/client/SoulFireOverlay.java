// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.client.event.TextureStitchEvent;

/**
 * Soul fire overlay (CS-70, row temperature #73): soul fire never keeps a player burning, so vanilla's fire overlay never
 * shows in it; while the player stands in soul fire (and is not burning) this draws vanilla's fire overlay with the
 * pack's lowered soul fire sprite instead (CS-140, CS-183: {@code creativeatmosphere:block/soul_fire_overlay}, the
 * LowOnFire resource pack's lowered fire_1 palette-swapped to vanilla's soul_fire_1 colors; its animation runs
 * backwards, as soul fire burns backwards). The art is already lowered, so it draws at vanilla's position. Called from
 * SoulFireOverlayMixin at the end of ScreenEffectRenderer#renderScreenEffect (first person only, as vanilla's overlays).
 */
public final class SoulFireOverlay {

	private SoulFireOverlay() {}

	/** How far below vanilla's fire overlay position the soul overlay sits (screen units); 0: the sprite is lowered. */
	static final float DROP = 0.0F;

	private static final ResourceLocation SPRITE = new ResourceLocation("creativeatmosphere", "block/soul_fire_overlay");
	private static final Material SOUL_FIRE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, SPRITE);

	/** Mod bus: no model uses the overlay sprite, so it is added to the block atlas here. */
	public static void onStitch(TextureStitchEvent.Pre event) {
		if (TextureAtlas.LOCATION_BLOCKS.equals(event.getAtlas().location())) event.addSprite(SPRITE);
	}

	public static void render(Minecraft mc, PoseStack pose) {
		Player player = mc.player;
		if (player == null || player.isSpectator() || player.isOnFire() || mc.level == null) return;
		try {
			if (!AtmosphereConfig.TEMPERATURE.heat.soulFire.get()) return;
		} catch (IllegalStateException notLoaded) {
			return;
		}
		boolean in = mc.level.getBlockStatesIfLoaded(player.getBoundingBox().deflate(1.0E-6)).anyMatch(s -> s.is(Blocks.SOUL_FIRE));
		if (!in) return;
		draw(pose, SOUL_FIRE_1.sprite());
	}

	/** Vanilla's ScreenEffectRenderer#renderFire with another sprite and the drop. */
	private static void draw(PoseStack pose, TextureAtlasSprite sprite) {
		BufferBuilder bb = Tesselator.getInstance().getBuilder();
		RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
		RenderSystem.depthFunc(519);
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderTexture(0, sprite.atlas().location());
		float u0 = sprite.getU0(), u1 = sprite.getU1(), uMid = (u0 + u1) / 2.0F;
		float v0 = sprite.getV0(), v1 = sprite.getV1(), vMid = (v0 + v1) / 2.0F;
		float shrink = sprite.uvShrinkRatio();
		float a0 = Mth.lerp(shrink, u0, uMid), a1 = Mth.lerp(shrink, u1, uMid);
		float b0 = Mth.lerp(shrink, v0, vMid), b1 = Mth.lerp(shrink, v1, vMid);
		for (int i = 0; i < 2; ++i) {
			pose.pushPose();
			pose.translate(-(i * 2 - 1) * 0.24F, -0.3F - DROP, 0.0D);
			pose.mulPose(Vector3f.YP.rotationDegrees((i * 2 - 1) * 10.0F));
			Matrix4f m = pose.last().pose();
			bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
			bb.vertex(m, -0.5F, -0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(a1, b1).endVertex();
			bb.vertex(m, 0.5F, -0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(a0, b1).endVertex();
			bb.vertex(m, 0.5F, 0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(a0, b0).endVertex();
			bb.vertex(m, -0.5F, 0.5F, -0.5F).color(1.0F, 1.0F, 1.0F, 0.9F).uv(a1, b0).endVertex();
			BufferUploader.drawWithShader(bb.end());
			pose.popPose();
		}
		RenderSystem.disableBlend();
		RenderSystem.depthMask(true);
		RenderSystem.depthFunc(515);
	}
}
