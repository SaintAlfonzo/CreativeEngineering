package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.seasons.CropSeasons;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Crop seasons for grass spread (farming/crops #28, feature_writeup/crops.md 2.12.1): a grass block's random tick
 * spreads it onto dirt without a crop-grow event, so {@link CropSeasons} never saw it. When the block is typed
 * ({@code creativeatmosphere:crop_seasons/grass}, the json is the switch) and its season is off, the tick is skipped
 * with {@code offPenalty}'s chance. A grass block that can no longer be grass (covered) always runs its tick, so
 * turning back to dirt is not slowed. Mycelium and nylium share the class and are untyped: unchanged.
 * Priority 800: its HEAD callback runs before Snow! Real Magic's (1000), which cancels the tick, and before Creative
 * Compat's whole-tick replacement under SRM (900; snow_real_magic.md ruling R17).
 */
@Mixin(value = SpreadingSnowyDirtBlock.class, remap = false, priority = 800)
public abstract class GrassSpreadSeasonMixin {

	// m_56823_ = SpreadingSnowyDirtBlock.canBeGrass(BlockState, LevelReader, BlockPos)
	@Shadow(remap = false)
	private static boolean m_56823_(BlockState state, LevelReader level, BlockPos pos) {
		throw new AssertionError();
	}

	// m_213898_ = randomTick(BlockState, ServerLevel, BlockPos, RandomSource)
	@Inject(method = "m_213898_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeengineering$grassSeason(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
												 CallbackInfo ci) {
		CropSeasons.Type type = CropSeasons.typeOf(state);
		if (type != null && m_56823_(state, level, pos) && CropSeasons.refuseSpread(level, pos, type)) ci.cancel();
	}
}
