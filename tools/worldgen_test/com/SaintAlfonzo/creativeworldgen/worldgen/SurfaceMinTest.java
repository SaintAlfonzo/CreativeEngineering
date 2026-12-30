package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Headless checks of surface_min (worldgen/StructureBiomeRules): staging the real value and bad input, the ground height
 * read above the middle of a start's first piece, and the roll for lower ground (generation and /locate alike).
 * Usage: SurfaceMinTest <rules_surface_min.json written by tools/structure_tuning_sim.js>
 */
public class SurfaceMinTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static final class Fake extends Structure {
		Fake() { super(null); }
		public Optional<GenerationStub> findGenerationPoint(GenerationContext c) { return Optional.empty(); }
		public StructureType<?> type() { return null; }
	}

	static final class Piece extends StructurePiece {
		Piece(BoundingBox b) { super(null, 0, b); }
		protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag t) {}
		public void postProcess(WorldGenLevel l, StructureManager m, ChunkGenerator g, RandomSource r, BoundingBox b, ChunkPos c, BlockPos p) {}
	}

	/** Ground at y 60 + x, under water up to y 200: only the ground may count. Never constructed (allocateInstance). */
	static final class Slope extends ChunkGenerator {
		Slope() { super(null, null, null); }
		public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor h, RandomState r) {
			return type == Heightmap.Types.OCEAN_FLOOR_WG ? 60 + x : 200;
		}
		protected Codec<? extends ChunkGenerator> codec() { return null; }
		public void applyCarvers(WorldGenRegion a, long b, RandomState c, BiomeManager d, StructureManager e, ChunkAccess f, GenerationStep.Carving g) {}
		public void buildSurface(WorldGenRegion a, StructureManager b, RandomState c, ChunkAccess d) {}
		public void spawnOriginalMobs(WorldGenRegion a) {}
		public int getGenDepth() { return 384; }
		public CompletableFuture<ChunkAccess> fillFromNoise(Executor a, Blender b, RandomState c, StructureManager d, ChunkAccess e) { return null; }
		public int getSeaLevel() { return 63; }
		public int getMinY() { return -64; }
		public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor h, RandomState r) { return null; }
		public void addDebugScreenInfo(List<String> a, RandomState b, BlockPos c) {}
	}

	static StructureStart start(Structure s, BoundingBox... boxes) {
		return new StructureStart(s, new ChunkPos(0, 0), 0, new PiecesContainer(java.util.Arrays.stream(boxes).map(b -> (StructurePiece) new Piece(b)).toList()));
	}

	public static void main(String[] args) throws Exception {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		var f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
		f.setAccessible(true);
		ChunkGenerator slope = (ChunkGenerator) ((sun.misc.Unsafe) f.get(null)).allocateInstance(Slope.class);

		String id = "underground_bunkers:underground_bunker";
		StructureBiomeRules.stageSurfaceMin(java.nio.file.Files.readString(java.nio.file.Path.of(args[0])));
		Map<String, StructureBiomeRules.SurfaceMin> real = StructureBiomeRules.stagedSurfaceMinForTest();
		check(real.equals(Map.of(id, new StructureBiomeRules.SurfaceMin(100, 0.15F))), "real value staged: " + real);
		StructureBiomeRules.SurfaceMin bunkerMin = real.get(id);
		StructureBiomeRules.stageSurfaceMin("{\"a:b\":{\"y\":90}}");
		check(StructureBiomeRules.stagedSurfaceMinForTest().equals(Map.of("a:b", new StructureBiomeRules.SurfaceMin(90, 0))), "no lower_chance: never under lower ground");
		for (String bad : List.of("{\"a:b\":{\"y\":\"high\"}}", "{\"a:b\":{\"lower_chance\":0.5}}", "{\"a:b\":{\"y\":90,\"lower_chance\":1.5}}", "{\"a:b\":100}", "not json")) {
			StructureBiomeRules.stageSurfaceMin(bad);
			check(StructureBiomeRules.stagedSurfaceMinForTest().isEmpty(), "stages nothing: " + bad);
		}

		// lower_chance 0: the height alone decides
		Structure bunker = new Fake(), other = new Fake();
		ChunkPos home = new ChunkPos(0, 0);
		StructureBiomeRules.setSurfaceMinForTest(Map.of(bunker, StructureBiomeRules.activeMin(id, new StructureBiomeRules.SurfaceMin(100, 0))));
		check(!StructureBiomeRules.surfaceAllows(bunker, 39, 0, slope, null, null, 1, home), "ground at y 99 is too low, also under water up to y 200");
		check(StructureBiomeRules.surfaceAllows(bunker, 40, 0, slope, null, null, 1, home), "ground at y 100 is enough");
		check(StructureBiomeRules.surfaceAllows(other, 0, 0, slope, null, null, 1, home), "a structure without a minimum starts anywhere");

		StructureStart low = start(bunker, new BoundingBox(30, -20, 0, 48, -10, 10), new BoundingBox(300, -20, 0, 320, -10, 10));
		StructureStart high = start(bunker, new BoundingBox(31, -20, 0, 49, -10, 10), new BoundingBox(-90, -20, 0, -80, -10, 10));
		check(StructureBiomeRules.surfaceMin(low, bunker, slope, null, null, 1) == StructureStart.INVALID_START,
				"first piece's middle under y 99: no start, though a later piece is under a mountain");
		check(StructureBiomeRules.surfaceMin(high, bunker, slope, null, null, 1) == high, "first piece's middle under y 100: starts, though a later piece is lower");
		StructureStart free = start(other, new BoundingBox(0, -20, 0, 10, -10, 10));
		check(StructureBiomeRules.surfaceMin(free, other, slope, null, null, 1) == free, "other structures are untouched");
		check(StructureBiomeRules.surfaceMin(StructureStart.INVALID_START, bunker, slope, null, null, 1) == StructureStart.INVALID_START, "a failed start stays failed");

		// the real chance: ground at y 60 + x, sea level 63
		StructureBiomeRules.setSurfaceMinForTest(Map.of(bunker, StructureBiomeRules.activeMin(id, bunkerMin)));
		int slots = 0, hills = 0, plains = 0, sea = 0, differ = 0, again = 0, otherSeed = 0;
		for (int cx = -250; cx < 250; cx++) for (int cz = -250; cz < 250; cz++) {
			ChunkPos at = new ChunkPos(cx, cz);
			slots++;
			if (StructureBiomeRules.surfaceAllows(bunker, 40, 0, slope, null, null, 7, at)) hills++;
			boolean plain = StructureBiomeRules.surfaceAllows(bunker, 3, 0, slope, null, null, 7, at);
			if (plain) plains++;
			if (StructureBiomeRules.surfaceAllows(bunker, 2, 0, slope, null, null, 7, at)) sea++;
			// generation: the box around the same column, in the same chunk
			StructureStart s = new StructureStart(bunker, at, 0, new PiecesContainer(List.of(new Piece(new BoundingBox(-6, -20, -9, 12, -10, 9)))));
			if ((StructureBiomeRules.surfaceMin(s, bunker, slope, null, null, 7) == s) != plain) differ++;
			if (StructureBiomeRules.surfaceAllows(bunker, 3, 0, slope, null, null, 7, at) != plain) again++;
			if (StructureBiomeRules.surfaceAllows(bunker, 3, 0, slope, null, null, 8, at) != plain) otherSeed++;
		}
		double chance = plains / (double) slots;
		check(hills == slots, "under y 100: every slot, as before");
		check(Math.abs(chance - 0.15) < 0.005, "under y 63 to 99: 15 % of the slots (" + chance + ")");
		check(sea == 0, "ground at y 62 (sea floor, river bed): never");
		check(differ == 0, "generation and /locate agree on all " + slots + " slots");
		check(again == 0 && otherSeed > 0, "the same answer each time, another one in another world");
		// shares of the map measured in the widest saved world (6275 chunks): 14.6 % high, 40.2 % lower dry ground
		double share = 0.146 / (0.146 + chance * 0.402);
		check(share > 0.68 && share < 0.80, "about 3 of 4 bunkers under high ground: " + Math.round(share * 100) + " %");

		System.out.println(fails == 0 ? "ALL " + checks + " CHECKS PASSED" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
