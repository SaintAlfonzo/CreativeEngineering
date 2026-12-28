// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetGuard;
import com.github.alexthe666.citadel.server.entity.IComandableMob;
import com.github.alexthe668.domesticationinnovation.server.block.DrumBlock;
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
}
