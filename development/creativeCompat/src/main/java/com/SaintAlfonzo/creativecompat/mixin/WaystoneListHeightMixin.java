// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The list of waystones shows more of them on a page: Waystones fills 60 % of the screen's height ({@code [waystones] listHeight}). */
@Pseudo
@Mixin(targets = "net.blay09.mods.waystones.client.gui.screen.WaystoneSelectionScreenBase", remap = false)
public abstract class WaystoneListHeightMixin {

	@ModifyConstant(method = "m_7856_", constant = @Constant(floatValue = 0.6F), remap = false) // init
	private float creativecompat$listHeight(float share) {
		return CompatConfig.WAYSTONES.listHeight.get().floatValue();
	}
}
