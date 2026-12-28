// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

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
 * The broken thin ice rule shared by mixin.IwThinIceBreakMixin and mixin.IwThinIceDestroyMixin (CS-153, row
 * {@code biomes #26}, FBB-41): broken Immersive Weathering thin ice ends as a water source only when at least 2 of its 4
 * side neighbors are water sources that are not thin ice (open water or a waterlogged block); otherwise air.
 */
public final class ThinIceRule {

	private static final ResourceLocation THIN_ICE = new ResourceLocation("immersive_weathering", "thin_ice");
	private static Block thinIce;

	private ThinIceRule() {}

	/** Immersive Weathering's thin ice, or air when it is not registered (never matches a real thin ice check). */
	public static Block thinIce() {
		Block thin = thinIce;
		if (thin == null) {
			thin = ForgeRegistries.BLOCKS.getValue(THIN_ICE);
			if (thin == null) thin = Blocks.AIR;
			thinIce = thin;
		}
		return thin;
	}

	/** True when at least 2 side neighbors of pos are water sources that are not thin ice. */
	public static boolean keepsWater(Level level, BlockPos pos, Block thin) {
		int sources = 0;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockState side = level.getBlockState(pos.relative(dir));
			if (side.is(thin)) continue;
			FluidState fluid = side.getFluidState();
			if (fluid.isSource() && fluid.getType() == Fluids.WATER && ++sources >= 2) return true;
		}
		return false;
	}
}
