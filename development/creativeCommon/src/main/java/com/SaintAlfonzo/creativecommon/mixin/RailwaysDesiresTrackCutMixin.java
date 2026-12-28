// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.railwayteam.railways.compat.tracks.mods.DreamsAndDesiresTrackCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Arrays;

/**
 * Steam 'n' Rails 1.6.6 builds a standard, wide and narrow track (and their incomplete items) for each Create: Dreams &amp;
 * Desires wood, and registers them even when the wood's slab is missing (its {@code shouldRegisterMissing} is true while
 * D&amp;D is loaded). A wood listed in {@link BlockCuts} (perf.md 11.4, TODO {@code performance-and-server #44}) is taken
 * out of the name list before any track material, block or item of it is made.
 */
@Mixin(value = DreamsAndDesiresTrackCompat.class, remap = false)
public abstract class RailwaysDesiresTrackCutMixin {

	@ModifyArg(method = "register()V", remap = false,
			at = @At(value = "INVOKE", remap = false,
					target = "Lcom/railwayteam/railways/compat/tracks/mods/DreamsAndDesiresTrackCompat;register([Ljava/lang/String;)V"))
	private static String[] creativecommon$dropCutWoods(String[] names) {
		return Arrays.stream(names).filter(n -> !BlockCuts.isDesiresTrackCut(n)).toArray(String[]::new);
	}
}
