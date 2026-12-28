// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.common.block.prism.FramedPrismBlock;

/**
 * The box of a sideways inner prism has its notch on the side opposite to the drawn one, so a click into the notch misses it.
 * m_122424_ = Direction.getOpposite.
 */
@Mixin(value = FramedPrismBlock.class, remap = false)
public abstract class InnerPrismShapeMixin {

	@Redirect(method = "generateInnerShapes", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Direction;m_122424_()Lnet/minecraft/core/Direction;"))
	private static Direction creativeframes$notchSide(Direction facing) {
		return facing;
	}
}
