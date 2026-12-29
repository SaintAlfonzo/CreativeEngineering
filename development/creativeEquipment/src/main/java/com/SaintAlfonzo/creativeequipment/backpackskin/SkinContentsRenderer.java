// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.backpackskin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Draws {@link SkinContents} in a placed storage pot backpack: the numbers and the math of Vinery's StoragePotRenderer. */
public final class SkinContentsRenderer {

	private static final float FLOOR = 1.5F / 16.0F;
	private static final float LAYER_HEIGHT = 0.008F;
	private static final float SPREAD = 0.3F;
	private static final float SCALE = 0.36F;
	private static final float MAX_TILT = 30.0F;

	private SkinContentsRenderer() {}

	public static void draw(SkinContents contents, BlockPos pos, PoseStack ps, MultiBufferSource buffer, int light, int overlay) {
		RandomSource random = RandomSource.create();
		for (int i = 0; i < contents.layers().size(); i++) {
			SkinContents.Layer layer = contents.layers().get(i);
			if (layer.stack().isEmpty()) continue;
			random.setSeed(Mth.getSeed(pos) * 31L + Mth.murmurHash3Mixer(layer.seed() * 0x9E3779B9));
			float x = (random.nextFloat() * 2.0F - 1.0F) * SPREAD;
			float z = (random.nextFloat() * 2.0F - 1.0F) * SPREAD;
			ps.pushPose();
			ps.translate(0.5F + x, FLOOR + i * LAYER_HEIGHT, 0.5F + z);
			ps.mulPose(Vector3f.YP.rotationDegrees(random.nextFloat() * 360.0F));
			ps.mulPose(Vector3f.XP.rotationDegrees(90.0F + (random.nextFloat() * 2.0F - 1.0F) * MAX_TILT));
			ps.mulPose(Vector3f.YP.rotationDegrees((random.nextFloat() * 2.0F - 1.0F) * MAX_TILT));
			ps.scale(SCALE, SCALE, SCALE);
			Minecraft.getInstance().getItemRenderer().renderStatic(layer.stack(), ItemTransforms.TransformType.FIXED, light, overlay,
					ps, buffer, (int) pos.asLong() + layer.seed());
			ps.popPose();
		}
	}
}
