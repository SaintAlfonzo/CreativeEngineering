// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.seasons;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import sereneseasons.api.season.ISeasonColorProvider;
import sereneseasons.config.BiomeConfig;
import sereneseasons.handler.season.SeasonHandler;
import sereneseasons.season.SeasonTime;
import sereneseasons.util.SeasonColorUtil;

import java.util.Optional;

/**
 * Grass and foliage of rivers and beaches take the season tint of the land they adapt to at that place
 * ({@link SeasonTypes#resolve}; row {@code seasons #3}): none beside a desert or frozen land, the tropical one beside a
 * jungle. Serene Seasons replaces the two {@code BiomeColors} resolvers at client setup with ones that see only the
 * biome; {@code mixin/SeasonTintMixin} wraps those before any level (and any color cache keyed by them) exists. Runs on
 * the chunk building threads.
 */
public final class SeasonTint {

	private SeasonTint() {}

	public interface Tint {
		int apply(ISeasonColorProvider provider, Holder<Biome> biome, int color);
	}

	/** {@code seasonal}: Serene Seasons' resolver; {@code plain}: the one it replaced. */
	public static ColorResolver wrap(ColorResolver seasonal, ColorResolver plain, Tint tint) {
		return (biome, x, z) -> {
			try {
				Level level = Minecraft.getInstance().level;
				if (level != null) {
					Optional<Holder<Biome>> river = SeasonTypes.ADAPTIVE_CACHE.computeIfAbsent(biome, b -> adaptive(level, b));
					if (river.isPresent()) {
						Holder<Biome> land = SeasonTypes.resolve(level, river.get(), new BlockPos(x, level.getSeaLevel(), z));
						if (land != river.get()) {
							SeasonTime now = SeasonHandler.getClientSeasonTime();
							return tint.apply(BiomeConfig.usesTropicalSeasons(land) ? now.getTropicalSeason() : now.getSubSeason(),
									land, plain.getColor(biome, x, z));
						}
					}
				}
			} catch (Throwable t) {
				HookFaults.once("SeasonTint", t);
			}
			return seasonal.getColor(biome, x, z);
		};
	}

	private static Optional<Holder<Biome>> adaptive(Level level, Biome biome) {
		Registry<Biome> r = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
		return r.getResourceKey(biome).map(r::getHolderOrThrow).map(h -> (Holder<Biome>) h).filter(h -> h.is(SeasonTypes.ADAPTIVE));
	}
}
