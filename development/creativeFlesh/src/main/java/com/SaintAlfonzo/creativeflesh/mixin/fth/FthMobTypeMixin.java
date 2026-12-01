// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import com.SaintAlfonzo.creativeflesh.mob.FleshMobs;
import net.mcreator.fleshthathates.entity.BigSCP6106Entity;
import net.mcreator.fleshthathates.entity.InfectedPillagerEntity;
import net.mcreator.fleshthathates.entity.SCP61010Entity;
import net.mcreator.fleshthathates.entity.SCP61011Entity;
import net.mcreator.fleshthathates.entity.SCP6101Entity;
import net.mcreator.fleshthathates.entity.SCP6102Entity;
import net.mcreator.fleshthathates.entity.SCP6103Entity;
import net.mcreator.fleshthathates.entity.SCP6105Entity;
import net.mcreator.fleshthathates.entity.SCP6107Entity;
import net.mcreator.fleshthathates.entity.SCP6108Entity;
import net.mcreator.fleshthathates.entity.SCP6109Entity;
import net.mcreator.fleshthathates.entity.SmallSCP6106Entity;
import net.minecraft.world.entity.MobType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every kept Flesh That Hates mob is of the flesh mob type (plan_flesh_that_hates.md 3.2): upstream returns
 * {@code MobType.UNDEFINED} from each class's own {@code getMobType} ({@code m_6336_}).
 */
@Mixin(value = {InfectedPillagerEntity.class, SCP6101Entity.class, SCP6102Entity.class, SCP6103Entity.class,
		SCP6105Entity.class, SmallSCP6106Entity.class, BigSCP6106Entity.class, SCP6107Entity.class, SCP6108Entity.class,
		SCP6109Entity.class, SCP61010Entity.class, SCP61011Entity.class}, remap = false)
public abstract class FthMobTypeMixin {

	@Inject(method = "m_6336_", at = @At("HEAD"), cancellable = true, require = 1)
	private void creativeflesh$fleshType(CallbackInfoReturnable<MobType> cir) {
		cir.setReturnValue(FleshMobs.FLESH);
	}
}
