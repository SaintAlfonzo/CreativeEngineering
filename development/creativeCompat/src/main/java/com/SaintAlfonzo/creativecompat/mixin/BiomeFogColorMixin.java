// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecompat.fog.BiomeFog;

import net.minecraft.world.level.biome.Biome;

/** Fog colors per biome ({@link BiomeFog}): {@code Biome#getFogColor} (m_47539_) answers the config's color. Client only. */
@Mixin(value = Biome.class, remap = false)
public abstract class BiomeFogColorMixin {

	@Inject(method = "m_47539_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$configColor(CallbackInfoReturnable<Integer> cir) {
		int color = BiomeFog.color((Biome) (Object) this);
		if (color >= 0) cir.setReturnValue(color);
	}
}
