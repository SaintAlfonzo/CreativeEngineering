// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetGuard;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A new pet follows or stays in place of wandering, which it gets with its first night in a pet bed. */
@Mixin(value = TamableAnimal.class, remap = false)
public abstract class TamableTameMixin {

	@Inject(method = "m_21828_", at = @At("TAIL"), remap = false) // tame
	private void creativecompat$firstMode(Player owner, CallbackInfo ci) {
		PetGuard.tamed((TamableAnimal) (Object) this);
	}
}
