// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.momosoftworks.coldsweat.core.init.PotionInit;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cold Sweat's two Ice Resistance potions are not registered: they are Frost Immunity now (row temperature #130, CA-32).
 * Unregistered, their ids go through the swap list like any other old id ({@code swaps/atmosphere_merge.json}), and nothing
 * lists a second bottle. {@link ColdSweatPotionRecipesMixin} stops the recipes that would ask for them. Only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.ColdSweat", remap = false)
public abstract class ColdSweatPotionsMixin {

	@Redirect(method = "<init>", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraftforge/registries/DeferredRegister;register(Lnet/minecraftforge/eventbus/api/IEventBus;)V"))
	private void creativeatmosphere$noIceResistancePotions(DeferredRegister<?> register, IEventBus bus) {
		if (register != PotionInit.POTIONS) register.register(bus);
	}
}
