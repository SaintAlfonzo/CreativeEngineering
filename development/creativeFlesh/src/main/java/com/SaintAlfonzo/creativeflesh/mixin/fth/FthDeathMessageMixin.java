// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import com.SaintAlfonzo.creativeflesh.fth.FthAllowlist;
import com.SaintAlfonzo.creativeflesh.mob.FleshSlash;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Flesh mob melee deaths read "Steve was torn apart by a Herpad" (FTH plan 3.4, report B6) instead of vanilla's
 * "was slain by". A named mob drops the article. Keys in Creative Flesh's lang. The Flesh Pillager's cutting hits ({@link FleshSlash}, R30) read the same.
 */
@Mixin(value = EntityDamageSource.class, remap = false)
public abstract class FthDeathMessageMixin {

	@Inject(method = "m_6157_", at = @At("HEAD"), cancellable = true, require = 1)
	private void creativeflesh$tornApart(LivingEntity victim, CallbackInfoReturnable<Component> cir) {
		DamageSource source = (DamageSource) (Object) this;
		Entity attacker = source.getEntity();
		if (attacker == null) return;
		String msgId = source.getMsgId();
		if (!"mob".equals(msgId) && !FleshSlash.MSG_ID.equals(msgId)) return;
		if (!FthAllowlist.MOD_ID.equals(EntityType.getKey(attacker.getType()).getNamespace())) return;
		String key = attacker.hasCustomName() ? "death.attack.creativeflesh.flesh_mob.named" : "death.attack.creativeflesh.flesh_mob";
		cir.setReturnValue(Component.translatable(key, victim.getDisplayName(), attacker.getDisplayName()));
	}
}
