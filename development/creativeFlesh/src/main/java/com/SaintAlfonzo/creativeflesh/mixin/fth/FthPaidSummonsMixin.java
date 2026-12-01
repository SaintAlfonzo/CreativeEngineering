// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import com.SaintAlfonzo.creativeflesh.incubator.IncubatorSummons;
import net.mcreator.fleshthathates.procedures.MobAngerProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Herpad and Cradle summons paid from lifeforce (FTH plan 5.6, plan_creative_flesh.md D7). Their spawns run in the
 * delayed lambdas of {@code MobAngerProcedure} ({@code queueServerWork}): the Herpad's Pinchers and the Cradle's burst
 * (Pinchers, Flesh Humanoids, Drifters, a Flesh Animal). Every {@code addFreshEntity} there goes through
 * {@link IncubatorSummons#add} (the claim's tank pays the mob's cost, or nothing spawns), and the Cradle's own discard
 * through {@link IncubatorSummons#burst} (no despawn refund). The incubator branches' lambdas are never queued
 * (FthMobAngerMixin cancels them at HEAD), the Bulwark's branch never runs (not registered).
 */
@Mixin(value = MobAngerProcedure.class, remap = false)
public abstract class FthPaidSummonsMixin {

	// A regex selector: every synthetic lambda$execute$N (a name-only selector would take only the first method).
	@Redirect(method = "/^lambda\\$execute\\$\\d+$/", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/LevelAccessor;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"))
	private static boolean creativeflesh$paidSummon(LevelAccessor world, Entity entity) {
		return IncubatorSummons.add(world, entity);
	}

	@Redirect(method = "/^lambda\\$execute\\$\\d+$/", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;m_146870_()V"))
	private static void creativeflesh$burst(Entity entity) {
		IncubatorSummons.burst(entity);
	}
}
