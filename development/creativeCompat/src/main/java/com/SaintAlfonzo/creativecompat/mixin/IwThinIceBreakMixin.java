// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Broken thin ice turns to water only beside water (CS-153, row {@code biomes #26}; plan_cold_sweat.md 11.5): every
 * way Immersive Weathering's thin ice ends (mined, which leaves its reported water source through Forge's
 * onDestroyedByPlayer; IceBlock.playerDestroy and melt; cracked through by a fall or by walking) is a
 * Level.setBlock(BlockPos, BlockState, int, int) ({@code m_6933_}) of a water source over the thin ice. That water is
 * kept only when at least 2 of the 4 side neighbors are water sources that are not thin ice (open water or a
 * waterlogged block); otherwise the block becomes air, so a broken crevasse lid or the middle of an iced-over pond
 * leaves a hole instead of a new source. Other water flows into the hole as vanilla water does. Every setBlock pays one
 * block compare; only a water source placement reads the old block.
 */
@Mixin(value = Level.class, remap = false)
public abstract class IwThinIceBreakMixin {

	@Unique private static final ResourceLocation creativecompat$THIN_ICE = new ResourceLocation("immersive_weathering", "thin_ice");
	@Unique private static Block creativecompat$thinIceBlock;

	@ModifyVariable(method = "m_6933_", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false, require = 1)
	private BlockState creativecompat$thinIceBreak(BlockState state, BlockPos pos) {
		if (state.getBlock() != Blocks.WATER || !state.getFluidState().isSource()) return state;
		Block thin = creativecompat$thinIce();
		if (thin == Blocks.AIR) return state;
		Level level = (Level) (Object) this;
		if (!level.getBlockState(pos).is(thin)) return state;
		int sources = 0;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockState side = level.getBlockState(pos.relative(dir));
			if (side.is(thin)) continue;
			FluidState fluid = side.getFluidState();
			if (fluid.isSource() && fluid.getType() == Fluids.WATER && ++sources >= 2) return state;
		}
		return Blocks.AIR.defaultBlockState();
	}

	@Unique
	private static Block creativecompat$thinIce() {
		Block thin = creativecompat$thinIceBlock;
		if (thin == null) {
			thin = ForgeRegistries.BLOCKS.getValue(creativecompat$THIN_ICE);
			if (thin == null) thin = Blocks.AIR; // not registered: never matches
			creativecompat$thinIceBlock = thin;
		}
		return thin;
	}
}
