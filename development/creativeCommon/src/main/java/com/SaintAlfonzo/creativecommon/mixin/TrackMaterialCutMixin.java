// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.simibubi.create.content.trains.track.TrackMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A track curve stores its material as text ({@code create_dd:smoked_wide}), in the track's block entity and in the train
 * network's world data, where no registry alias reaches it. Create 0.5.1.i's {@code TrackMaterial.deserialize} answers an
 * unknown name with andesite, which would also turn a wide or narrow curve into a standard one for good. The materials of
 * cut tracks ({@link BlockCuts#trackMaterial}) are read as Steam 'n' Rails oak of the same gauge.
 */
@Mixin(value = TrackMaterial.class, remap = false)
public abstract class TrackMaterialCutMixin {

	@ModifyVariable(method = "deserialize(Ljava/lang/String;)Lcom/simibubi/create/content/trains/track/TrackMaterial;",
			at = @At("HEAD"), argsOnly = true, remap = false)
	private static String creativecommon$cutTrackMaterial(String name) {
		return BlockCuts.trackMaterial(name);
	}
}
