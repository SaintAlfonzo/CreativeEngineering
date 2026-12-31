package com.SaintAlfonzo.creativeworldgen.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Headless checks of biome_chance (worldgen/StructureBiomeRules) and of worldgen/WetGround.
 * Usage: BiomeChanceTest <rules_biome_chance.json written by tools/structure_tuning_sim.js>
 */
public class BiomeChanceTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static Holder.Reference<Biome> biome(String id) {
		return Holder.Reference.createStandAlone(null, ResourceKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(id)));
	}

	static StructureBlockInfo at(int x, int y, int z, BlockState s) { return new StructureBlockInfo(new BlockPos(x, y, z), s, null); }

	public static void main(String[] args) throws Exception {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();

		// ── staging ──
		StructureBiomeRules.stageBiomeChance(Files.readString(Path.of(args[0])));
		var real = StructureBiomeRules.stagedBiomeChanceForTest();
		check(real.containsKey("towns_and_towers:village_badlands") && real.get("towns_and_towers:village_badlands").fallback() == 0.3F
				&& real.get("towns_and_towers:village_badlands").rules().size() == 1, "real values staged: " + real.keySet());
		for (String bad : List.of("{\"a:b\":{\"c:d\":1.5}}", "{\"a:b\":{\"c:d\":\"often\"}}", "{\"a:b\":0.5}", "not json")) {
			StructureBiomeRules.stageBiomeChance(bad);
			check(StructureBiomeRules.stagedBiomeChanceForTest().isEmpty(), "stages nothing: " + bad);
		}

		// ── the roll ──
		StructureBiomeRules.stageBiomeChance("{\"a:b\":{\"x:red\":1,\"x:sand\":0.3,\"default\":0.1}}");
		Structure village = new SurfaceMinTest.Fake(), other = new SurfaceMinTest.Fake();
		StructureBiomeRules.setBiomeChanceForTest(Map.of(village, StructureBiomeRules.activeChance("a:b", StructureBiomeRules.stagedBiomeChanceForTest().get("a:b"))));
		Holder<Biome> red = biome("x:red"), sand = biome("x:sand"), grass = biome("x:grass"), sea = biome("x:sea");
		Predicate<Holder<Biome>> own = b -> b != sea;
		int n = 0, r = 0, s = 0, g = 0, wrong = 0, differ = 0, sandOnly = 0;
		for (int cx = -200; cx < 200; cx++) for (int cz = -200; cz < 200; cz++) {
			ChunkPos c = new ChunkPos(cx, cz);
			Predicate<Holder<Biome>> f = StructureBiomeRules.filter(village, own, 7, c);
			boolean inSand = f.test(sand), inGrass = f.test(grass);
			n++;
			if (f.test(red)) r++;
			if (inSand) s++;
			if (inGrass) g++;
			if (inGrass && !inSand) sandOnly++;
			if (f.test(sea)) wrong++;
			if (StructureBiomeRules.filter(village, own, 7, c).test(sand) != inSand) differ++;
		}
		check(r == n && wrong == 0, "chance 1: every slot; outside its own biomes: never");
		check(Math.abs(s / (double) n - 0.3) < 0.005, "chance 0.3: " + s / (double) n);
		check(Math.abs(g / (double) n - 0.1) < 0.005, "every other biome 0.1: " + g / (double) n);
		check(differ == 0 && sandOnly == 0, "the same answer each time, one roll for all biomes of a slot");
		check(StructureBiomeRules.filter(other, own, 7, new ChunkPos(0, 0)) == own, "a structure without chances keeps its own check");
		check(StructureBiomeRules.filter(village, own).test(sand), "without a chunk (possible biomes, meta parts): the biome list alone");

		// ── streets in shallow water: ground at y 60, water up to y 62; a hole 9 deep at x 6 ──
		BlockState water = Blocks.WATER.defaultBlockState(), mud = Blocks.PACKED_MUD.defaultBlockState(), planks = Blocks.DARK_OAK_PLANKS.defaultBlockState(),
				dirt = Blocks.DIRT.defaultBlockState(), air = Blocks.AIR.defaultBlockState(), wall = Blocks.COBBLESTONE.defaultBlockState();
		Function<BlockPos, BlockState> world = p -> p.getY() > 62 ? air : p.getY() > (p.getX() == 6 ? 51 : 60) ? water : dirt;
		List<StructureBlockInfo> street = new ArrayList<>();
		for (int x = 0; x < 40; x++) street.add(at(x, 62, 0, planks));
		street.add(at(3, 63, 0, Blocks.LANTERN.defaultBlockState()));
		BoundingBox box = new BoundingBox(0, 0, -8, 31, 300, 8);
		Map<BlockPos, BlockState> got = new HashMap<>();
		for (StructureBlockInfo i : WetGround.paths(street, world, box, -64)) got.put(i.pos, i.state);
		check(got.get(new BlockPos(2, 62, 0)) == mud && got.get(new BlockPos(2, 61, 0)) == dirt && !got.containsKey(new BlockPos(2, 60, 0)), "packed mud on dirt down to the ground");
		check(got.get(new BlockPos(6, 62, 0)) == planks && !got.containsKey(new BlockPos(6, 61, 0)), "over deep water the bridge stays");
		check(got.get(new BlockPos(35, 62, 0)) == planks && !got.containsKey(new BlockPos(35, 61, 0)), "nothing outside the chunk being placed");
		int verge = 0;
		for (int x = 0; x < 32; x++) for (int z = -1; z <= 1; z += 2) if (got.getOrDefault(new BlockPos(x, 62, z), air).is(Blocks.GRASS_BLOCK)) verge++;
		check(verge > 14 && verge < 44, "grass beside some of the street: " + verge + " of 64");
		check(WetGround.paths(street, p -> p.getY() > 62 ? air : dirt, box, -64) == null, "a street on dry ground is left alone");

		// ── a sunk hut 5 x 5 with a closed room and a yard: water at y 62 ──
		List<StructureBlockInfo> hut = new ArrayList<>();
		for (int x = 0; x < 9; x++) for (int z = 0; z < 5; z++) {
			boolean ring = x < 5 && (x == 0 || x == 4 || z == 0 || z == 4);
			hut.add(at(x, 62, z, ring ? wall : x == 6 ? Blocks.GRASS.defaultBlockState() : air));
			hut.add(at(x, 63, z, air));
		}
		Map<BlockPos, BlockState> h = new HashMap<>();
		for (StructureBlockInfo i : WetGround.keepWater(hut, p -> p.getY() > 62 ? air : water, null)) h.put(i.pos, i.state);
		check(h.get(new BlockPos(2, 62, 2)) == air, "the closed room stays dry");
		check(!h.containsKey(new BlockPos(7, 62, 2)) && !h.containsKey(new BlockPos(6, 62, 2)), "yard air and grass leave the water in place");
		check(h.get(new BlockPos(7, 63, 2)) == air && h.get(new BlockPos(0, 62, 0)) == wall, "above the water and the walls: unchanged");
		check(WetGround.keepWater(hut, p -> p.getY() > 61 ? air : dirt, null) == null, "on land nothing changes");

		System.out.println(fails == 0 ? "ALL " + checks + " CHECKS PASSED" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
