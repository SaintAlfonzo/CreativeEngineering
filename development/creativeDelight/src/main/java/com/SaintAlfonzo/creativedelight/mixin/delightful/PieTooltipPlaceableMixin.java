// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.delightful;

import com.SaintAlfonzo.creativedelight.CDConfig;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Placeable tooltip lines (QoL-2, placeable_food.md): Delightful's {@code PieEvents.onPieTooltip} adds its own
 * "Placeable" line ({@code delightful.placeable.desc}) to every Farmer's Delight {@code PieBlock} item and every pie
 * Delightful makes placeable. It runs in ItemTooltipEvent at NORMAL, after KubeJS's tooltip handlers (HIGH), so
 * Creative Delight's placeable_tooltip.js cannot strip it by key and those pies showed "Placeable" twice. With the
 * {@code placeableTooltips} switch on the script's line is the only one; off, Delightful's line stays, as the mods'
 * own lines do.
 */
@Pseudo
@Mixin(targets = {"net.brnbrd.delightful.common.events.pie.PieEvents"}, remap = false)
public abstract class PieTooltipPlaceableMixin {

	@Inject(method = "onPieTooltip", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativedelight$dropPlaceableLine(ItemTooltipEvent event, CallbackInfo ci) {
		if (CDConfig.qol(CDConfig.PLACEABLE_TOOLTIPS)) ci.cancel();
	}
}
