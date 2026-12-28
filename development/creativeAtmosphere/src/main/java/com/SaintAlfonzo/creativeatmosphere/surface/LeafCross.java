// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Leaves around a player inside a leaf pile (row mob-and-block-tweaks #8), client: each leaf pile cell the local
 * player's box reaches into is filled with two pairs of leaning, crossing planes, laid out as a fire's middle flames,
 * in the pile's own leaf sprite and tint. Piles nobody on this client stands in are drawn as before. The planes are as
 * tall as the pile. Switch: {@code [surface.passthrough.layers] leafCross}, read every frame.
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LeafCross {

	/** How far a plane leans over a full block of height (tan 22.5 degrees, the fire model's angle). */
	static final float LEAN = 0.41421357F;
	/** A plane's offset from the block's center line at half height (the fire model's 0.8 px). */
	static final float OFFSET = 0.05F;
	/** A box touching a cell's edge is not in it. */
	private static final double EDGE = 1.0E-3;

	private LeafCross() {}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) return;
		try {
			render(event);
		} catch (Throwable t) {
			HookFaults.once("LeafCross", t);
		}
	}

	private static void render(RenderLevelStageEvent event) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		if (player == null || level == null || player.isSpectator()) return;
		if (!AtmosphereConfig.SPEC.isLoaded() || !AtmosphereConfig.SURFACE.passthrough.leafCross.get()) return;
		AABB box = player.getBoundingBox().deflate(EDGE);
		int x1 = Mth.floor(box.maxX), y1 = Mth.floor(box.maxY), z1 = Mth.floor(box.maxZ);
		MultiBufferSource.BufferSource buffers = null;
		RenderType type = null;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = Mth.floor(box.minY); y <= y1; y++) {
			for (int z = Mth.floor(box.minZ); z <= z1; z++) {
				for (int x = Mth.floor(box.minX); x <= x1; x++) {
					BlockState state = level.getBlockState(pos.set(x, y, z));
					if (state.isAir() || !PassThrough.openLayers(state)) continue;
					VoxelShape shape = state.getShape(level, pos);
					if (shape.isEmpty()) continue;
					float height = (float) Math.min(1.0, shape.max(Direction.Axis.Y));
					if (box.minY >= y + height) continue; // standing on top
					BakedQuad leaf = leafQuad(mc, state);
					if (leaf == null) continue;
					if (buffers == null) {
						buffers = mc.renderBuffers().bufferSource();
						type = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
					}
					int tint = leaf.isTinted() ? mc.getBlockColors().getColor(state, level, pos, leaf.getTintIndex()) : -1;
					Vec3 cam = event.getCamera().getPosition();
					PoseStack pose = event.getPoseStack();
					pose.pushPose();
					pose.translate(x - cam.x, y - cam.y, z - cam.z);
					cross(pose.last(), buffers.getBuffer(type), leaf.getSprite(), height, tint,
							LevelRenderer.getLightColor(level, state, pos));
					pose.popPose();
				}
			}
		}
		if (buffers != null) buffers.endBatch(type);
	}

	/** The pile's top face (its sprite is the one the pile is drawn with, {@link LeafPileModels}), else any face. */
	@Nullable
	private static BakedQuad leafQuad(Minecraft mc, BlockState state) {
		BakedModel model = mc.getBlockRenderer().getBlockModel(state);
		RandomSource rand = RandomSource.create(42L);
		BakedQuad any = null;
		for (Direction side : new Direction[]{Direction.UP, null, Direction.NORTH}) {
			for (BakedQuad q : model.getQuads(state, side, rand, ModelData.EMPTY, null)) {
				if (q.getDirection() == Direction.UP) return q;
				if (any == null) any = q;
			}
		}
		return any;
	}

	private static void cross(PoseStack.Pose pose, VertexConsumer out, TextureAtlasSprite sprite, float height, int tint,
							  int light) {
		int r = tint >> 16 & 0xFF, g = tint >> 8 & 0xFF, b = tint & 0xFF;
		float u0 = sprite.getU0(), u1 = sprite.getU1();
		float top = sprite.getV(16.0 - 16.0 * height), bottom = sprite.getV1();
		for (int i = 0; i < 4; i++) {
			boolean alongX = i < 2;
			float low = plane(i % 2 == 0, 0.0F, height), high = plane(i % 2 == 0, height, height);
			vertex(pose, out, alongX, 0.0F, 0.0F, low, r, g, b, u0, bottom, light);
			vertex(pose, out, alongX, 1.0F, 0.0F, low, r, g, b, u1, bottom, light);
			vertex(pose, out, alongX, 1.0F, height, high, r, g, b, u1, top, light);
			vertex(pose, out, alongX, 0.0F, height, high, r, g, b, u0, top, light);
		}
	}

	/** Where a plane leaning one way or the other cuts height {@code y} of a pile {@code height} tall, 0 to 1. */
	static float plane(boolean forward, float y, float height) {
		float d = OFFSET + LEAN * (y - height / 2.0F);
		return 0.5F + (forward ? d : -d);
	}

	/** Lit from above on both sides, as vanilla's crossed plants. */
	private static void vertex(PoseStack.Pose pose, VertexConsumer out, boolean alongX, float along, float y, float across,
							   int r, int g, int b, float u, float v, int light) {
		out.vertex(pose.pose(), alongX ? along : across, y, alongX ? across : along)
				.color(r, g, b, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
				.normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
	}
}
