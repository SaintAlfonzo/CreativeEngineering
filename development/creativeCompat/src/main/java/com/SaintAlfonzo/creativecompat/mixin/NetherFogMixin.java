// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.fog.BiomeFog;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;

/**
 * Fog distance in the Nether ({@link BiomeFog}), at the end of {@code FogRenderer#setupFog} (m_234172_). The priority
 * puts it after Distant Horizons' own hook there, which pushes vanilla's fog out of sight. Client only.
 */
@Mixin(value = FogRenderer.class, priority = 1500, remap = false)
public abstract class NetherFogMixin {

	@Inject(method = "m_234172_", at = @At("TAIL"), require = 1, remap = false)
	private static void creativeengineering$netherFog(Camera camera, FogRenderer.FogMode mode, float renderDistance,
			boolean thickFog, float partialTick, CallbackInfo ci) {
		if (mode == FogRenderer.FogMode.FOG_TERRAIN) BiomeFog.terrain(camera, renderDistance);
	}
}
