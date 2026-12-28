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
 * An Ender Cream Cookie (Hostile Delight's Magical Butter Cookie) gives 7 experience points in place of 2 levels: 12
 * cookies bake from two creams, so a batch is worth less than eating them (hostile_delight.md, D6).
 */
@Pseudo
@Mixin(targets = "net.mcreator.hostiledelight.procedures.MagicbuttercookiePlayerFinishesUsingItemProcedure", remap = false)
public abstract class EnderCreamCookieXpMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativedelight$flatExperience(Entity entity, CallbackInfo ci) {
		if (entity instanceof Player player) player.giveExperiencePoints(7);
		ci.cancel();
	}
}
