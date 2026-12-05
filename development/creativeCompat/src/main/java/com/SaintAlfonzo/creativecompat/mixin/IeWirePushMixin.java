// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.effect.Shocked;

import blusunrize.immersiveengineering.api.wires.WireCollisionData;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Live wires push away from the wire and back along the path of approach, always with the same strength (TODO effects
 * #30, plan_shocked_electrified.md R37, R54). Immersive Engineering's own push is a tenth of the damage, up to 12.
 */
@Mixin(value = WireDamageHandler.class, remap = false)
public abstract class IeWirePushMixin {

	@Redirect(method = "onCollided", at = @At(value = "INVOKE",
			target = "Lblusunrize/immersiveengineering/api/ApiUtils;knockbackNoSource(Lnet/minecraft/world/entity/LivingEntity;DDD)V"))
	private void creativecompat$wirePush(LivingEntity entity, double strength, double x, double z,
			LivingEntity collided, BlockPos pos, WireCollisionData.CollisionInfo info) {
		Vec3 a = info.intersectA(), b = info.intersectB();
		Shocked.push(entity, pos.getX() + (a.x + b.x) / 2, pos.getZ() + (a.z + b.z) / 2, CommonConfig.SHOCKED.wirePush.get());
	}
}
