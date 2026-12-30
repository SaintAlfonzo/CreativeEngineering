// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.voidair.DimensionFlag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** {@code ServerPlayer.isChangingDimension}, private, for {@code voidair.VoidAir}. SRG name, {@code remap = false}. */
@Mixin(value = ServerPlayer.class, remap = false)
public abstract class ServerPlayerDimensionMixin implements DimensionFlag {

	@Shadow
	private boolean f_8927_; // isChangingDimension

	@Override
	public void creativeatmosphere$setChangingDimension(boolean value) {
		f_8927_ = value;
	}
}
