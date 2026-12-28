// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.saw.FrameSaw;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xfacthd.framedblocks.client.screen.FramingSawScreen;

/** The empty input slot of the saw shows the Framed Block, not the old Framed Cube. */
@Mixin(value = FramingSawScreen.class, remap = false)
public abstract class SawScreenMixin {

	@Shadow
	@Final
	@Mutable
	private ItemStack cubeStack;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void creativeframes$framedBlock(CallbackInfo ci) {
		cubeStack = new ItemStack(FrameSaw.input(cubeStack.getItem()));
	}
}
