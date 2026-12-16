// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.seasons;

import com.SaintAlfonzo.creativeatmosphere.CalendarConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.level.biome.Biome;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fungal season sky tint (seasons #4): {@code FungalSkyColorMixin} asks here for every biome sky color the client
 * reads. A biome in {@code creativeatmosphere:seasons/fungal} ({@link SeasonTypes#fungal}) moves its own sky color
 * {@code fungalSkyTint} of the way toward {@code fungalSkyColor} (CalendarConfig [seasons]). The biome object is
 * matched to the client level's biome registry once and cached until the next tag reload.
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID, value = Dist.CLIENT)
public final class FungalSky {

	private static volatile Map<Biome, Boolean> CACHE = new ConcurrentHashMap<>();

	private FungalSky() {}

	public static int tint(Biome biome, int sky) {
		if (!SeasonTypes.enabled()) return sky;
		double share = CalendarConfig.SEASONS.fungalSkyTint.get();
		if (share <= 0 || !isFungal(biome)) return sky;
		int to = CalendarConfig.SEASONS.fungalSkyColor.get();
		int r = mix(sky >> 16 & 0xFF, to >> 16 & 0xFF, share);
		int g = mix(sky >> 8 & 0xFF, to >> 8 & 0xFF, share);
		int b = mix(sky & 0xFF, to & 0xFF, share);
		return r << 16 | g << 8 | b;
	}

	private static int mix(int from, int to, double share) {
		return (int) Math.round(from + (to - from) * share);
	}

	private static boolean isFungal(Biome biome) {
		Map<Biome, Boolean> cache = CACHE;
		Boolean hit = cache.get(biome);
		if (hit != null) return hit;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return false;
		Optional<Holder<Biome>> holder = level.registryAccess().registry(Registry.BIOME_REGISTRY)
				.flatMap(r -> r.getResourceKey(biome).flatMap(r::getHolder));
		boolean fungal = holder.map(SeasonTypes::fungal).orElse(false);
		cache.put(biome, fungal);
		return fungal;
	}

	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		CACHE = new ConcurrentHashMap<>();
	}
}
