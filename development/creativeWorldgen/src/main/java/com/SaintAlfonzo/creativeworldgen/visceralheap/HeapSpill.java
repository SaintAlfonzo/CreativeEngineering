// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.visceralheap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Flesh that the Visceral Heap's features build past the biome's edge is a rotten flesh block (row biomes #22). Asked for
 * every block world generation sets while it decorates ({@code mixin/visceralheap/HeapSpillMixin}): flesh and porous flesh
 * in the Nether outside the Heap. The Heap's own ground comes from its surface rule, which stops at the edge.
 */
public final class HeapSpill {

	private static final ResourceKey<Biome> HEAP =
			ResourceKey.create(Registry.BIOME_REGISTRY, new ResourceLocation("biomesoplenty", "visceral_heap"));

	private HeapSpill() {}

	/** Read on first use, at world generation: every block is registered by then. */
	private static final class Found {
		static final Block FLESH = block("biomesoplenty", "flesh");
		static final Block POROUS_FLESH = block("biomesoplenty", "porous_flesh");
		static final Block ROTTEN = block("architects_palette", "rotten_flesh_block");

		private static Block block(String mod, String path) {
			ResourceLocation id = new ResourceLocation(mod, path);
			return ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id) : Blocks.AIR;
		}
	}

	/** The state to place at {@code pos}: {@code state} itself for everything but Heap flesh outside the Heap. */
	public static BlockState outside(WorldGenRegion region, BlockPos pos, BlockState state) {
		if (state.isAir()) return state;
		Block block = state.getBlock();
		if (block != Found.FLESH && block != Found.POROUS_FLESH || Found.ROTTEN == Blocks.AIR) return state;
		if (region.getLevel().dimension() != Level.NETHER || region.getBiome(pos).is(HEAP)) return state;
		return Found.ROTTEN.defaultBlockState();
	}
}
