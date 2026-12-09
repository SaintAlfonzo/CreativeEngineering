// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import com.SaintAlfonzo.creativedelight.crops.WeedHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@link WeedHarvest#afterPlace}: a weed replanted after a harvest (age 0 over a grown weed) is removed (crops #61).
 * Immersive Weathering's WeedsBlock does not override {@code onPlace} (m_6807_), so the hook sits on the inherited
 * {@code BlockBehaviour.onPlace}; any other block returns at the block check.
 */
@Mixin(value = BlockBehaviour.class, remap = false)
public abstract class WeedsNoReplantMixin {

	@Inject(method = "m_6807_", at = @At("HEAD"), remap = false)
	private void creativedelight$weedsNoReplant(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving, CallbackInfo ci) {
		WeedHarvest.afterPlace(state, level, pos, oldState, isMoving);
	}
}
