// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Headless checks of where cats may push or carry an item (mob-and-block-tweaks #9, #10), run by tools/test_pets.sh. */
public class ItemSpotsTest {

	private static int fails, checks;

	private static void check(String what, boolean ok) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	/** A 5 x 5 platform, its top at y 6, over a floor whose top is at y 0. */
	private static final class World implements BlockGetter {
		final Map<BlockPos, BlockState> blocks = new HashMap<>();

		World floor(Block block) {
			return fill(-20, -1, -20, 20, -1, 20, block);
		}

		World platform() {
			return fill(-2, 0, -2, 2, 5, 2, Blocks.STONE);
		}

		World fill(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
			for (BlockPos pos : BlockPos.betweenClosed(x1, y1, z1, x2, y2, z2)) blocks.put(pos.immutable(), block.defaultBlockState());
			return this;
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			return blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
		}

		@Override
		public FluidState getFluidState(BlockPos pos) {
			return getBlockState(pos).getFluidState();
		}

		@Override
		public BlockEntity getBlockEntity(BlockPos pos) {
			return null;
		}

		@Override
		public int getHeight() {
			return 384;
		}

		@Override
		public int getMinBuildHeight() {
			return -64;
		}
	}

	private static Vec3 push(Direction side) {
		return new Vec3(side.getStepX() * 0.3, 0.2, side.getStepZ() * 0.3);
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Vec3 edge = new Vec3(2.5, 6, 0.5);
		BlockPos edgeBlock = new BlockPos(2, 6, 0);

		World tower = new World().floor(Blocks.STONE).platform();
		check("ledge on the open side", ItemSpots.ledge(tower, edgeBlock, Direction.EAST));
		check("no ledge toward the middle", !ItemSpots.ledge(tower, edgeBlock, Direction.WEST));
		Vec3 foot = ItemSpots.landing(tower, edge, push(Direction.EAST));
		check("pushed off the ledge it lies on the floor: " + foot, foot != null && Math.abs(foot.y) < 0.01 && foot.x > 3 && foot.x < 10);
		Vec3 inward = ItemSpots.landing(tower, edge, push(Direction.WEST));
		check("pushed inward it stays up: " + inward, inward != null && Math.abs(inward.y - 6) < 0.01 && inward.x < 1.5);
		Vec3 wall = ItemSpots.landing(new World().floor(Blocks.STONE).fill(2, 0, -5, 2, 3, 5, Blocks.STONE), new Vec3(0.5, 0, 0.5), push(Direction.EAST));
		check("a wall stops it: " + wall, wall != null && wall.x <= 1.876 && wall.x > 1.5);

		for (Block block : new Block[] {Blocks.LAVA, Blocks.WATER}) {
			World pool = new World().floor(block).fill(-20, -2, -20, 20, -2, 20, Blocks.STONE).platform();
			check("not off into " + block, ItemSpots.landing(pool, edge, push(Direction.EAST)) == null);
			check("inward above " + block + " is fine", ItemSpots.landing(pool, edge, push(Direction.WEST)) != null);
		}
		check("not into the void", ItemSpots.landing(new World().platform(), edge, push(Direction.EAST)) == null);

		// an item at rest past the edge, held by a sliver of its box (r1220c SQ-PET-66): the platform ends at x 3
		for (int deep : new int[] {3, 10}) {
			World high = new World().fill(-20, 5 - deep, -20, 20, 5 - deep, 20, Blocks.LAVA)
					.fill(-20, 4 - deep, -20, 20, 4 - deep, 20, Blocks.STONE).fill(-2, 5, -2, 2, 5, 2, Blocks.STONE);
			String lava = " with lava " + deep + " below";
			check("over the edge" + lava, ItemSpots.overHazard(high, new Vec3(3.088, 6, 0.5)));
			check("near the edge" + lava, ItemSpots.overHazard(high, new Vec3(2.7, 6, 0.5)));
			check("a block's middle is safe" + lava, !ItemSpots.overHazard(high, new Vec3(2.5, 6, 0.5)));
			int refused = 0;
			boolean clear = true;
			for (double x = -1.5; x <= 2.5; x += 0.01) {
				Vec3 rest = ItemSpots.landing(high, new Vec3(x, 6, 0.5), push(Direction.EAST));
				if (rest == null) refused++;
				else clear &= rest.y == 6 && rest.x <= 2.66;
			}
			check("no push ends within 0.35 of the edge" + lava + " (" + refused + " refused)", clear && refused > 0 && refused < 401);
			check("no place at the edge" + lava, !ItemSpots.restingPlace(high, edgeBlock));
			check("set down on the block, not past it" + lava,
					ItemSpots.safest(high, new Vec3(3.088, 6, 0.5)).equals(new Vec3(2.5, 6, 0.5)));
			check("a safe place stays" + lava, ItemSpots.safest(high, new Vec3(0.8, 6, 0.8)).equals(new Vec3(0.8, 6, 0.8)));
		}
		check("the edge above the void counts", ItemSpots.overHazard(new World().platform(), new Vec3(3.088, 6, 0.5)));
		check("the edge above safe ground does not", !ItemSpots.overHazard(tower, new Vec3(3.088, 6, 0.5)));
		boolean all = true;
		for (double x = -1.5; x <= 2.9; x += 0.01) all &= ItemSpots.landing(tower, new Vec3(x, 6, 0.5), push(Direction.EAST)) != null;
		check("above safe ground every push is allowed", all);

		Vec3 start = new Vec3(0.5, 0, 0.5);
		for (Block block : new Block[] {Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.CACTUS, Blocks.CAMPFIRE, Blocks.NETHER_PORTAL, Blocks.LAVA_CAULDRON}) {
			World row = new World().floor(Blocks.STONE).fill(4, 0, -3, 4, 0, 3, block);
			check("not against " + block, ItemSpots.landing(row, start, push(Direction.EAST)) == null);
			check("away from " + block, ItemSpots.landing(row, start, push(Direction.WEST)) != null);
			check("no place beside " + block, !ItemSpots.restingPlace(row, new BlockPos(3, 0, 0)));
			check("a place away from " + block, ItemSpots.restingPlace(row, new BlockPos(0, 0, 0)));
		}

		check("place on the platform's middle", ItemSpots.restingPlace(tower, new BlockPos(0, 6, 0)));
		check("no place at its edge", !ItemSpots.restingPlace(tower, edgeBlock));
		check("no place in the air", !ItemSpots.restingPlace(tower, new BlockPos(0, 8, 0)));
		check("no place inside a block", !ItemSpots.restingPlace(tower, new BlockPos(0, 5, 0)));
		World step = new World().floor(Blocks.STONE).fill(0, 0, -20, 20, 0, 20, Blocks.STONE);
		check("a step of one block is no drop", ItemSpots.restingPlace(step, new BlockPos(0, 1, 0)));
		check("lava one step down is too near",
				!ItemSpots.restingPlace(step.fill(-1, -1, 0, -1, -1, 0, Blocks.LAVA), new BlockPos(0, 1, 0)));
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
