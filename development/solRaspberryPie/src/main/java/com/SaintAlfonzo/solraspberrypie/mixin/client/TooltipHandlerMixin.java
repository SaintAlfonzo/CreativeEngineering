// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin.client;

import com.tarinoita.solsweetpotato.api.SOLSweetPotatoAPI;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Apple Pie's food tooltip reads the player's food list with {@code FoodList.get}, which throws
 * FoodListNotFoundException for a player without the food capability (a dead, not yet respawned client player; row
 * raspberry-pie-publish #56). Such a player now gets no Apple Pie tooltip lines instead of an exception.
 */
@Mixin(targets = "com.tarinoita.solsweetpotato.client.TooltipHandler", remap = false)
public abstract class TooltipHandlerMixin {
	@Inject(method = "onItemTooltip", at = @At("HEAD"), cancellable = true)
	private static void solrp$skipWithoutFoodList(ItemTooltipEvent event, CallbackInfo ci) {
		Player player = event.getEntity();
		if (player != null && !player.getCapability(SOLSweetPotatoAPI.foodCapability).isPresent()) ci.cancel();
	}
}
