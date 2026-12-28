// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import forge.net.mca.client.gui.Button;
import forge.net.mca.entity.interaction.Constraint;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/**
 * MCA's Armor and Locations buttons have no rule; they get "family", which the server sends for every trusted player
 * ({@link McaInteractDataMixin}), so others see them grayed out.
 */
@Mixin(value = Button.class, remap = false)
public abstract class McaButtonAccessMixin {

	@Shadow
	@Final
	private String identifier;

	@Inject(method = "getConstraints", at = @At("RETURN"), cancellable = true, require = 1)
	private void ce$trustedOnly(CallbackInfoReturnable<Stream<Constraint>> cir) {
		if ("gui.button.armor".equals(this.identifier) || "gui.button.locations".equals(this.identifier)) {
			cir.setReturnValue(Stream.concat(cir.getReturnValue(), Stream.of(Constraint.FAMILY)));
		}
	}
}
