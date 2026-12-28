// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.SaintAlfonzo.creativecommon.effect.Shocked;
import com.SaintAlfonzo.creativecommon.effect.WireHold;
import com.SaintAlfonzo.creativecompat.mobs.CrowShocks;

import blusunrize.immersiveengineering.api.wires.WireCollisionData;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler;
import blusunrize.immersiveengineering.api.wires.utils.IElectricDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Live wires push away from the wire and back along the path of approach (TODO effects #30, plan_shocked_electrified.md
 * R37, R54, R75) with Immersive Engineering's own strength, a tenth of the damage, up to 12 (R95).
 * A live touch may start the live wire hold of a mob or player (TODO electrified-blocks #8, R70, R83, R90, R92), which
 * stops the push; the immunity after a full hold (R85) stops the damage and push.
 */
@Mixin(value = WireDamageHandler.class, remap = false)
public abstract class IeWirePushMixin {

	@Redirect(method = "onCollided", at = @At(value = "INVOKE",
			target = "Lblusunrize/immersiveengineering/api/wires/utils/IElectricDamageSource;apply(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean creativecompat$wireTouch(IElectricDamageSource damage, Entity target,
			LivingEntity collided, BlockPos pos, WireCollisionData.CollisionInfo info) {
		if (Shocked.immune(collided) || CrowShocks.spared(collided)) return false;
		if (info.connection().type instanceof WireDamageHandler.IShockingWire wire) {
			Vec3 a = info.intersectA(), b = info.intersectB();
			WireHold.contact(collided, ShockRules.wireLevel(wire.getElectricSource().level),
					pos.getX() + (a.x + b.x) / 2, pos.getZ() + (a.z + b.z) / 2);
		}
		return damage.apply(target);
	}

	@Redirect(method = "onCollided", at = @At(value = "INVOKE",
			target = "Lblusunrize/immersiveengineering/api/ApiUtils;knockbackNoSource(Lnet/minecraft/world/entity/LivingEntity;DDD)V"))
	private void creativecompat$wirePush(LivingEntity entity, double strength, double x, double z,
			LivingEntity collided, BlockPos pos, WireCollisionData.CollisionInfo info) {
		if (WireHold.held(entity)) return;
		Vec3 a = info.intersectA(), b = info.intersectB();
		// Immersive Engineering passes a tenth of the damage; capped at 12 as rows and pylons (R95)
		Shocked.push(entity, pos.getX() + (a.x + b.x) / 2, pos.getZ() + (a.z + b.z) / 2, Math.min(12, strength));
	}
}
