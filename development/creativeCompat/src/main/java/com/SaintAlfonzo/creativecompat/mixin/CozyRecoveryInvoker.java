// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.cozy.cozysimprovedcats.entity.behavior.CatAttackRecovery;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Whether the cat holds a hit by this player against them ({@code cats.CatCare}). */
@Mixin(value = CatAttackRecovery.class, remap = false)
public interface CozyRecoveryInvoker {

	@Invoker(value = "matches", remap = false)
	boolean creativecompat$matches(LivingEntity target);
}
