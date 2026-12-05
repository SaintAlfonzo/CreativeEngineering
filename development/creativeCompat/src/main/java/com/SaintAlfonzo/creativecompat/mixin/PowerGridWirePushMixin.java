// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Map;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.effect.Shocked;
import com.google.common.collect.Multimap;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import org.patryk3211.powergrid.electricity.wire.EntityWireInteraction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Create: Power Grid's live wires push like Immersive Engineering's ({@link IeWirePushMixin}). The wire is the one the
 * entity touches; inside a slanted wire's box there is no "away", and the push is only back along the approach.
 * {@code hurt} is {@code m_6469_}.
 */
@Mixin(value = EntityWireInteraction.class, remap = false)
public abstract class PowerGridWirePushMixin {

	@Shadow
	@Final
	private static Multimap<Entity, LivingEntity> TOUCHING;

	@Redirect(method = "postTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private static boolean creativecompat$wirePush(LivingEntity entity, DamageSource source, float amount) {
		if (!entity.hurt(source, amount)) return false;
		for (Map.Entry<Entity, LivingEntity> touching : TOUCHING.entries()) {
			if (touching.getValue() != entity) continue;
			AABB box = touching.getKey().getBoundingBox();
			Shocked.push(entity, Mth.clamp(entity.getX(), box.minX, box.maxX), Mth.clamp(entity.getZ(), box.minZ, box.maxZ),
					CommonConfig.SHOCKED.wirePush.get());
			break;
		}
		return true;
	}
}
