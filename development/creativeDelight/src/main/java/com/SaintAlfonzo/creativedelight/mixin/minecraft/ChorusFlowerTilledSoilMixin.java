// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import com.SaintAlfonzo.creativedelight.crops.EndSoilTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Chorus flowers stand and grow on tilled end stone as on end stone (farming/crops #45, {@link EndSoilTag}); SRG names: canSurvive and randomTick. */
@Mixin(value = ChorusFlowerBlock.class, remap = false)
public abstract class ChorusFlowerTilledSoilMixin {

	@Redirect(method = {"m_7898_", "m_213898_"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;m_60713_(Lnet/minecraft/world/level/block/Block;)Z"),
			remap = false, require = 2)
	private boolean creativedelight$tilledEndStone(BlockState state, Block block) {
		return EndSoilTag.is(state, block);
	}
}
