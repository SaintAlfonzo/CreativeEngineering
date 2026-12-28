// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.quark.content.management.module.ItemSharingModule;

/**
 * Quark's own item sharing on Shift and the chat key is off: {@code client.ShareKeys} has that key. The module itself
 * stays on, since it also draws the item icons in chat.
 */
@Mixin(value = ItemSharingModule.class, remap = false)
public abstract class QuarkItemSharingMixin {

	@Inject(method = "clicc", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$notQuarks(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}
}
