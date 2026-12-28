// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Keeps the stage and wax when Create swaps one pipe block for another (P5, B4): fluid pipe, glass pipe and encased
 * pipe are rebuilt from a default state on wrenching and encasing. Create brackets each of those swaps with
 * FluidTransportBehaviour.cacheFlows (old block still there) and loadFlows (new block placed) on the same thread;
 * FluidTransportBehaviourMixin calls {@link #remember} and {@link #restore} there. Server side only.
 */
public final class ConversionStage {
	private static final ThreadLocal<Pending> PENDING = new ThreadLocal<>();

	private ConversionStage() {
	}

	public static void remember(Level level, BlockPos pos) {
		PENDING.remove();
		if (level.isClientSide) return;
		BlockState state = level.getBlockState(pos);
		if (!OxidationProperties.isOxidizable(state)) return;
		OxidationItemData.StoredState stored = new OxidationItemData.StoredState(
				state.getValue(OxidationProperties.STAGE), state.getValue(OxidationProperties.WAXED));
		if (!stored.isPlain()) PENDING.set(new Pending(level.dimension(), pos.immutable(), stored));
	}

	public static void restore(Level level, BlockPos pos) {
		if (level.isClientSide) return;
		Pending pending = PENDING.get();
		PENDING.remove();
		if (pending != null && pending.matches(level.dimension(), pos)) OxidationManager.restorePlaced(level, pos, pending.stored());
	}

	record Pending(ResourceKey<Level> dimension, BlockPos pos, OxidationItemData.StoredState stored) {
		boolean matches(ResourceKey<Level> otherDimension, BlockPos otherPos) {
			return dimension == otherDimension && pos.equals(otherPos);
		}
	}
}
