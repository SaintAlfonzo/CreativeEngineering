// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.github.elenterius.biomancy.fluid.TintedFluidType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Bile (Biomancy's acid, its only tinted fluid) can be placed in the Nether (row mod-integration #77). Its block is of
 * water material, so Forge would let the bucket steam away there.
 */
@Mixin(value = TintedFluidType.class, remap = false)
public abstract class BiomancyBileNetherMixin extends FluidType {

	private BiomancyBileNetherMixin(Properties properties) {
		super(properties);
	}

	@Override
	public boolean isVaporizedOnPlacement(Level level, BlockPos pos, FluidStack stack) {
		return false;
	}
}
