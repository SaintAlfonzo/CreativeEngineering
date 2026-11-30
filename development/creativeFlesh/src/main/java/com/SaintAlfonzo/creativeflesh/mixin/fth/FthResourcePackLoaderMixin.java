// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import com.SaintAlfonzo.creativeflesh.fth.FthAllowlist;
import com.SaintAlfonzo.creativeflesh.fth.FthPackResources;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.resource.PathPackResources;
import net.minecraftforge.resource.ResourcePackLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Serves Flesh That Hates' mod pack through {@link FthPackResources} (tags, recipes, biome modifier, names). */
@Mixin(value = ResourcePackLoader.class, remap = false)
public abstract class FthResourcePackLoaderMixin {

	@Inject(method = "createPackForMod", at = @At("RETURN"), cancellable = true)
	private static void creativeflesh$fthPack(IModFileInfo info, CallbackInfoReturnable<PathPackResources> cir) {
		if (info.getMods().stream().anyMatch(mod -> FthAllowlist.MOD_ID.equals(mod.getModId()))) {
			cir.setReturnValue(new FthPackResources(info));
		}
	}
}
