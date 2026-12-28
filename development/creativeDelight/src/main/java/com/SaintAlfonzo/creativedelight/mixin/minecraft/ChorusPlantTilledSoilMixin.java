// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import com.SaintAlfonzo.creativedelight.crops.EndSoilTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Chorus plants stand on and connect to tilled end stone as to end stone (farming/crops #45, {@link EndSoilTag}); SRG names: canSurvive, updateShape and getStateForPlacement(BlockGetter, BlockPos). */
@Mixin(value = ChorusPlantBlock.class, remap = false)
public abstract class ChorusPlantTilledSoilMixin {

	@Redirect(method = {"m_7898_", "m_7417_", "m_51710_"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;m_60713_(Lnet/minecraft/world/level/block/Block;)Z"),
			remap = false, require = 3)
	private boolean creativedelight$tilledEndStone(BlockState state, Block block) {
		return EndSoilTag.is(state, block);
	}
}
