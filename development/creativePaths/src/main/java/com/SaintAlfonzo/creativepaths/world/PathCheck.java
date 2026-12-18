// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * How much of the ground around a player is path (design section 1 "What counts as a path"). The tag
 * {@code creativepaths:path_blocks} is filled through {@code global.tags} (kubejs/data/creativepaths/kubejs/tags/), seeded
 * from {@code forge:via_romana_path_block} without air. 1.1.3's tag holds air and counts the layer at the player's feet,
 * so any open field passes there; here air never counts, whatever the tag says.
 */
public final class PathCheck {

	public static final TagKey<Block> PATH_BLOCKS = BlockTags.create(new ResourceLocation(CreativePaths.MOD_ID, "path_blocks"));

	private PathCheck() {
	}

	public static boolean isPath(BlockState state) {
		return !state.isAir() && state.is(PATH_BLOCKS);
	}

	/**
	 * Share of the (2r+1) x (2r+1) columns around {@code feet} whose block at the feet (a slab, a dirt path) or the block
	 * under it is path. 0 when the area is not loaded.
	 */
	public static float quality(Level level, BlockPos feet, int radius) {
		int path = 0, all = 0;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				all++;
				p.set(feet.getX() + dx, feet.getY(), feet.getZ() + dz);
				if (!level.isLoaded(p)) continue;
				if (isPath(level.getBlockState(p))) {
					path++;
					continue;
				}
				p.move(0, -1, 0);
				if (isPath(level.getBlockState(p))) path++;
			}
		}
		return all == 0 ? 0 : (float) path / all;
	}

	/** Free blocks above a node, up to 4: its clearance. */
	public static int clearance(Level level, BlockPos feet) {
		int free = 0;
		BlockPos.MutableBlockPos p = feet.mutable();
		BlockState own = level.getBlockState(p);
		if (isPath(own) || !own.getCollisionShape(level, p).isEmpty()) p.move(0, 1, 0);
		for (int i = 0; i < 4; i++, p.move(0, 1, 0)) {
			if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) break;
			free++;
		}
		return free;
	}
}
