// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetGuard;
import com.github.alexthe666.citadel.server.entity.IComandableMob;
import com.github.alexthe668.domesticationinnovation.server.block.DrumBlock;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The Command Drum's wander command skips pets that never slept in a pet bed; any of its commands ends a guard. */
@Mixin(value = DrumBlock.class, remap = false)
public abstract class DiDrumCommandMixin {

	@Redirect(method = "issueCommand", at = @At(value = "INVOKE",
			target = "Lcom/github/alexthe666/citadel/server/entity/IComandableMob;setCommand(I)V", remap = false), remap = false)
	private void creativecompat$bedFirst(IComandableMob pet, int command) {
		if (PetGuard.drum(pet, command)) pet.setCommand(command);
	}

	/** The glow every pet in reach gets, those without command modes (goose, Alex's Mobs) included. */
	@Redirect(method = "issueCommand", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/Animal;m_7292_(Lnet/minecraft/world/effect/MobEffectInstance;)Z", remap = false),
			require = 1, remap = false)
	private boolean creativecompat$endGuard(Animal pet, MobEffectInstance glow) {
		PetGuard.stop(pet);
		return pet.addEffect(glow);
	}
}
