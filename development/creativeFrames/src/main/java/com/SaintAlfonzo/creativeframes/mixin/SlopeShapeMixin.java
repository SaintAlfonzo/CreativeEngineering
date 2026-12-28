// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.stack.SlopeShapes;
import com.copycatsplus.copycats.CCShapes;
import com.copycatsplus.copycats.content.copycat.slope.CopycatSlopeBlock;
import com.copycatsplus.copycats.content.copycat.vertical_slope.CopycatVerticalSlopeBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A slope is solid as high as it is drawn, not half of it (plan CF31). */
@Mixin(value = {CopycatSlopeBlock.class, CopycatVerticalSlopeBlock.class}, remap = false)
public abstract class SlopeShapeMixin {

	@Redirect(method = "m_5940_", at = @At(value = "INVOKE", target = "Lcom/copycatsplus/copycats/CCShapes$MutableShape;toShape()Lnet/minecraft/world/phys/shapes/VoxelShape;"))
	private VoxelShape creativeframes$full(CCShapes.MutableShape shape) {
		return SlopeShapes.full(shape);
	}
}
