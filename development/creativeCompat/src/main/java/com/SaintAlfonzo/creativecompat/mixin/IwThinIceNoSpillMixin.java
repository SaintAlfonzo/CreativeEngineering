// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Immersive Weathering's thin ice holds its water (CS-92, row {@code biomes #26}; plan_cold_sweat.md 11.6): the block
 * reports a water source as its fluid and schedules a fluid tick on every shape update, so over air (a crevasse lid
 * above its 0 to 3 blocks of air, a pond's edge) the water spilled out of it. FlowingFluid.spread ({@code m_76010_},
 * HEAD) is skipped when the block at the position is thin ice; broken thin ice follows {@link IwThinIceBreakMixin} (CS-153).
 * Every other spread pays one block read and one identity compare.
 */
@Mixin(value = FlowingFluid.class, remap = false)
public abstract class IwThinIceNoSpillMixin {

	@Unique private static final ResourceLocation creativecompat$THIN_ICE = new ResourceLocation("immersive_weathering", "thin_ice");
	@Unique private static Block creativecompat$thinIce;

	@Inject(method = "m_76010_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$thinIceHolds(LevelAccessor level, BlockPos pos, FluidState fluid, CallbackInfo ci) {
		Block thin = creativecompat$thinIce;
		if (thin == null) {
			thin = ForgeRegistries.BLOCKS.getValue(creativecompat$THIN_ICE);
			if (thin == null) thin = Blocks.AIR; // not registered: never matches a fluid's block
			creativecompat$thinIce = thin;
		}
		if (thin != Blocks.AIR && level.getBlockState(pos).is(thin)) ci.cancel();
	}
}
