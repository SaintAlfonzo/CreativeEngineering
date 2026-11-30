// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The incubator spawn pool and the LF cost of each flesh mob (FTH plan 5.6), read from {@code [incubators] pool}
 * ({@code "<mob id> <weight> <cost>"}). The cost is what a spawn or a Herpad / Cradle summon takes from the tank, and the
 * base of a killed flesh mob's LF ({@code fleshDeathShare}). Re-read when the config list changes.
 */
public final class IncubatorPool {

	public record Entry(ResourceLocation id, EntityType<?> type, int weight, double cost) {}

	public static final ResourceLocation SMALL_INCUBATOR = new ResourceLocation("flesh_that_hates", "small_scp_6106");
	public static final ResourceLocation BIG_INCUBATOR = new ResourceLocation("flesh_that_hates", "big_scp_6106");

	private static List<? extends String> cachedFrom;
	private static Map<ResourceLocation, Entry> entries = Map.of();

	private IncubatorPool() {}

	private static synchronized Map<ResourceLocation, Entry> entries() {
		List<? extends String> raw = CFConfig.INCUBATORS.pool.get();
		if (raw != cachedFrom) {
			Map<ResourceLocation, Entry> out = new LinkedHashMap<>();
			for (String line : raw) {
				String[] p = line.trim().split("\\s+");
				ResourceLocation id = p.length == 3 ? ResourceLocation.tryParse(p[0]) : null;
				EntityType<?> type = id == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(id);
				if (type == null || !ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
					CreativeFlesh.LOGGER.warn("[creativeflesh] incubator pool: skipped \"{}\" (no such mob)", line);
					continue;
				}
				try {
					out.put(id, new Entry(id, type, Math.max(0, Integer.parseInt(p[1])), Math.max(0, Double.parseDouble(p[2]))));
				} catch (NumberFormatException e) {
					CreativeFlesh.LOGGER.warn("[creativeflesh] incubator pool: skipped \"{}\" (bad number)", line);
				}
			}
			entries = out;
			cachedFrom = raw;
		}
		return entries;
	}

	/** LF cost of a mob type (0 when it is not in the pool). */
	public static double cost(EntityType<?> type) {
		Entry e = entries().get(EntityType.getKey(type));
		return e == null ? 0 : e.cost();
	}

	public static boolean isIncubator(EntityType<?> type) {
		ResourceLocation id = EntityType.getKey(type);
		return SMALL_INCUBATOR.equals(id) || BIG_INCUBATOR.equals(id);
	}

	public static Set<ResourceLocation> ids(List<? extends String> raw) {
		Set<ResourceLocation> out = new HashSet<>();
		for (String s : raw) {
			ResourceLocation id = ResourceLocation.tryParse(s.trim());
			if (id != null) out.add(id);
		}
		return out;
	}

	/** A weighted pick among the entries {@code allowed} keeps, or null when none has weight. */
	@Nullable
	public static Entry pick(RandomSource random, Predicate<Entry> allowed) {
		List<Entry> list = new ArrayList<>();
		int total = 0;
		for (Entry e : entries().values()) {
			if (e.weight() > 0 && allowed.test(e)) {
				list.add(e);
				total += e.weight();
			}
		}
		if (total <= 0) return null;
		int roll = random.nextInt(total);
		for (Entry e : list) {
			roll -= e.weight();
			if (roll < 0) return e;
		}
		return null;
	}
}
