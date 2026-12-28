// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import forge.net.mca.client.model.VillagerEntityBaseModelMCA;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sleeping Minecraft Comes Alive villagers lie still (mobs/tweaks #2). The model never checks for sleep: the arms keep
 * their idle sway, leftover walking bends arms and legs, and a baby's whole wobble goes on in bed. Asleep, arms and legs
 * are straight; a child's head too, since the wobble turns it. Runs before the subclass copies the limbs to the clothing
 * layers, so those follow.
 */
@Mixin(value = VillagerEntityBaseModelMCA.class, remap = false)
public abstract class McaVillagerSleepPoseMixin extends HumanoidModel<LivingEntity> {

	private McaVillagerSleepPoseMixin(ModelPart root) {
		super(root);
	}

	@Inject(method = "m_6973_(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), remap = false)
	private void creativecompat$lieStill(LivingEntity entity, float limbAngle, float limbDistance, float age, float headYaw,
			float headPitch, CallbackInfo ci) {
		if (!entity.isSleeping()) return;
		creativecompat$straight(rightArm);
		creativecompat$straight(leftArm);
		creativecompat$straight(rightLeg);
		creativecompat$straight(leftLeg);
		if (entity.isBaby()) {
			creativecompat$straight(head);
			hat.copyFrom(head);
		}
	}

	@Unique
	private static void creativecompat$straight(ModelPart part) {
		part.setRotation(0, 0, 0);
	}
}
