// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview.mixin;

import com.SaintAlfonzo.creativepreview.PreviewWorld;
import com.SaintAlfonzo.creativepreview.PreviewWorlds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In this version every dimension shares the seed of the save; a preview world answers with its own. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelSeedMixin {
	@Inject(method = "getSeed", at = @At("HEAD"), cancellable = true)
	private void creativepreview$seed(CallbackInfoReturnable<Long> cir) {
		PreviewWorld w = PreviewWorlds.of(((Level) (Object) this).dimension());
		if (w != null) cir.setReturnValue(w.seed);
	}
}
