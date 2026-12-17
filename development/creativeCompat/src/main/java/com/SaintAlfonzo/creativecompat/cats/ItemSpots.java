// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Where an item a cat plays with may end up ({@link CatItemPlayGoal}): never in or beside a fluid, fire, cactus or
 * portal, nor in the void. Reads blocks only, so it runs without a level; the caller makes sure the chunks are loaded.
 */
final class ItemSpots {

	/** Half an item entity's width, and its height. */
	private static final double HALF = 0.125;
	private static final double HEIGHT = 0.25;
	private static final int LONGEST_FALL = 400;
	/** An item lying this near an edge may as well fall over it: the real one is off from the one reckoned here. */
	private static final double EDGE = 0.35;

	private ItemSpots() {}

	static boolean hazard(BlockGetter level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		Block block = state.getBlock();
		return !state.getFluidState().isEmpty() || block instanceof BaseFireBlock || block instanceof CactusBlock
				|| block instanceof CampfireBlock || block instanceof NetherPortalBlock || block instanceof EndPortalBlock
				|| block instanceof PowderSnowBlock || block == Blocks.LAVA_CAULDRON;
	}

	/** Nothing an item would lie in or stand against. */
	static boolean open(BlockGetter level, BlockPos pos) {
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	/** An item at {@code pos} falls when it is pushed this way: the block beside it and the one below that are open. */
	static boolean ledge(BlockGetter level, BlockPos pos, Direction side) {
		BlockPos beside = pos.relative(side);
		return open(level, beside) && open(level, beside.below());
	}

	/** Solid ground with a free block above, no hazard and no drop around it. */
	static boolean restingPlace(BlockGetter level, BlockPos feet) {
		if (!open(level, feet) || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) return false;
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				BlockPos beside = feet.offset(x, 0, z);
				BlockPos below = beside.below();
				if (hazard(level, beside) || hazard(level, below)) return false;
				if (open(level, beside) && open(level, below) && (open(level, below.below()) || hazard(level, below.below()))) return false;
			}
		}
		return true;
	}

	/** Whether an item at this place, or a little beside it, would fall into a hazard or out of the world. */
	static boolean overHazard(BlockGetter level, Vec3 place) {
		int feet = Mth.floor(place.y + 0.001);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (fallsIntoHazard(level, new BlockPos(Mth.floor(place.x + dx * EDGE), feet, Mth.floor(place.z + dz * EDGE)))) return true;
			}
		}
		return false;
	}

	private static boolean fallsIntoHazard(BlockGetter level, BlockPos from) {
		for (BlockPos pos = from; pos.getY() >= level.getMinBuildHeight(); pos = pos.below()) {
			if (hazard(level, pos)) return true;
			if (!open(level, pos)) return false;
		}
		return true;
	}

	/** This place, or when an item could fall from it into a hazard, the nearest safe block beside it. */
	static Vec3 safest(BlockGetter level, Vec3 place) {
		if (!overHazard(level, place)) return place;
		BlockPos feet = new BlockPos(place.x, place.y + 0.001, place.z);
		Vec3 best = place;
		double nearest = Double.MAX_VALUE;
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				BlockPos beside = feet.offset(x, 0, z);
				Vec3 middle = Vec3.atBottomCenterOf(beside);
				double distance = middle.distanceToSqr(place);
				if (distance < nearest && open(level, beside) && !open(level, beside.below()) && !overHazard(level, middle)) {
					nearest = distance;
					best = middle;
				}
			}
		}
		return best;
	}

	/**
	 * Where an item pushed this way comes to rest, by the item entity's own movement, or null when it would touch or lie
	 * beside a hazard on its way, slide along an edge above one, leave the world or not come to rest.
	 */
	static Vec3 landing(BlockGetter level, Vec3 from, Vec3 push) {
		double x = from.x;
		double y = from.y;
		double z = from.z;
		double vx = push.x;
		double vy = push.y;
		double vz = push.z;
		for (int i = 0; i < LONGEST_FALL; i++) {
			vy -= 0.04;
			double dy = slide(level, x, y, z, 0, vy, 0);
			boolean ground = vy < 0 && dy != vy;
			y += dy;
			if (dy != vy) vy = 0;
			double dx = slide(level, x, y, z, vx, 0, 0);
			x += dx;
			if (dx != vx) vx = 0;
			double dz = slide(level, x, y, z, 0, 0, vz);
			z += dz;
			if (dz != vz) vz = 0;
			if (y < level.getMinBuildHeight()) return null;
			if (touchesHazard(level, x, y, z, 0.25)) return null;
			if (ground && overHazard(level, new Vec3(x, y, z))) return null;
			double friction = 0.98;
			if (ground) friction *= level.getBlockState(new BlockPos(x, y - 1, z)).getBlock().getFriction();
			vx *= friction;
			vy *= 0.98;
			vz *= friction;
			if (ground && vx * vx + vz * vz < 1.0E-4) return touchesHazard(level, x, y, z, 0.6) ? null : new Vec3(x, y, z);
		}
		return null;
	}

	private static AABB box(double x, double y, double z) {
		return new AABB(x - HALF, y, z - HALF, x + HALF, y + HEIGHT, z + HALF);
	}

	private static boolean touchesHazard(BlockGetter level, double x, double y, double z, double margin) {
		AABB box = box(x, y, z).inflate(margin, 0.1, margin);
		for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
				Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
			if (hazard(level, pos)) return true;
		}
		return false;
	}

	/** How much of a move along one axis the blocks allow. */
	private static double slide(BlockGetter level, double x, double y, double z, double dx, double dy, double dz) {
		double move = dx + dy + dz;
		if (move == 0) return 0;
		Direction.Axis axis = dx != 0 ? Direction.Axis.X : dy != 0 ? Direction.Axis.Y : Direction.Axis.Z;
		AABB box = box(x, y, z);
		AABB way = box.expandTowards(dx, dy, dz);
		// fences and walls reach into the block above theirs
		for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(way.minX), Mth.floor(way.minY) - 1, Mth.floor(way.minZ),
				Mth.floor(way.maxX), Mth.floor(way.maxY), Mth.floor(way.maxZ))) {
			if (open(level, pos)) continue;
			move = level.getBlockState(pos).getCollisionShape(level, pos)
					.collide(axis, box.move(-pos.getX(), -pos.getY(), -pos.getZ()), move);
		}
		return Math.abs(move) < 1.0E-7 ? 0 : move;
	}
}
