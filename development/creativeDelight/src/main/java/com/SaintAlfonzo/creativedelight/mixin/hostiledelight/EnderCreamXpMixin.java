// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.hostiledelight;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ender Cream (Hostile Delight's Magical Butter) gives 55 experience points in place of 5 levels, so its worth does not
 * grow with the eater's level (hostile_delight.md, D6).
 */
@Pseudo
@Mixin(targets = "net.mcreator.hostiledelight.procedures.MagicalbutterPlayerFinishesUsingItemProcedure", remap = false)
public abstract class EnderCreamXpMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativedelight$flatExperience(Entity entity, CallbackInfo ci) {
		if (entity instanceof Player player) player.giveExperiencePoints(55);
		ci.cancel();
	}
}
