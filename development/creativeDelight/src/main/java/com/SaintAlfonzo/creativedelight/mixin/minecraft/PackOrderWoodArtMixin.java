// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import com.SaintAlfonzo.creativedelight.compat.art.WoodArt;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * {@code PackRepository.rebuildSelected} ({@code m_10517_}): the recolored Blossom and Ancient textures and the crop looks go
 * right above the mods' own files, below KubeJS and every pack the player picks. A pack's own position only offers the bottom (under Quark)
 * or the top (over the player's packs), and the order saved in options.txt would then stay.
 */
@Mixin(PackRepository.class)
public abstract class PackOrderWoodArtMixin {

	@Inject(method = "m_10517_", remap = false, at = @At("RETURN"), cancellable = true)
	private void creativedelight$placeWoodArt(CallbackInfoReturnable<List<Pack>> cir) {
		List<Pack> packs = cir.getReturnValue(), placed = WoodArt.place(packs, Pack::getId);
		if (placed != packs) cir.setReturnValue(placed);
	}
}
