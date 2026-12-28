// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/**
 * Headless checks of the floating islands' height ({@link SkyIslands#height}) and of the old refinery's ore pile: the shipped
 * processor list read by the real codec, one ore per piece, and what 30,000 pieces per depth get.
 */
public class SkyAndOreTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static Map<String, Integer> piles(OreByDepthProcessor p, int y) {
		Map<String, Integer> out = new TreeMap<>();
		for (int i = 0; i < 30_000; i++) {
			Block b = p.pick(new BlockPos(i * 16, y, (i % 173) * 16));
			out.merge(b == null ? "none" : Registry.BLOCK.getKey(b).getPath(), 1, Integer::sum);
		}
		return out;
	}

	public static void main(String[] args) throws Exception {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		check(SkyIslands.height(150, 63, 13, 320) == 150, "island over the sea stays at the wanted height");
		check(SkyIslands.height(150, 200, 13, 320) == 216, "island over ground at 200 goes to 216");
		check(SkyIslands.height(230, 190, 19, 320) == 230, "island 40 above the ground stays");
		check(SkyIslands.height(230, 290, 19, 320) == SkyIslands.NO_ROOM, "no island where it would reach the build limit");

		Path root = Path.of(args[0]);
		JsonObject list = JsonParser.parseString(Files.readString(root.resolve(
				"development/creativeWorldgen/src/main/resources/data/creativeworldgen/worldgen/processor_list/ore_pile_by_depth.json"))).getAsJsonObject();
		OreByDepthProcessor p = OreByDepthProcessor.CODEC.parse(JsonOps.INSTANCE, list.getAsJsonArray("processors").get(0))
				.getOrThrow(false, s -> System.out.println("FAIL " + s));
		BlockPos at = new BlockPos(1234, -20, -987);
		check(p.pick(at) == p.pick(new BlockPos(1234, -20, -987)), "the same piece always gets the same ore");
		Map<String, Integer> high = piles(p, 17), mid = piles(p, 16), low0 = piles(p, 0), deep = piles(p, -1);
		check(high.keySet().equals(java.util.Set.of("coal_ore", "copper_ore", "iron_ore")), "y 17 and up: " + high);
		check(mid.keySet().equals(java.util.Set.of("iron_ore", "gold_ore", "redstone_ore")) && low0.keySet().equals(mid.keySet()), "y 0 to 16: " + mid);
		check(deep.size() == 4 && deep.keySet().stream().allMatch(k -> k.startsWith("deepslate_")), "below 0: " + deep);
		double diamond = deep.getOrDefault("deepslate_diamond_ore", 0) / 30_000.0;
		check(diamond > 0.07 && diamond < 0.10, "diamond piles about 1 in 12 below 0: " + diamond);
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}
}
