// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin.visceralheap;

import biomesoplenty.common.worldgen.feature.misc.BoneSpineFeature;
import com.SaintAlfonzo.creativeworldgen.visceralheap.HeapBone;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Biomes O' Plenty's bone spines mix cracked bone in, like our teeth ({@link HeapBone}; row structure-contents #6). The
 * feature asks for the bone block's state once per block it sets. SRG: m_142674_ = place, m_49966_ = defaultBlockState.
 */
@Mixin(value = BoneSpineFeature.class, remap = false)
public abstract class HeapBoneSpineFeatureMixin {

	@Redirect(method = "m_142674_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/block/Block;m_49966_()Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState creativeworldgen$crackedBone(Block bone, FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return HeapBone.next(context.random());
	}
}
