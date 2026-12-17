// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatGuide;
import net.cozy.cozysimprovedcats.item.custom.CatGuidebook;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Cat Care Guide with the pack's pages ({@link CatGuide}). Only with Domestication Innovation and Creative Delight:
 * without them Cozy's beds, collars and ancient fish are in the game, and its own book is right.
 */
@Mixin(value = CatGuidebook.class, remap = false)
public abstract class CozyGuidebookMixin {

	@Inject(method = "content", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativecompat$packGuide(CallbackInfoReturnable<CompoundTag> cir) {
		cir.setReturnValue(CatGuide.content());
	}
}
