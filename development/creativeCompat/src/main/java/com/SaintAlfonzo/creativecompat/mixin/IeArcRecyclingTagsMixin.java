// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import dev.latvian.mods.kubejs.recipe.RecipesEventJS;

import net.minecraft.server.MinecraftServer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A second /reload that starts before the first one is done crashed the server with "Empty array?"
 * (engineering-recipes #6). Immersive Engineering fills its arc recycling recipes at the first server tick or datapack
 * sync after a load, from the outputs of the other recipes. From the start of a /reload to the end of its recipe event
 * KubeJS holds {@code RecipesEventJS.instance}, and while it does every item tag, on any thread, reads as the tags of
 * the load in progress: none, until that load has them. The sync of the first /reload then found metal press outputs
 * (tags) empty.
 *
 * <p>The game's own tags are bound at that point, so the calculation runs with KubeJS's view set aside. Waiting for the
 * second /reload instead is no option: the recipes go to the clients right after the sync event, and Immersive
 * Engineering throws on a recycling list that is not filled by then. Server thread only, as is everything else that
 * sets the field, so nothing can start or end a load meanwhile.
 */
@Mixin(targets = "blusunrize.immersiveengineering.common.crafting.ArcRecyclingCalculator$1", remap = false)
public abstract class IeArcRecyclingTagsMixin {

	@Unique
	private static final Logger creativecompat$LOG = LoggerFactory.getLogger("creativecompat/arc-recycling");

	@Shadow(remap = false)
	private void fillInRecipes(MinecraftServer server) {
		throw new AssertionError();
	}

	@Inject(method = "fillInRecipes", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$realTags(MinecraftServer server, CallbackInfo ci) {
		RecipesEventJS loading = RecipesEventJS.instance;
		if (loading == null) return;
		ci.cancel();
		creativecompat$LOG.info("[arc-recycling] a /reload is in progress: recycling recipes filled with the loaded tags");
		RecipesEventJS.instance = null;
		try {
			fillInRecipes(server);
		} finally {
			RecipesEventJS.instance = loading;
		}
	}
}
