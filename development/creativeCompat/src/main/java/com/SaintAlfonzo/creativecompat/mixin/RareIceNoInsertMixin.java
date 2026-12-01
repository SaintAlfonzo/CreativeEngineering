// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Rare Ice: no item goes into ice by hand, whatever {@code allowInsertingItemsToIce} says. Rare Ice blocks come only from
 * world generation. Cancels the mod's right-click listener ({@code RareIce.rightClickBlock}) before it reads the
 * setting, so the click falls through to the normal item and block use. Skipped when Rare Ice is absent.
 */
@Pseudo
@Mixin(targets = "me.shedaniel.rareice.forge.RareIce", remap = false)
public abstract class RareIceNoInsertMixin {

	@Inject(method = "rightClickBlock", remap = false, require = 0, at = @At("HEAD"), cancellable = true)
	private static void creativecompat$noInsert(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
		ci.cancel();
	}
}
