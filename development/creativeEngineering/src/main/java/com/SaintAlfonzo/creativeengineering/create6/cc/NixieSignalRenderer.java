// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.cc;

import com.jozufozu.flywheel.core.PartialModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.redstone.nixieTube.DoubleFaceAttachedBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.foundation.render.CachedBufferer;
import com.simibubi.create.foundation.render.RenderTypes;
import com.simibubi.create.foundation.render.SuperByteBuffer;
import com.simibubi.create.foundation.utility.AnimationTickHolder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Draws {@link NixieSignal}'s lamps with Create 0.5.1's white signal lamp. From Create 6's NixieTubeRenderer (MIT). */
public final class NixieSignalRenderer {
	private static final double GLOW_DISTANCE_SQR = 96 * 96;

	private NixieSignalRenderer() {
	}

	/** False without lamps: Create draws its train signal. */
	public static boolean render(NixieTubeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light) {
		NixieSignal signal = be.getBehaviour(NixieSignal.TYPE);
		if (signal == null || signal.lamp(0) == null || !ComputerParts.attached(be)) return false;
		BlockState state = be.getBlockState();
		Direction facing = NixieTubeBlock.getFacing(state);
		if (facing == Direction.DOWN) {
			ms.translate(0.5, 0.5, 0.5);
			ms.mulPose(Vector3f.ZP.rotationDegrees(180));
			ms.translate(-0.5, -0.5, -0.5);
		}
		boolean inverted = facing == Direction.DOWN || state.getValue(NixieTubeBlock.FACE) == DoubleFaceAttachedBlock.DoubleAttachFace.WALL_REVERSED;
		CachedBufferer.partial(AllPartialModels.SIGNAL_PANEL, state).light(light).renderInto(ms, buffer.getBuffer(RenderType.solid()));

		Vec3 eyes = Minecraft.getInstance().cameraEntity.getEyePosition(partialTicks);
		boolean near = Vec3.atCenterOf(be.getBlockPos()).distanceToSqr(eyes) < GLOW_DISTANCE_SQR;
		boolean level = facing.getAxis().isHorizontal();
		float time = AnimationTickHolder.getRenderTime(be.getLevel());
		ms.pushPose();
		ms.translate(0.5, 0.46875, 0.5);
		for (int tube = 0; tube < 2; tube++) {
			NixieSignal.Lamp lamp = signal.lamp(tube);
			if (!lamp.lit(time)) continue;
			ms.pushPose();
			ms.translate((tube == 0) == inverted ? 0.25 : -0.25, 0, 0);
			if (near) {
				float width = level ? lamp.glowWidth() : lamp.glowHeight();
				float height = level ? lamp.glowHeight() : lamp.glowWidth();
				part(AllPartialModels.SIGNAL_WHITE_CUBE, state).scale(width, height, 1).renderInto(ms, buffer.getBuffer(RenderType.translucent()));
				part(AllPartialModels.SIGNAL_WHITE_GLOW, state).color(glow(lamp.r()), glow(lamp.g()), glow(lamp.b()), 255)
						.scale(width + 1.125F, height + 1.125F, 2).renderInto(ms, buffer.getBuffer(RenderTypes.getAdditive()));
			}
			part(AllPartialModels.SIGNAL_WHITE, state).color(lamp.r(), lamp.g(), lamp.b(), 255)
					.scale(1.0625F, 1.0625F, 1.0625F).renderInto(ms, buffer.getBuffer(RenderTypes.getAdditive()));
			ms.popPose();
		}
		ms.popPose();
		return true;
	}

	private static SuperByteBuffer part(PartialModel model, BlockState state) {
		return CachedBufferer.partial(model, state).light(LightTexture.FULL_BRIGHT).disableDiffuse();
	}

	private static int glow(int channel) {
		return Math.min(channel * 6 + 256 >> 3, 255);
	}
}
