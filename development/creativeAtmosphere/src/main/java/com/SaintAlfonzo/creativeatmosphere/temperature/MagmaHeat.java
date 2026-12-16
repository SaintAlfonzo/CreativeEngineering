// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Magma and heated floors, game side (CA-2; rows temperature #120, #134, #146, #158, #159; rules in {@link HeatRules}).
 * Touching magma makes the surroundings burning (hot while sneaking), the air up to {@code magmaReach} blocks from it hot
 * to warm; standing on a running heat source of 75 or more (a lit campfire, furnace, fueled Blaze Burner) makes them at
 * least that source's own temperature. A floor over magma is hot, warm or comfortable with 0, 1 or 2 blocks between:
 * players and mobs on it are at least that warm, it takes no snow ({@code Melting.magmaBlocksFreezing}) and grass on a
 * hot or warm one dies. Magma and hot floors dry players and mobs at once. Nothing is stored; the chunk sections in
 * reach are checked by palette first, so a place without magma costs a few lookups.
 */
public final class MagmaHeat {

	private MagmaHeat() {}

	/** What someone feels: {@code touch} under or beside them, {@code near} the air and the floor (NaN: nothing). */
	public record Feel(double touch, double near, boolean dries) {
		static final Feel NONE = new Feel(Double.NaN, Double.NaN, false);
	}

	/** Reads the blocks around {@code e}; in water only contact counts (heated water has its own rule, CS-74). */
	public static Feel feel(LivingEntity e, boolean water, TempParams p, HeatParams h) {
		Level level = e.level;
		if (!BlockHeat.sourcesOn()) return Feel.NONE;
		BlockPos feet = e.blockPosition();
		double touch = on(e, h);
		if (!WaterTemp.near(level, feet, MagmaHeat::magma)) return Double.isNaN(touch) ? Feel.NONE : new Feel(touch, Double.NaN, false);
		boolean contact = touches(e);
		if (contact) touch = HeatRules.atLeast(Double.isNaN(touch) ? 0 : touch, HeatRules.magmaTouch(e.isShiftKeyDown(), p));
		if (water) return new Feel(touch, Double.NaN, false);
		WaterTemp.LevelGrid g = new WaterTemp.LevelGrid(level);
		double near = HeatRules.magmaAir(HeatRules.magmaSteps(g, feet.getX(), feet.getY(), feet.getZ(), h.magmaReach), p, h);
		int gap = floor(g, level, feet, h);
		double floor = HeatRules.floorTemp(gap, p);
		if (!Double.isNaN(floor)) near = Double.isNaN(near) ? floor : Math.max(near, floor);
		return new Feel(touch, near, contact || gap == 0);
	}

	/** A client's own check for a dripping mob: on magma or a floor lying on it. */
	public static boolean driesClient(LivingEntity e) {
		BlockPos under = e.blockPosition().below();
		return magma(e.level.getBlockState(under))
				|| magma(e.level.getBlockState(under.below())) && e.level.getBlockState(under).isCollisionShapeFullBlock(e.level, under);
	}

	static boolean magma(BlockState s) {
		return s.is(Blocks.MAGMA_BLOCK);
	}

	/** Any magma block touching the entity's box, the block under its feet included. */
	private static boolean touches(LivingEntity e) {
		AABB box = e.getBoundingBox().inflate(0.02);
		for (BlockPos p : BlockPos.betweenClosed(new BlockPos(box.minX, box.minY, box.minZ), new BlockPos(box.maxX, box.maxY, box.maxZ))) {
			if (e.level.isLoaded(p) && magma(e.level.getBlockState(p))) return true;
		}
		return false;
	}

	/** Standing on a running source of at least hot (row temperature #146): its own temperature, else NaN. Magma has its own rule. */
	private static double on(LivingEntity e, HeatParams h) {
		if (!e.isOnGround()) return Double.NaN;
		BlockPos under = e.getOnPos();
		if (!e.level.isLoaded(under)) return Double.NaN;
		BlockState s = e.level.getBlockState(under);
		if (s.isAir() || magma(s)) return Double.NaN;
		double t = BlockHeat.sourceTemp(s, h);
		return t >= WorldTemperature.params().edges[4] ? t : Double.NaN;
	}

	/** Blocks between the magma and the floor under {@code feet} (-1: no heated floor); carpets and slabs do not count. */
	private static int floor(WaterTemp.LevelGrid g, Level level, BlockPos feet, HeatParams h) {
		int y = g.solid(feet.getX(), feet.getY(), feet.getZ()) ? feet.getY() : feet.getY() - 1;
		return HeatRules.floorGap(g, feet.getX(), y, feet.getZ(), h.floorBlocks);
	}

	/** The heated floor step of the block at {@code floor} itself, or -1. */
	public static int floorGap(Level level, BlockPos floor) {
		HeatParams h = BlockHeat.heat();
		if (h.floorBlocks < 0 || !BlockHeat.sourcesOn()) return -1;
		// the block right below first: most places end there
		for (int k = 1; k <= h.floorBlocks + 1; k++) {
			BlockState s = level.getBlockState(floor.below(k));
			if (magma(s)) return HeatRules.floorGap(new WaterTemp.LevelGrid(level), floor.getX(), floor.getY(), floor.getZ(), h.floorBlocks);
			if (!s.isCollisionShapeFullBlock(level, floor.below(k))) return -1;
		}
		return -1;
	}

	/** Grass over magma dies (row temperature #158): a random tick of grass or mycelium on a hot or warm floor turns it to dirt. */
	public static boolean grassDies(BlockState state, ServerLevel level, BlockPos pos) {
		if (!(state.getBlock() instanceof SpreadingSnowyDirtBlock)) return false;
		int gap = floorGap(level, pos);
		if (gap < 0 || gap > 1) return false;
		level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
		return true;
	}

	/** A Bloviator's blast hits a player this tick (row temperature #143, mixin CloudstorageBloviatorMixin). */
	public static void blast(net.minecraft.world.entity.player.Player player) {
		if (!WorldTemperature.enabled() || player.isCreative() || player.isSpectator()) return;
		TempParams p = WorldTemperature.params();
		double body = BodyTemperature.get(player);
		// a full Felsic set keeps its floor (row temperature #90)
		BodyTemperature.set(player, ClothingRules.felsicFloor(HeatRules.blast(body, p), Clothing.felsicShare(player, p), p));
	}
}
