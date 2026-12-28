// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.claims.FtbClaims;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.MapProcessor;
import xaero.map.gui.GuiMap;
import xaero.map.gui.MapTileSelection;
import xaero.map.gui.dropdown.rightclick.RightClickOption;

/** Claim and unclaim for FTB Chunks in the right-click menu of Xaero's World Map. */
@Mixin(value = GuiMap.class, remap = false)
public abstract class XaeroClaimOptionsMixin {

	@Shadow(remap = false)
	private MapTileSelection mapTileSelection;
	@Shadow(remap = false)
	private MapProcessor mapProcessor;

	@Inject(method = "getRightClickOptions", at = @At("RETURN"), remap = false)
	private void creativecompat$claims(CallbackInfoReturnable<ArrayList<RightClickOption>> cir) {
		FtbClaims.addOptions((GuiMap) (Object) this, cir.getReturnValue(), mapTileSelection,
				mapProcessor.getMapWorld().getCurrentDimension());
	}
}
