// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.pack;

import com.SaintAlfonzo.creativeflesh.pack.BiomancyPackResources;
import com.SaintAlfonzo.creativeflesh.pack.OverlayPackResources;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.resource.PathPackResources;
import net.minecraftforge.resource.ResourcePackLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Serves Biomancy's mod pack through {@link BiomancyPackResources} (merged ids, Decomposer yields, recolors) and Alex's
 * Mobs' through a plain {@link OverlayPackResources} (the recolored Tendon Whip, R60). Flesh That Hates has its own
 * (FthResourcePackLoaderMixin).
 */
@Mixin(value = ResourcePackLoader.class, remap = false)
public abstract class CfPackLoaderMixin {

	@Inject(method = "createPackForMod", at = @At("RETURN"), cancellable = true)
	private static void creativeflesh$overlayPacks(IModFileInfo info, CallbackInfoReturnable<PathPackResources> cir) {
		if (info.getMods().stream().anyMatch(mod -> BiomancyPackResources.MOD_ID.equals(mod.getModId()))) {
			cir.setReturnValue(new BiomancyPackResources(info));
		} else if (info.getMods().stream().anyMatch(mod -> "alexsmobs".equals(mod.getModId()))) {
			cir.setReturnValue(new OverlayPackResources(info, "alexsmobs"));
		}
	}
}
