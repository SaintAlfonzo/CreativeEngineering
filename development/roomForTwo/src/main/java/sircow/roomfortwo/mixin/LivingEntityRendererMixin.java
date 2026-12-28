// SPDX-License-Identifier: GPL-3.0-only
// Derived from Room For Two 0.2.0 LivingEntityRendererMixin.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered
// from the release jar. Fork change (room-for-two-fork #3): a face-up sleeper (BedSlots.MIDDLE) keeps vanilla's pose.
package sircow.roomfortwo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sircow.roomfortwo.util.BedOccupancyTracker;
import sircow.roomfortwo.util.BedSlots;

@Mixin({LivingEntityRenderer.class})
public class LivingEntityRendererMixin {
	@Unique
	private static final Vector3f Y_AXIS = new Vector3f(0.0F, 1.0F, 0.0F);

	@Inject(
		method = {"setupRotations"},
		at = {@At("TAIL")}
	)
	private void roomfortwo$rotateSleepingEntities(
		LivingEntity livingEntity, PoseStack poseStack, float animationProgress, float bodyYaw, float tickDelta, CallbackInfo ci
	) {
		if (livingEntity.hasPose(Pose.SLEEPING)) {
			if (livingEntity.isSleeping()) {
				int slot = BedOccupancyTracker.getSlot(livingEntity.getId());
				if (slot == BedSlots.MIDDLE) {
					return;
				}
				float baseZ = -0.15F;
				float zOffset = -((float)(slot / 2)) * 0.4F;
				float finalZ = baseZ + zOffset;
				if (slot % 2 == 0) {
					poseStack.translate(-0.25, 0.0, (double)finalZ);
				} else {
					poseStack.translate(0.25, 0.0, (double)finalZ);
				}

				Minecraft minecraft = Minecraft.getInstance();
				boolean firstPerson = minecraft.options.getCameraType() == CameraType.FIRST_PERSON;
				boolean localPlayer = livingEntity == minecraft.player;
				if (firstPerson && localPlayer) {
					if (slot % 2 == 0) {
						poseStack.mulPose(Y_AXIS.rotationDegrees(90.0F));
					} else {
						poseStack.mulPose(Y_AXIS.rotationDegrees(-90.0F));
					}
				} else if (slot % 2 == 0) {
					poseStack.mulPose(Y_AXIS.rotationDegrees(-90.0F));
				} else {
					poseStack.mulPose(Y_AXIS.rotationDegrees(90.0F));
				}
			}
		}
	}
}
