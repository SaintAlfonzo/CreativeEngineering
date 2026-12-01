// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.procedures.InfectedPillagerOnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.SCP61011OnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.SCP6101OnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.SCP6103OnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.SCP6105OnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.SCP6107OnEntityTickUpdateProcedure;
import net.mcreator.fleshthathates.procedures.SCP6108OnEntityTickUpdateProcedure;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * No extra fire damage per tick (FTH plan 3.2): every flesh mob's tick hurt itself for 3 or 5 while burning, on top of
 * vanilla fire. The flesh mob type multiplies fire damage instead (phase D5). The 6101 procedure also runs for the
 * Flesh Animal; 6108 for the Scuttler and the Cradle.
 */
@Mixin(value = {InfectedPillagerOnEntityTickUpdateProcedure.class, SCP6101OnEntityTickUpdateProcedure.class,
		SCP6103OnEntityTickUpdateProcedure.class, SCP6105OnEntityTickUpdateProcedure.class,
		SCP6107OnEntityTickUpdateProcedure.class, SCP6108OnEntityTickUpdateProcedure.class,
		SCP61011OnEntityTickUpdateProcedure.class}, remap = false)
public abstract class FthNoExtraFireMixin {

	@Redirect(method = "execute", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private static boolean creativeflesh$noExtraFire(Entity entity, DamageSource source, float amount) {
		if (source == DamageSource.ON_FIRE) return false;
		return entity.hurt(source, amount);
	}
}
