// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.hostiledelight;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The effects of these Hostile Delight foods are food properties (kubejs_startup/hostiledelight/hostile_items.js), which
 * tooltips, JEED and cans read, so the code that gave them after eating does nothing. Foods that do more than add an
 * effect keep theirs.
 */
@Pseudo
@Mixin(targets = {
		"net.mcreator.hostiledelight.procedures.BlazecookiePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.BlazingapplePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.CaveskewerPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlimmeringchowderPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlowapplePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlowbreadPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlowgummyPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlowingsaucePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlowpastaPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GlowwaxshufflePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GreenpiePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GuardianfilletPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.GuardiantartarPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.MagmabrowniePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.PopsiclimePlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.RottenhamPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.SeacucumberteaPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.SilmesyrupPlayerFinishesUsingItemProcedure",
		"net.mcreator.hostiledelight.procedures.SlimestewPlayerFinishesUsingItemProcedure"
}, remap = false)
public abstract class PlainEffectProceduresMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativedelight$effectsAreFoodProperties(Entity entity, CallbackInfo ci) {
		ci.cancel();
	}
}
