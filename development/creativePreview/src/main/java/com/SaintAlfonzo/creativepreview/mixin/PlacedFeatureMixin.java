// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview.mixin;

import com.SaintAlfonzo.creativepreview.PreviewGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Preview worlds get trees, plants, rocks and ice, but no ores, dungeons, springs or geodes. */
@Mixin(PlacedFeature.class)
public abstract class PlacedFeatureMixin {
	@Inject(method = "placeWithBiomeCheck", at = @At("HEAD"), cancellable = true)
	private void creativepreview$skip(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (generator instanceof PreviewGenerator g && !g.wants((PlacedFeature) (Object) this)) cir.setReturnValue(false);
	}
}
