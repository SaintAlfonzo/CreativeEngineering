// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Map;

import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.SaintAlfonzo.creativecommon.effect.Shocked;
import com.SaintAlfonzo.creativecommon.effect.WireHold;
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
 * Create: Power Grid's live wires push like Immersive Engineering's ({@link IeWirePushMixin}) and may start the
 * live wire hold, with a tenth of the damage, up to 12 (R95). The wire is the one the entity touches; inside a slanted wire's box there is
 * no "away", and the push is only back along the approach. {@code hurt} is {@code m_6469_}.
 */
@Mixin(value = EntityWireInteraction.class, remap = false)
public abstract class PowerGridWirePushMixin {

	@Shadow
	@Final
	private static Multimap<Entity, LivingEntity> TOUCHING;

	@Redirect(method = "postTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private static boolean creativecompat$wirePush(LivingEntity entity, DamageSource source, float amount) {
		if (Shocked.immune(entity)) return false;
		double x = entity.getX(), z = entity.getZ();
		boolean found = false;
		for (Map.Entry<Entity, LivingEntity> touching : TOUCHING.entries()) {
			if (touching.getValue() != entity) continue;
			AABB box = touching.getKey().getBoundingBox();
			x = Mth.clamp(entity.getX(), box.minX, box.maxX);
			z = Mth.clamp(entity.getZ(), box.minZ, box.maxZ);
			found = true;
			break;
		}
		if (found) WireHold.contact(entity, ShockRules.powerGridLevel(amount), x, z);
		if (!entity.hurt(source, amount)) return false;
		if (found && !WireHold.held(entity)) Shocked.push(entity, x, z, ShockRules.wirePush(amount));
		return true;
	}
}
