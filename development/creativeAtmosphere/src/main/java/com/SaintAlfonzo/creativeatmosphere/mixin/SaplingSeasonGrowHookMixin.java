// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.seasons.CropSeasons;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Season growth for typed saplings (crops #67): a sapling grows through vanilla's random tick (stage 0 -> 1 -> tree)
 * and fires no crop-grow event, so crop seasons could not reach it. For a sapling block in a crop season type (the
 * Myrtrees rubberwood sapling, warm_wet) fire Forge's crop-grow event first; a refused check skips the tick, and a
 * fertile one queues the extra random tick like any crop ({@code seasons/CropSeasons}). Untyped saplings (vanilla,
 * Fruits Delight: their types are item tags for the tooltip only) are untouched and fire nothing.
 */
@Mixin(value = SaplingBlock.class, remap = false)
public abstract class SaplingSeasonGrowHookMixin {

	// m_213898_ = randomTick(BlockState, ServerLevel, BlockPos, RandomSource)
	@Inject(method = "m_213898_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeengineering$saplingSeason(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
												   CallbackInfo ci) {
		if (!CropSeasons.enabled() || CropSeasons.typeOf(state) == null) return;
		if (!ForgeHooks.onCropsGrowPre(level, pos, state, true)) ci.cancel();
	}
}
