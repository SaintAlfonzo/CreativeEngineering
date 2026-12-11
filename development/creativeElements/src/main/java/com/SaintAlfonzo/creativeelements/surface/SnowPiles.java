// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.surface;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeelements.compat.SnowRealMagic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Snow piles in the world (plan_cold_sweat.md 6.1 and 6.2, ruling SN-H1): the unbroken column of snow layer cells
 * ({@code minecraft:snow} and Snow! Real Magic's snowy plant) above a base block; a snow block or any other block is the
 * base. Numbers from {@link SnowPileMath}.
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

	/** The pile holding the cell at {@code pos}, or null when that cell is not snow. */
	@Nullable
	public static Pile at(BlockGetter level, BlockPos pos) {
		BlockState here = level.getBlockState(pos);
		if (!isCell(here)) return null;
		BlockPos.MutableBlockPos m = pos.mutable();
		int base = pos.getY();
		for (int i = 0; i < MAX_CELLS; i++) {
			if (!isCell(level.getBlockState(m.set(pos.getX(), base - 1, pos.getZ())))) break;
			base--;
		}
		int layers = 0;
		int y = base;
		for (int i = 0; i < MAX_CELLS * 2; i++, y++) {
			BlockState s = y == pos.getY() ? here : level.getBlockState(m.set(pos.getX(), y, pos.getZ()));
			if (!isCell(s)) break;
			layers += s.getValue(SnowLayerBlock.LAYERS);
		}
		return new Pile(base, layers);
	}

	/** Layers of the pile resting on the block at {@code ground} (0 when no snow lies on it). */
	public static int layersOn(BlockGetter level, BlockPos ground) {
		Pile p = at(level, ground.above());
		return p == null ? 0 : p.layers();
	}

	/** The highest snow cell of the pile resting on {@code ground}, or null when none. */
	@Nullable
	public static BlockPos topCell(BlockGetter level, BlockPos ground) {
		BlockPos.MutableBlockPos m = ground.mutable();
		BlockPos top = null;
		for (int i = 0; i < MAX_CELLS * 2; i++) {
			m.move(0, 1, 0);
			if (!isCell(level.getBlockState(m))) break;
			top = m.immutable();
		}
		return top;
	}
}
