// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.content.equipment.wrench.WrenchEventHandler;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create lets every tool of the wrench tag act as its wrench. On copycat blocks {@code ToolClicks} decides that: the Engineer's Hammer is one of them. */
@Mixin(value = WrenchEventHandler.class, remap = false)
public abstract class CreateWrenchClickMixin {

	@Inject(method = "useOwnWrenchLogicForCreateBlocks", at = @At("HEAD"), cancellable = true)
	private static void creativeframes$leaveCopycats(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
		if (FrameTools.on() && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof ICopycatBlock) ci.cancel();
	}
}
