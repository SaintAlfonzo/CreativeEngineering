// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Tilled end stone ({@code #creativedelight:end_plant_soil_fast}) counts as end stone for chorus plants (farming/crops #45). */
public final class EndSoilTag {
	private static final TagKey<Block> TILLED = BlockTags.create(new ResourceLocation("creativedelight", "end_plant_soil_fast"));

	private EndSoilTag() {}

	/** {@code state.is(block)}, with tilled end stone taken for end stone. */
	public static boolean is(BlockState state, Block block) {
		return state.is(block) || block == Blocks.END_STONE && state.is(TILLED);
	}
}
