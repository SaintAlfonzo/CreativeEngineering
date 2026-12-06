// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

/** How high snow piles up in a column: ordinary snowfall and storms ({@link SrmSnowfall}). */
public final class SnowHeights {

	private SnowHeights() {}

	/** {@code [snow] ownSnowfall}: the pack's snowfall tick replaces Snow! Real Magic's. */
	public static boolean ownSnowfall() {
		return !com.SaintAlfonzo.creativeelements.ElementsConfig.SPEC.isLoaded()
				|| com.SaintAlfonzo.creativeelements.ElementsConfig.SNOW.ownSnowfall.get();
	}

	/** Layers ordinary snowfall builds a column up to: one layer on bare ground (Snow! Real Magic's rule). */
	public static int natural(ServerLevel level, Holder<Biome> biome, BlockPos column) {
		return 1;
	}

	/** Layers a storm piles a column up to: one full block of layers (R5, R13). */
	public static int stormPeak(ServerLevel level, BlockPos column) {
		return 8;
	}
}
