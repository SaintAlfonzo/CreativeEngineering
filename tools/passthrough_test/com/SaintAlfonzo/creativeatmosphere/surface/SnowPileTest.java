// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import static com.SaintAlfonzo.creativeatmosphere.surface.PassThroughTest.check;
import static com.SaintAlfonzo.creativeatmosphere.surface.PassThroughTest.near;

import com.SaintAlfonzo.creativeatmosphere.surface.PassThroughTest.World;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Deep snow (plan_cold_sweat.md 6.1 and 6.2; rows blockrunner #24, #26, #27, #28, mod-integration #63): the depth table,
 * stand height and sink, walk steps, fall damage, half block steps, collision box heights, powder snow speed, natural
 * height and storm peak noise, and pile measuring on a block stub. Plain checks, no test ids.
 */
final class SnowPileTest {

	private SnowPileTest() {}

	static void run() {
		// 6.1 table: pile layers -> stand height, depth, walk
		int[][] table = {{1, 0, 0}, {2, 1, 1}, {3, 1, 1}, {4, 2, 2}, {5, 2, 2}, {6, 3, 3}, {7, 3, 3}, {8, 4, 4},
				{16, 8, 8}, {24, 12, 12}, {32, 16, 16}, {40, 20, 16}, {48, 24, 16}, {56, 32, 16}, {64, 40, 16}};
		boolean ok = true;
		for (int[] r : table) {
			ok &= SnowPileMath.standLayers(r[0]) == r[1] && SnowPileMath.depth(r[0]) == r[2];
		}
		check("deep snow: 6.1 table: stand height and depth for 1 to 64 layers", ok);
		check("deep snow: walk 1.00 / 0.95 / 0.91 / 0.86 / 0.81 / 0.63 / 0.44 / 0.25 at depth 0 1 2 3 4 8 12 16, capped",
				near(SnowPileMath.walk(0), 1.0) && Math.abs(SnowPileMath.walk(1) - 0.953) < 0.001
						&& Math.abs(SnowPileMath.walk(2) - 0.906) < 0.001 && Math.abs(SnowPileMath.walk(3) - 0.859) < 0.001
						&& Math.abs(SnowPileMath.walk(4) - 0.8125) < 0.001 && near(SnowPileMath.walk(8), 0.625)
						&& near(SnowPileMath.walk(12), 0.4375) && near(SnowPileMath.walk(16), 0.25)
						&& near(SnowPileMath.walk(40), 0.25));
		check("deep snow: sink never over 3 blocks (24 layers); fall floor 3 blocks under the top, never under 1 block above the base (CS-109)",
				SnowPileMath.sinkLayers(48) == 24 && SnowPileMath.sinkLayers(64) == 24 && SnowPileMath.sinkLayers(8) == 4
						&& SnowPileMath.floorLayers(8, 10) == 8 && SnowPileMath.floorLayers(4, 10) == 4
						&& SnowPileMath.floorLayers(16, 10) == 8 && SnowPileMath.floorLayers(32, 10) == 8
						&& SnowPileMath.floorLayers(64, 10) == 40);
		check("storm melt (CS-42): every excess gone within the day, deeper excess in bigger steps",
				SnowPileMath.meltSteps(64, 0, 24000, 750) == 2 && SnowPileMath.meltSteps(5, 0, 24000, 750) == 1
						&& SnowPileMath.meltSteps(0, 0, 24000, 750) == 0 && SnowPileMath.meltSteps(10, 23500, 24000, 750) == 10
						&& SnowPileMath.meltSteps(10, 30000, 24000, 750) == 10 && meltDays(200) && meltDays(33) && meltDays(1));
		check("deep snow: each full 64 blocks of drop sinks 1 block more, down to 1 block above the base (CS-109)",
				SnowPileMath.floorLayers(64, 63.9) == 40 && SnowPileMath.floorLayers(64, 64) == 32
						&& SnowPileMath.floorLayers(64, 130) == 24 && SnowPileMath.floorLayers(40, 200) == 8);
		check("deep snow: fall damage: full at no sink, half at 0.5 blocks, none from 1 block (SN-H4)",
				near(SnowPileMath.fallFactor(0.0), 1.0) && near(SnowPileMath.fallFactor(0.5), 0.5)
						&& near(SnowPileMath.fallFactor(1.0), 0.0) && near(SnowPileMath.fallFactor(2.5), 0.0));
		check("deep snow: warm boots: world half blocks below the feet; depth by distance under the top",
				near(SnowPileMath.halfStepBelow(64.74), 64.5) && near(SnowPileMath.halfStepBelow(64.5), 64.5)
						&& near(SnowPileMath.halfStepBelow(64.49), 64.0) && SnowPileMath.depthUnder(0.0) == 0
						&& SnowPileMath.depthUnder(0.5) == 4 && SnowPileMath.depthUnder(1.0) == 8 && SnowPileMath.depthUnder(3.0) == 16);
		check("deep snow: cell boxes: none under the cell, partial inside, full over it",
				near(SnowPileMath.cellTop(64, 63.9), 0.0) && near(SnowPileMath.cellTop(64, 64.5), 0.5)
						&& near(SnowPileMath.cellTop(64, 66.0), 1.0));
		double k = SnowPileMath.powderStuck(0.25);
		check("deep snow: powder snow 0.25x of ground walking: stuck factor about 0.55 (vanilla 0.9 gave about 0.41x)",
				Math.abs(k - 0.5507) < 0.001 && Math.abs(0.9 * (1.0 - SnowPileMath.GROUND_INERTIA) - 0.4086) < 0.001);
		check("deep snow: climb: warm boots at powder snow's fall rate 0.1176, bare at half",
				near(SnowPileMath.POWDER_RATE, 0.1176) && near(SnowPileMath.BARE_CLIMB, 0.0588));

		// natural height and storm peak (SN-H10/11, SN-H20, EX-14)
		boolean inRange = true, smooth = true;
		double lo = 1, hi = 0;
		for (int x = -200; x <= 200; x += 7) {
			for (int z = -200; z <= 200; z += 11) {
				double n = SnowPileMath.noise(42L, x, z, 16);
				inRange &= n >= 0.0 && n <= 1.0;
				lo = Math.min(lo, n);
				hi = Math.max(hi, n);
				smooth &= Math.abs(n - SnowPileMath.noise(42L, x + 1, z, 16)) < 0.25;
			}
		}
		check("deep snow: noise in [0, 1], spread out, neighbors close, same seed same value",
				inRange && smooth && lo < 0.2 && hi > 0.8
						&& SnowPileMath.noise(7L, 10, 20, 16) == SnowPileMath.noise(7L, 10, 20, 16));
		check("deep snow: natural height in its range: 12-18 at the ends, 1-3 middle",
				SnowPileMath.natural(12, 18, 0.0) == 12 && SnowPileMath.natural(12, 18, 1.0) == 18
						&& SnowPileMath.natural(1, 3, 0.5) == 2);
		check("deep snow: storm peak 32 +/- 4 (EX-14)", SnowPileMath.stormPeak(32, 4, 0.0) == 28
				&& SnowPileMath.stormPeak(32, 4, 1.0) == 36 && SnowPileMath.stormPeak(32, 4, 0.5) == 32);

		// piles on a block stub: an 8-layer cell, a full cell above, 3 layers on top; a snow block base
		BlockState l8 = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 8);
		BlockState l3 = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 3);
		World w = new World().put(0, 63, 0, Blocks.SNOW_BLOCK.defaultBlockState()).put(0, 64, 0, l8).put(0, 65, 0, l8)
				.put(0, 66, 0, l3);
		SnowPiles.Pile p = SnowPiles.at(w, new BlockPos(0, 65, 0));
		check("deep snow: pile of 19 layers from any cell: base 64 (snow block is the base), top 66.375, stand 65.125, depth 9",
				p != null && p.baseY() == 64 && p.layers() == 19 && near(p.top(), 66.375) && near(p.stand(), 65.125)
						&& p.depth() == 9 && SnowPiles.at(w, new BlockPos(0, 63, 0)) == null
						&& SnowPiles.layersOn(w, new BlockPos(0, 63, 0)) == 19
						&& new BlockPos(0, 66, 0).equals(SnowPiles.topCell(w, new BlockPos(0, 63, 0))));
	}

	/** A column of {@code excess} storm layers, melted pass by pass, is gone before 24000 ticks. */
	static boolean meltDays(int excess) {
		int left = excess;
		for (long t = 0; t < 24000 && left > 0; t += 750) left -= SnowPileMath.meltSteps(left, t, 24000, 750);
		return left == 0;
	}
}
