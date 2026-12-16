// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetRevival;
import com.github.alexthe668.domesticationinnovation.server.CommonProxy;
import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Domestication Innovation's death handler files a respawn request with part of the pet's data. {@link PetRevival}
 * files the whole pet instead; DI then sees a pet without a bed and files nothing. If filing fails DI's request stands.
 */
@Mixin(value = CommonProxy.class, remap = false)
public abstract class DiPetDeathMixin {

	@Redirect(method = "onLivingDie", at = @At(value = "INVOKE",
			target = "Lcom/github/alexthe668/domesticationinnovation/server/entity/TameableUtils;getPetBedPos(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/core/BlockPos;",
			remap = false), remap = false)
	private BlockPos creativecompat$fileWholePet(LivingEntity pet) {
		BlockPos bed = TameableUtils.getPetBedPos(pet);
		return bed != null && PetRevival.recordDeath(pet, bed) ? null : bed;
	}
}
