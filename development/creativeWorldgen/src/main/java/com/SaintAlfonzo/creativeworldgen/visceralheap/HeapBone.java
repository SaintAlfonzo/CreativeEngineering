// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.visceralheap;

import com.SaintAlfonzo.creativeworldgen.CWGConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The bone of the Visceral Heap's teeth and spines (row structure-contents #6; plan_scratchpad_1214 R96, D105): a share of
 * the blocks ({@code [worldgen.visceral_heap] crackedBoneShare}) is Philips Ruins' cracked bone, upright like the bone
 * block it replaces. Picked with the feature's own random, so a seed always gives the same world.
 */
public final class HeapBone {

	private static final ResourceLocation CRACKED = new ResourceLocation("philipsruins", "cracked_bone");

	private HeapBone() {}

	public static BlockState next(RandomSource random) {
		BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
		if (!ForgeRegistries.BLOCKS.containsKey(CRACKED) || random.nextDouble() >= CWGConfig.WORLDGEN.visceralHeap.crackedBoneShare.get()) return bone;
		Block block = ForgeRegistries.BLOCKS.getValue(CRACKED);
		BlockState cracked = block.defaultBlockState();
		return cracked.hasProperty(BlockStateProperties.AXIS)
				? cracked.setValue(BlockStateProperties.AXIS, bone.getValue(BlockStateProperties.AXIS)) : cracked;
	}
}
