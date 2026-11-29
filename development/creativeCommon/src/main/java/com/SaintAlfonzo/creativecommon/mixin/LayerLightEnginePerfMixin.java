// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLight;
import net.minecraft.world.level.lighting.LayerLightEngine;
import net.minecraft.world.level.lighting.SkyLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** T3 perf hook (perf.md 3.10): the block and sky light update passes (LayerLightEngine.runUpdates, m_5738_) in a batch. */
@Mixin(value = LayerLightEngine.class, remap = false)
public abstract class LayerLightEnginePerfMixin {
	@Inject(method = "m_5738_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfLayerStart(int max, boolean blocks, boolean skies, CallbackInfoReturnable<Integer> cir) {
		PerfLight.layerStart(this);
	}

	@Inject(method = "m_5738_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfLayerEnd(int max, boolean blocks, boolean skies, CallbackInfoReturnable<Integer> cir) {
		PerfLight.layerEnd(this, (Object) this instanceof SkyLightEngine);
	}
}
