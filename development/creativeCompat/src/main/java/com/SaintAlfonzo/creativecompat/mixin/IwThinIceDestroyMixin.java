// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.SaintAlfonzo.creativecompat.compat.ThinIceRule;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mined thin ice follows {@link ThinIceRule} (CS-153, row {@code biomes #26}, FBB-41). Mining runs two steps: Forge's
 * onDestroyedByPlayer sets the block's reported fluid over the thin ice (IwThinIceBreakMixin applies the rule there),
 * then IceBlock.playerDestroy ({@code m_6240_}, which Immersive Weathering's ThinIceBlock inherits) places water again
 * over a solid block or a liquid below. That second placement sees air, not thin ice, so unchecked it left a water
 * source on a pillar or in the middle of an iced pond. For thin ice already removed, the second placement applies the
 * rule itself: water only with 2 open water sources beside it (a mined pond edge ends as a source), otherwise nothing
 * (air stays). While the thin ice is still there IwThinIceBreakMixin decides; plain ice is untouched.
 */
@Mixin(value = IceBlock.class, remap = false)
public abstract class IwThinIceDestroyMixin {

	@Redirect(method = "m_6240_", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/Level;m_46597_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean creativecompat$thinIceWater(Level level, BlockPos pos, BlockState water) {
		Block thin = ThinIceRule.thinIce();
		if (thin != Blocks.AIR && (Object) this == thin && !level.getBlockState(pos).is(thin)
				&& !ThinIceRule.keepsWater(level, pos, thin)) return false;
		return level.setBlockAndUpdate(pos, water);
	}
}
