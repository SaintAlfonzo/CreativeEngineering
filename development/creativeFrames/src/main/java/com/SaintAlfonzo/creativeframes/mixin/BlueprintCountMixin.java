// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.common.item.FramedBlueprintItem;

/** Two parts with the same inner block cost a full stack: the count grew by the free space instead of the parts (premises L7). */
@Mixin(value = FramedBlueprintItem.class, remap = false)
public abstract class BlueprintCountMixin {

	@Redirect(method = "getCamoStacksMerged", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"))
	private static int creativeframes$onlyWhatFits(int space, int count) {
		return Math.min(space, count);
	}
}
