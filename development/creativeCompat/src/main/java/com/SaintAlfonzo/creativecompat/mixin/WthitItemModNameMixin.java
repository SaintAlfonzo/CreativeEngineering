// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * One mod-name line per item tooltip (ui/tooltips, feature_writeup/tooltips.md 3). WTHIT 5.36.1 appends the item's mod
 * name in {@code WailaClient.onItemTooltip} (its ItemTooltipEvent listener, NORMAL priority, config
 * {@code waila:show_item_mod_name}, default on) and Mod Name Tooltip appends it again at LOW unless the last line is
 * already the name. Any line a NORMAL listener added after WTHIT's (Creative Compat's "Pottable", Supplementaries'
 * "Placeable") left the name in the middle, so Mod Name Tooltip added a second one. With both mods loaded
 * (CompatMixinPlugin NEEDS_ALL) WTHIT's item-tooltip name is skipped; Mod Name Tooltip's line stays, after every
 * NORMAL line. WTHIT's HUD mod name ({@code show_mod_name}) is untouched.
 */
@Pseudo
@Mixin(targets = "mcp.mobius.waila.WailaClient", remap = false)
public class WthitItemModNameMixin {

	@Inject(method = "onItemTooltip", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativecompat$oneModNameLine(ItemStack stack, List<Component> tooltip, CallbackInfo ci) {
		ci.cancel();
	}
}
