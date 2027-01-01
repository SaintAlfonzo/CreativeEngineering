// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.SaintAlfonzo.creativecompat.compat.HullShapes;

import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The sloped corners of a train hull or boiler reach into the block diagonally next to it. Vanilla skips a block one
 * edge away from the moving box unless it is a moving piston, so those corners had no collision; this lets hulls and
 * boilers ({@link HullShapes.ReachesDiagonally}) through too. The only {@code is} call (m_60713_) in computeNext, which keeps its name (it overrides Guava's).
 */
@Mixin(value = BlockCollisions.class, remap = false)
public abstract class WideBlockEdgeCollisionMixin {

	@Redirect(method = "computeNext()Lnet/minecraft/world/phys/shapes/VoxelShape;", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/block/state/BlockState;m_60713_(Lnet/minecraft/world/level/block/Block;)Z"))
	private boolean creativecompat$edgeToo(BlockState state, Block movingPiston) {
		return state.is(movingPiston) || state.getBlock() instanceof HullShapes.ReachesDiagonally;
	}
}
