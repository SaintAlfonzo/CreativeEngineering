// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/** The search of the placement modifier creativedelight:biome_nearby, and the entries of the placed features using it. */
public final class BiomeNearbyTest {

	private static int failed;
	private static int count;

	private static void check(boolean ok, String what) {
		count++;
		if (!ok) failed++;
		System.out.println((ok ? "OK   " : "FAIL ") + what);
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		int radius = 8;
		Set<Long> seen = new HashSet<>();
		int[] calls = {0, 0};
		boolean none = BiomeNearby.anyWithin(radius, (dx, dz) -> {
			calls[0]++;
			if (dx * dx + dz * dz > radius * radius) calls[1]++;
			seen.add(((long) dx << 32) ^ (dz & 0xffffffffL));
			return false;
		});
		int grid = 0;
		for (int x = -radius; x <= radius; x += 2) for (int z = -radius; z <= radius; z += 2) if (x * x + z * z <= radius * radius) grid++;
		check(!none, "no jungle anywhere: not placed");
		check(calls[1] == 0, "nothing beyond the distance is looked at");
		check(seen.size() == grid && calls[0] == grid, "every point of the grid once (" + calls[0] + " of " + grid + ")");
		check(BiomeNearby.anyWithin(radius, (dx, dz) -> dx >= 7), "jungle 28 blocks east");
		check(BiomeNearby.anyWithin(radius, (dx, dz) -> dx <= -7), "jungle 28 blocks west");
		check(BiomeNearby.anyWithin(radius, (dx, dz) -> dz >= 7), "jungle 28 blocks south");
		check(BiomeNearby.anyWithin(radius, (dx, dz) -> dz <= -7), "jungle 28 blocks north");
		check(!BiomeNearby.anyWithin(radius, (dx, dz) -> dx >= 9), "jungle 36 blocks east: too far");

		for (String name : new String[] {"sugar_cane_jungle_river", "rice_jungle_river"}) {
			Path file = Path.of("kubejs/data/creativedelight/worldgen/placed_feature/wild", name + ".json");
			JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			JsonObject entry = null;
			for (JsonElement e : json.getAsJsonArray("placement")) {
				if (e.getAsJsonObject().get("type").getAsString().equals("creativedelight:biome_nearby")) entry = e.getAsJsonObject();
			}
			check(entry != null && BiomeNearby.CODEC.parse(JsonOps.INSTANCE, entry).result().isPresent(), name + ": the entry reads");
		}
		System.out.println(failed == 0 ? "ALL " + count + " OK" : failed + " FAILED");
	}
}
