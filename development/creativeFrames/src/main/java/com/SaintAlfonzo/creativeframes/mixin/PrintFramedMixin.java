// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.schematic.FrameSchematics;
import com.simibubi.create.compat.Mods;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create prints the inner block of every framed block, not only of FramedBlocks' own ids. Create asks this only for schematics. */
@Mixin(value = Mods.class, remap = false)
public abstract class PrintFramedMixin {

	@Inject(method = "contains", at = @At("HEAD"), cancellable = true)
	private void creativeframes$framed(ItemLike entry, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == Mods.FRAMEDBLOCKS && FrameSchematics.framed(entry)) cir.setReturnValue(true);
	}
}
