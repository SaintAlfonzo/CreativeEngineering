// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMath;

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
 * ({@link SnowPileMath#noise}). Biome ranges by Creative Atmosphere's season types ({@code creativeatmosphere:seasons/*}
 * biome tags, read by id so Calendar stays optional) and the tag {@code creativeatmosphere:snow_height/frozen}.
 */
public final class SnowHeights {

	private SnowHeights() {}

	static final TagKey<Biome> FROZEN_HEIGHT = biomeTag(CreativeAtmosphere.MOD_ID, "snow_height/frozen");
	static final TagKey<Biome> SEASON_FROZEN = biomeTag("creativeatmosphere", "seasons/frozen");
	static final TagKey<Biome> SEASON_WINTER = biomeTag("creativeatmosphere", "seasons/permanent_winter");
	static final TagKey<Biome> SEASON_COLD = biomeTag("creativeatmosphere", "seasons/cold");

	private static final long NATURAL_SALT = 0x5E0F_A11L, STORM_SALT = 0x5702_3A3L;

	/** {@code [snow] ownSnowfall}: the pack's snowfall tick replaces Snow! Real Magic's. */
	public static boolean ownSnowfall() {
		return !AtmosphereConfig.SPEC.isLoaded() || AtmosphereConfig.SNOW.ownSnowfall.get();
	}

	/** Layers ordinary snowfall builds the column at {@code column} up to (its biome's range, varied by the noise). */
	public static int natural(ServerLevel level, Holder<Biome> biome, BlockPos column) {
		int[] r = range(biome);
		return SnowPileMath.natural(r[0], r[1], noise(level, column, NATURAL_SALT));
	}

	/** Layers a storm piles the column at {@code column} up to; never under its natural height. */
	public static int stormPeak(ServerLevel level, BlockPos column) {
		int peak = 32, spread = 4;
		if (AtmosphereConfig.SPEC.isLoaded()) {
			peak = AtmosphereConfig.SNOW.stormPeak.get();
			spread = AtmosphereConfig.SNOW.stormNoise.get();
		}
		int storm = SnowPileMath.stormPeak(peak, spread, noise(level, column, STORM_SALT));
		return Math.max(storm, natural(level, level.getBiome(column), column));
	}

	/** {@code [lowest, highest]} natural layers for a biome. */
	static int[] range(Holder<Biome> biome) {
		boolean loaded = AtmosphereConfig.SPEC.isLoaded();
		if (biome.is(FROZEN_HEIGHT)) return loaded ? pair(AtmosphereConfig.SNOW.naturalFrozen.get(), 12, 18) : new int[]{12, 18};
		if (biome.is(SEASON_FROZEN) || biome.is(SEASON_WINTER)) {
			return loaded ? pair(AtmosphereConfig.SNOW.naturalCold.get(), 6, 10) : new int[]{6, 10};
		}
		if (biome.is(SEASON_COLD)) return loaded ? pair(AtmosphereConfig.SNOW.naturalHalfYear.get(), 3, 6) : new int[]{3, 6};
		return loaded ? pair(AtmosphereConfig.SNOW.naturalWinterOnly.get(), 1, 3) : new int[]{1, 3};
	}

	private static int[] pair(List<? extends Integer> v, int lo, int hi) {
		if (v == null || v.size() < 2) return new int[]{lo, hi};
		return new int[]{v.get(0), v.get(1)};
	}

	private static double noise(ServerLevel level, BlockPos column, long salt) {
		int scale = AtmosphereConfig.SPEC.isLoaded() ? AtmosphereConfig.SNOW.noiseScale.get() : 16;
		return SnowPileMath.noise(level.getSeed() ^ salt, column.getX(), column.getZ(), scale);
	}

	private static TagKey<Biome> biomeTag(String ns, String path) {
		return TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(ns, path));
	}
}
