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
 * Headless checks of surface_min (worldgen/StructureBiomeRules): staging the real value and bad input, and the ground
 * height read above the middle of a start's first piece.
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

		StructureBiomeRules.stageSurfaceMin(java.nio.file.Files.readString(java.nio.file.Path.of(args[0])));
		check(StructureBiomeRules.stagedSurfaceMinForTest().equals(Map.of("underground_bunkers:underground_bunker", 100)),
				"real value staged: " + StructureBiomeRules.stagedSurfaceMinForTest());
		StructureBiomeRules.stageSurfaceMin("{\"a:b\":\"high\"}");
		check(StructureBiomeRules.stagedSurfaceMinForTest().isEmpty(), "a height that is no number stages nothing");
		StructureBiomeRules.stageSurfaceMin("not json");
		check(StructureBiomeRules.stagedSurfaceMinForTest().isEmpty(), "unparsable input stages nothing");

		Structure bunker = new Fake(), other = new Fake();
		StructureBiomeRules.setSurfaceMinForTest(Map.of(bunker, 100));
		check(!StructureBiomeRules.highEnough(bunker, 39, 0, slope, null, null), "ground at y 99 is too low, also under water up to y 200");
		check(StructureBiomeRules.highEnough(bunker, 40, 0, slope, null, null), "ground at y 100 is enough");
		check(StructureBiomeRules.highEnough(other, 0, 0, slope, null, null), "a structure without a minimum starts anywhere");

		StructureStart low = start(bunker, new BoundingBox(30, -20, 0, 48, -10, 10), new BoundingBox(300, -20, 0, 320, -10, 10));
		StructureStart high = start(bunker, new BoundingBox(31, -20, 0, 49, -10, 10), new BoundingBox(-90, -20, 0, -80, -10, 10));
		check(StructureBiomeRules.surfaceMin(low, bunker, slope, null, null) == StructureStart.INVALID_START,
				"first piece's middle under y 99: no start, though a later piece is under a mountain");
		check(StructureBiomeRules.surfaceMin(high, bunker, slope, null, null) == high, "first piece's middle under y 100: starts, though a later piece is lower");
		StructureStart free = start(other, new BoundingBox(0, -20, 0, 10, -10, 10));
		check(StructureBiomeRules.surfaceMin(free, other, slope, null, null) == free, "other structures are untouched");
		check(StructureBiomeRules.surfaceMin(StructureStart.INVALID_START, bunker, slope, null, null) == StructureStart.INVALID_START, "a failed start stays failed");

		System.out.println(fails == 0 ? "ALL " + checks + " CHECKS PASSED" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
