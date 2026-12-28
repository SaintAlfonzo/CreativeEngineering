// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.railwayteam.railways.compat.tracks.mods.BiomesOPlentyTrackCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Arrays;

/**
 * Steam 'n' Rails 1.6.6 builds a standard, wide and narrow track (and their incomplete items) for each of 11 Biomes O' Plenty
 * woods. A wood whose track is listed in {@link BlockCuts} (TODO {@code performance-and-server #53}) is taken out of the
 * name list before any track material, block or item of it is made, as {@link RailwaysDesiresTrackCutMixin} does.
 */
@Mixin(value = BiomesOPlentyTrackCompat.class, remap = false)
public abstract class RailwaysBopTrackCutMixin {

	@ModifyArg(method = "register()V", remap = false,
			at = @At(value = "INVOKE", remap = false,
					target = "Lcom/railwayteam/railways/compat/tracks/mods/BiomesOPlentyTrackCompat;register([Ljava/lang/String;)V"))
	private static String[] creativecommon$dropCutWoods(String[] names) {
		return Arrays.stream(names).filter(n -> !BlockCuts.isBopTrackCut(n)).toArray(String[]::new);
	}
}
