// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.compat.SnowRealMagic;
import com.SaintAlfonzo.creativeatmosphere.compat.SrmHeldSnow;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Snow piles in the world (plan_cold_sweat.md 6.1 and 6.2, ruling SN-H1): the unbroken column of snow layer cells
 * ({@code minecraft:snow} and Snow! Real Magic's snowy plant) above a base block; a snow block or any other block is the
 * base. Snow! Real Magic's snow-holding fences, gates, walls, slabs and stairs count as cells with their layers
 * (CS-39, {@code mod-integration #163}). Numbers from {@link SnowPileMath}.
 */
public final class SnowPiles {

	private SnowPiles() {}

	/** Most cells looked at up or down from a cell (a pile taller than this counts as this tall). */
	static final int MAX_CELLS = 16;

	/**
	 * One pile.
	 *
	 * @param baseY  block Y of the lowest snow cell (the pile's base is the block under it)
	 * @param layers snow layers in the whole column
	 */
	public record Pile(int baseY, int layers) {
		/** Absolute Y of the pile's top. */
		public double top() {
			return baseY + layers / (double) SnowPileMath.LAYERS_PER_BLOCK;
		}

		/** Absolute Y a player without warm boots stands at. */
		public double stand() {
			return baseY + SnowPileMath.standLayers(layers) / (double) SnowPileMath.LAYERS_PER_BLOCK;
		}

		/** Absolute Y a fall of {@code drop} blocks into the pile stops at, at the lowest (CS-109). */
		public double floor(double drop) {
			return baseY + SnowPileMath.floorLayers(layers, drop) / (double) SnowPileMath.LAYERS_PER_BLOCK;
		}

		public int depth() {
			return SnowPileMath.depth(layers);
		}
	}

	/** A cell of a pile: a snow layer that is vanilla snow or Snow! Real Magic's snowy plant (not salt layers). */
	public static boolean isCell(BlockState state) {
		return state.getBlock() instanceof SnowLayerBlock && state.hasProperty(SnowLayerBlock.LAYERS)
				&& !SnowRealMagic.notSnowLayer(state);
	}

	/**
	 * A cell's layers counted from its floor, or -1 when the block is no cell: a snow layer, or a Snow! Real Magic
	 * snow-holding fence, gate, wall, slab or stairs with snow in it (CS-39, {@link SrmHeldSnow#pileLayers}).
	 */
	public static int cellLayers(BlockGetter level, BlockPos pos, BlockState state) {
		if (isCell(state)) return state.getValue(SnowLayerBlock.LAYERS);
		int held = SrmHeldSnow.pileLayers(level, pos, state);
		return held > 0 ? held : -1;
	}

	/** {@link #isCell(BlockState)}, or a snow-holding block with snow in it (CS-39). */
	public static boolean isCell(BlockGetter level, BlockPos pos, BlockState state) {
		return cellLayers(level, pos, state) >= 0;
	}

	/**
	 * The pile holding the snow layer cell at {@code pos}, or null when that cell is not a snow layer. Snow-holding
	 * blocks in the column count with their layers; one queried itself gives null (its snow stays solid, CS-161).
	 */
	@Nullable
	public static Pile at(BlockGetter level, BlockPos pos) {
		BlockState here = level.getBlockState(pos);
		if (!isCell(here)) return null;
		return column(level, pos, here);
	}

	/** The column of cells through the cell at {@code pos} ({@code here} its state). */
	static Pile column(BlockGetter level, BlockPos pos, BlockState here) {
		BlockPos.MutableBlockPos m = pos.mutable();
		int base = pos.getY();
		for (int i = 0; i < MAX_CELLS; i++) {
			m.set(pos.getX(), base - 1, pos.getZ());
			if (cellLayers(level, m, level.getBlockState(m)) < 0) break;
			base--;
		}
		int layers = 0;
		int y = base;
		for (int i = 0; i < MAX_CELLS * 2; i++, y++) {
			m.set(pos.getX(), y, pos.getZ());
			int n = cellLayers(level, m, y == pos.getY() ? here : level.getBlockState(m));
			if (n < 0) break;
			layers += n;
		}
		return new Pile(base, layers);
	}

	/** Layers of the pile resting on the block at {@code ground} (0 when no snow lies on it). */
	public static int layersOn(BlockGetter level, BlockPos ground) {
		BlockPos cell = ground.above();
		BlockState s = level.getBlockState(cell);
		if (cellLayers(level, cell, s) < 0) return 0;
		return column(level, cell, s).layers();
	}

	/** The highest snow cell of the pile resting on {@code ground}, or null when none. */
	@Nullable
	public static BlockPos topCell(BlockGetter level, BlockPos ground) {
		BlockPos.MutableBlockPos m = ground.mutable();
		BlockPos top = null;
		for (int i = 0; i < MAX_CELLS * 2; i++) {
			m.move(0, 1, 0);
			if (!isCell(level, m, level.getBlockState(m))) break;
			top = m.immutable();
		}
		return top;
	}
}
