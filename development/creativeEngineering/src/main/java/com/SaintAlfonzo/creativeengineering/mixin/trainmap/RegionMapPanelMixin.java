// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.trainmap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.trainmap.FtbTrainMap;

import dev.ftb.mods.ftbchunks.client.RegionMapPanel;
import dev.ftb.mods.ftblibrary.util.TooltipList;

/** FTB Chunks' large map: no claim or waypoint tooltip under the train map's own (#218); Create 6 cancels the tooltip event, which FTB's does not send here. */
@Mixin(value = RegionMapPanel.class, remap = false)
public abstract class RegionMapPanelMixin {
	@Inject(method = "addMouseOverText", at = @At("HEAD"), cancellable = true, require = 0)
	private void creativeengineering$trainTooltip(TooltipList list, CallbackInfo ci) {
		if (FtbTrainMap.isTooltipShown()) ci.cancel();
	}
}
