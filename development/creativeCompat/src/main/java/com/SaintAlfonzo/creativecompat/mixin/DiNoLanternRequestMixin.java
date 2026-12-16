// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetNet;
import com.github.alexthe668.domesticationinnovation.server.CommonProxy;
import com.github.alexthe668.domesticationinnovation.server.misc.DIWorldData;
import com.github.alexthe668.domesticationinnovation.server.misc.LanternRequest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * DI files no new lantern requests: they hold no dimension and no pet data, and come at logouts too. {@link PetNet} files
 * its own.
 */
@Mixin(value = CommonProxy.class, remap = false)
public abstract class DiNoLanternRequestMixin {

	@Redirect(method = "onEntityLeaveWorld", at = @At(value = "INVOKE",
			target = "Lcom/github/alexthe668/domesticationinnovation/server/misc/DIWorldData;addLanternRequest(Lcom/github/alexthe668/domesticationinnovation/server/misc/LanternRequest;)V",
			remap = false), remap = false)
	private void creativecompat$noRequest(DIWorldData data, LanternRequest request) {
	}
}
