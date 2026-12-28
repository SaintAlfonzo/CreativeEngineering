// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlock;
import com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.data.ModelData;

/**
 * The wall Thermometer's needle (row temperature #168, CA-38, CA-42), drawn the way Create draws its gauge dials: a
 * separate model part ({@code creativeatmosphere:block/thermometer_needle}, Create's needle pixels from its gauge.png)
 * turned about the dial's hub. The model faces north (the wall to the south); the hub sits at x 5.75, y 8. Horizontal
 * at comfortable, up when hot, down when cold ({@link ThermometerBlockEntity#needleAngle}).
 */
public class ThermometerRenderer implements BlockEntityRenderer<ThermometerBlockEntity> {

	public static final ResourceLocation NEEDLE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "block/thermometer_needle");
	private static final float HUB_X = 5.75F / 16, HUB_Y = 8F / 16;

	public ThermometerRenderer(BlockEntityRendererProvider.Context context) {}

	/** MOD bus: the needle is baked though no block state names it. */
	public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
		event.register(NEEDLE);
	}

	@Override
	public void render(ThermometerBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		BlockState state = be.getBlockState();
		if (!state.hasProperty(ThermometerBlock.FACING)) return;
		Minecraft mc = Minecraft.getInstance();
		BakedModel model = mc.getModelManager().getModel(NEEDLE);
		Direction facing = state.getValue(ThermometerBlock.FACING);
		pose.pushPose();
		// the block state's turn (north 0, east y 90, south 180, west 270), as a model rotation does it
		pose.translate(0.5, 0, 0.5);
		pose.mulPose(Vector3f.YP.rotationDegrees(-turn(facing)));
		pose.translate(-0.5, 0, -0.5);
		pose.translate(HUB_X, HUB_Y, 0);
		pose.mulPose(Vector3f.ZP.rotationDegrees(Mth.lerp(partialTicks, be.prevAngle, be.angle)));
		pose.translate(-HUB_X, -HUB_Y, 0);
		mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.cutout()), state, model,
				1, 1, 1, light, overlay, ModelData.EMPTY, RenderType.cutout());
		pose.popPose();
	}

	private static float turn(Direction facing) {
		return switch (facing) {
			case EAST -> 90;
			case SOUTH -> 180;
			case WEST -> 270;
			default -> 0;
		};
	}
}
