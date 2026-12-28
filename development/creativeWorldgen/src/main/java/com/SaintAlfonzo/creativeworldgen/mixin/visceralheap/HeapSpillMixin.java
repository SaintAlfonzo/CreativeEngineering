// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin.visceralheap;

import com.SaintAlfonzo.creativeworldgen.visceralheap.HeapSpill;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * {@code WorldGenRegion.setBlock} ({@code m_6933_}, the one every shorter form calls): Heap flesh outside the Heap is
 * placed as rotten flesh ({@link HeapSpill}). SRG name, {@code remap = false}; applied only with Biomes O' Plenty.
 */
@Mixin(value = WorldGenRegion.class, remap = false)
public abstract class HeapSpillMixin {

	@ModifyVariable(method = "m_6933_", at = @At("HEAD"), argsOnly = true, require = 1, remap = false)
	private BlockState creativeworldgen$spill(BlockState state, BlockPos pos) {
		return HeapSpill.outside((WorldGenRegion) (Object) this, pos, state);
	}
}
