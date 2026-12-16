// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.seasons.FungalSky;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fungal season sky (seasons #4, crops.md 2.12.1): a biome in {@code creativeatmosphere:seasons/fungal} reports its sky
 * color tinted toward mycelium purple ({@link FungalSky}). ClientLevel.getSkyColor samples every nearby biome's
 * color, so the tint blends in at the biome edge like any sky color. Client only.
 */
@Mixin(value = Biome.class, remap = false)
public abstract class FungalSkyColorMixin {

	// m_47463_ = Biome.getSkyColor()
	@Inject(method = "m_47463_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeengineering$fungalSky(CallbackInfoReturnable<Integer> cir) {
		int tinted = FungalSky.tint((Biome) (Object) this, cir.getReturnValueI());
		if (tinted != cir.getReturnValueI()) cir.setReturnValue(tinted);
	}
}
