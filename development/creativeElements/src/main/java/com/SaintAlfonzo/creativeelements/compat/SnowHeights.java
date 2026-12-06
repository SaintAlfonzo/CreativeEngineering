// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.compat;

import java.util.List;

import com.SaintAlfonzo.creativeelements.CreativeElements;
import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.SaintAlfonzo.creativeelements.surface.SnowPileMath;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * How high snow piles up in a column (plan_cold_sweat.md 6.2, rulings SN-5, SN-H10/11, SN-H20, EX-14;
 * {@code mod-integration #63}): ordinary snowfall builds a column up to its biome's <b>natural height</b>, storms on up
 * to the <b>storm peak</b> (32 layers, plus or minus 4). Both vary over the world in a smooth noise pattern
 * ({@link SnowPileMath#noise}). Biome ranges by Creative Calendar's season types ({@code creativecalendar:seasons/*}
 * biome tags, read by id so Calendar stays optional) and the tag {@code creativecompat:snow_height/frozen}.
 */
public final class SnowHeights {

	private SnowHeights() {}

	static final TagKey<Biome> FROZEN_HEIGHT = biomeTag(CreativeElements.NS, "snow_height/frozen");
	static final TagKey<Biome> SEASON_FROZEN = biomeTag("creativecalendar", "seasons/frozen");
	static final TagKey<Biome> SEASON_WINTER = biomeTag("creativecalendar", "seasons/permanent_winter");
	static final TagKey<Biome> SEASON_COLD = biomeTag("creativecalendar", "seasons/cold");

	private static final long NATURAL_SALT = 0x5E0F_A11L, STORM_SALT = 0x5702_3A3L;

	/** {@code [snow] ownSnowfall}: the pack's snowfall tick replaces Snow! Real Magic's. */
	public static boolean ownSnowfall() {
		return !ElementsConfig.SPEC.isLoaded() || ElementsConfig.SNOW.ownSnowfall.get();
	}

	/** Layers ordinary snowfall builds the column at {@code column} up to (its biome's range, varied by the noise). */
	public static int natural(ServerLevel level, Holder<Biome> biome, BlockPos column) {
		int[] r = range(biome);
		return SnowPileMath.natural(r[0], r[1], noise(level, column, NATURAL_SALT));
	}

	/** Layers a storm piles the column at {@code column} up to; never under its natural height. */
	public static int stormPeak(ServerLevel level, BlockPos column) {
		int peak = 32, spread = 4;
		if (ElementsConfig.SPEC.isLoaded()) {
			peak = ElementsConfig.SNOW.stormPeak.get();
			spread = ElementsConfig.SNOW.stormNoise.get();
		}
		int storm = SnowPileMath.stormPeak(peak, spread, noise(level, column, STORM_SALT));
		return Math.max(storm, natural(level, level.getBiome(column), column));
	}

	/** {@code [lowest, highest]} natural layers for a biome. */
	static int[] range(Holder<Biome> biome) {
		boolean loaded = ElementsConfig.SPEC.isLoaded();
		if (biome.is(FROZEN_HEIGHT)) return loaded ? pair(ElementsConfig.SNOW.naturalFrozen.get(), 12, 18) : new int[]{12, 18};
		if (biome.is(SEASON_FROZEN) || biome.is(SEASON_WINTER)) {
			return loaded ? pair(ElementsConfig.SNOW.naturalCold.get(), 6, 10) : new int[]{6, 10};
		}
		if (biome.is(SEASON_COLD)) return loaded ? pair(ElementsConfig.SNOW.naturalHalfYear.get(), 3, 6) : new int[]{3, 6};
		return loaded ? pair(ElementsConfig.SNOW.naturalWinterOnly.get(), 1, 3) : new int[]{1, 3};
	}

	private static int[] pair(List<? extends Integer> v, int lo, int hi) {
		if (v == null || v.size() < 2) return new int[]{lo, hi};
		return new int[]{v.get(0), v.get(1)};
	}

	private static double noise(ServerLevel level, BlockPos column, long salt) {
		int scale = ElementsConfig.SPEC.isLoaded() ? ElementsConfig.SNOW.noiseScale.get() : 16;
		return SnowPileMath.noise(level.getSeed() ^ salt, column.getX(), column.getZ(), scale);
	}

	private static TagKey<Biome> biomeTag(String ns, String path) {
		return TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(ns, path));
	}
}
