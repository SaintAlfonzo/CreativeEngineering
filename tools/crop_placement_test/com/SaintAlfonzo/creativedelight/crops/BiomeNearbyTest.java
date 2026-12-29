// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import java.nio.file.Files;
import java.nio.file.Path;

import com.SaintAlfonzo.creativeatmosphere.seasons.NeighborBiomes;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/** The rule of the placement modifier creativedelight:biome_nearby, and the entries of the placed features using it. */
public final class BiomeNearbyTest {

	private static int failed;
	private static int count;

	private static void check(boolean ok, String what) {
		count++;
		if (!ok) failed++;
		System.out.println((ok ? "OK   " : "FAIL ") + what);
	}

	private static boolean at(int x, int z, NeighborBiomes.LandAt<String> biomes) {
		return BiomeNearby.passes(x, z, biomes, "r"::equals, "j"::equals, b -> b.equals("r") || b.equals("b") ? null : b);
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		// biomes as letters: r river, b beach, j jungle, d desert; land is anything but river and beach
		check(!at(0, 0, (x, z) -> "r"), "river alone: not placed");
		check(at(0, 0, (x, z) -> x >= 8 ? "j" : "r"), "jungle in the east half of the chunk");
		check(at(15, 15, (x, z) -> x < 4 ? "j" : "r"), "jungle on the far edge of the chunk");
		check(!at(0, 0, (x, z) -> x >= 16 ? "j" : "r"), "jungle in the next chunk only: not placed");
		check(at(-16, -16, (x, z) -> x >= -8 ? "j" : "r"), "a chunk of negative coordinates");
		check(!at(-1, 0, (x, z) -> x >= 0 ? "j" : "r"), "the chunk border at 0");
		check(!at(4, 4, (x, z) -> "j"), "jungle without a river: not placed");
		check(at(4, 4, (x, z) -> x < 8 ? "r" : x < 12 ? "b" : "j"), "a beach between river and jungle");
		// river 4 to 11 between a desert (west) and a jungle (east): the nearer bank decides
		NeighborBiomes.LandAt<String> banks = (x, z) -> x < 4 ? "d" : x < 12 ? "r" : "j";
		check(!at(4, 8, banks), "the desert bank of a river with jungle on the other side: not placed");
		check(at(11, 8, banks), "its jungle bank");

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
