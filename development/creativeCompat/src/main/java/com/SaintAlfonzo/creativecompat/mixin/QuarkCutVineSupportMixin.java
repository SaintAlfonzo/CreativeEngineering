// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.VineBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Quark's cut vine ({@code CutVineBlock.canSupportAtFace}, m_57887_) keeps a side face only while the vine above has
 * that face; unlike vanilla it never asks the wall itself, so a cut vine with no vine above turns to air on its next
 * shape update (shears on a lone wall vine left air, misc-gameplay #6, SQ-VS-12). A side face on a wall vanilla's vine
 * accepts ({@code VineBlock.isAcceptableNeighbour}) now holds, as vanilla's does. SRG names, remap = false.
 */
@Mixin(targets = "vazkii.quark.content.building.block.CutVineBlock", remap = false)
public abstract class QuarkCutVineSupportMixin {

	@Inject(method = "m_57887_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativecompat$wallHolds(BlockGetter level, BlockPos pos, Direction dir,
										  CallbackInfoReturnable<Boolean> cir) {
		if (dir.getAxis() != Direction.Axis.Y && VineBlock.isAcceptableNeighbour(level, pos.relative(dir), dir)) {
			cir.setReturnValue(true);
		}
	}
}
