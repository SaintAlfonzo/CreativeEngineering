// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.SaintAlfonzo.creativeloot.CreativeLoot;
import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * The searches behind {@link UnreadMap}. They load chunks, so they run off the server thread, on Async Locator's own
 * search thread (feature_writeup/locate.md): the game's structure lookups then still run one at a time.
 */
final class MapSearch {

	private static final long TIMEOUT_NANOS = 60_000_000_000L;
	/** Chunks between two starts of the densest larger structures (metas) a search may walk. */
	private static final int SMALLEST_STEP = 8;
	private static ExecutorService own;

	/** ChunkGenerator.getStructureGeneratingAt: whether a structure of the set starts in a chunk, as the game's own search asks. */
	private static final MethodHandle STRUCTURE_AT;
	static {
		try {
			STRUCTURE_AT = MethodHandles.lookup().unreflect(ObfuscationReflectionHelper.findMethod(ChunkGenerator.class, "m_223198_", Set.class,
					LevelReader.class, StructureManager.class, boolean.class, StructurePlacement.class, ChunkPos.class));
		} catch (IllegalAccessException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	private MapSearch() {}

	private record Slot(RandomSpreadStructurePlacement placement, Set<Holder<Structure>> structures) {}
	private record Candidate(Slot slot, ChunkPos chunk, double distance) {}

	static synchronized Executor executor() {
		try {
			Field f = Class.forName("brightspark.asynclocator.AsyncLocator").getDeclaredField("LOCATING_EXECUTOR_SERVICE");
			f.setAccessible(true);
			if (f.get(null) instanceof ExecutorService s && !s.isShutdown()) return s;
		} catch (ReflectiveOperationException | RuntimeException e) {
			// Async Locator isn't there or changed: a thread of our own
		}
		if (own == null) {
			own = Executors.newSingleThreadExecutor(r -> {
				Thread t = new Thread(r, "creativeloot-maps");
				t.setDaemon(true);
				return t;
			});
		}
		return own;
	}

	/** What a search ended with. {@code complete}: it looked everywhere it should, so finding nothing means there is nothing. */
	record Result<T>(T found, boolean complete) {}

	static HolderSet<Structure> wanted(ServerLevel level, TagKey<Structure> tag) {
		return level.registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY).getTag(tag).<HolderSet<Structure>>map(s -> s).orElse(null);
	}

	/** The structure sets these structures are placed by. */
	private static List<Slot> slots(ServerLevel level, HolderSet<Structure> wanted) {
		List<Slot> slots = new ArrayList<>();
		if (wanted == null) return slots;
		for (StructureSet set : level.registryAccess().registryOrThrow(Registry.STRUCTURE_SET_REGISTRY)) {
			if (!(set.placement() instanceof RandomSpreadStructurePlacement placement)) continue;
			Set<Holder<Structure>> in = new HashSet<>();
			set.structures().forEach(s -> { if (wanted.contains(s.structure())) in.add(s.structure()); });
			if (!in.isEmpty()) slots.add(new Slot(placement, in));
		}
		return slots;
	}

	/** The nearest structure of the tag within {@code blocks} whose chunk isn't passed over or in an area searched before. */
	static Result<BlockPos> nearest(ServerLevel level, TagKey<Structure> tag, BlockPos from, int blocks, Set<Long> passedOver, List<SearchedArea> searched) {
		if (!level.getServer().getWorldData().worldGenSettings().generateStructures()) return new Result<>(null, false);
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		RandomState random = level.getChunkSource().randomState();
		long seed = level.getSeed();
		ChunkPos center = new ChunkPos(from);
		List<Candidate> candidates = new ArrayList<>();
		for (Slot slot : slots(level, wanted(level, tag))) {
			int spacing = slot.placement.spacing(), reach = rings(blocks, spacing);
			for (int i = -reach; i <= reach; i++) {
				for (int j = -reach; j <= reach; j++) {
					ChunkPos chunk = slot.placement.getPotentialStructureChunk(seed, center.x + i * spacing, center.z + j * spacing);
					BlockPos at = slot.placement.getLocatePos(chunk);
					double d = SearchLimit.flat(at, from);
					if (d > (double) blocks * blocks || passedOver.contains(chunk.toLong())) continue;
					if (searched.stream().anyMatch(a -> a.holds(at.getX(), at.getZ()))) continue;
					if (slot.placement.isStructureChunk(generator, random, seed, chunk.x, chunk.z)) candidates.add(new Candidate(slot, chunk, d));
				}
			}
		}
		candidates.sort(Comparator.comparingDouble(Candidate::distance));
		long end = System.nanoTime() + TIMEOUT_NANOS;
		for (Candidate c : candidates) {
			if (Thread.currentThread().isInterrupted() || !level.getServer().isRunning()) return new Result<>(null, false);
			if (System.nanoTime() > end) {
				CreativeLoot.LOGGER.warn("[treasure] search for {} around {} gave up after 60 s", tag.location(), from.toShortString());
				return new Result<>(null, false);
			}
			BlockPos found = structureAt(level, c);
			if (found != null) return new Result<>(found, true);
		}
		return new Result<>(null, true);
	}

	@SuppressWarnings("unchecked")
	private static BlockPos structureAt(ServerLevel level, Candidate c) {
		try {
			var found = (Pair<BlockPos, Holder<Structure>>) STRUCTURE_AT.invoke(c.slot.structures, (LevelReader) level, level.structureManager(), false,
					(StructurePlacement) c.slot.placement, c.chunk);
			return found == null ? null : found.getFirst();
		} catch (RuntimeException | Error e) {
			throw e;
		} catch (Throwable e) {
			throw new IllegalStateException(e);
		}
	}

	/** {@link #limited} for a map in the hand: the structures of a tag, at most a minute. */
	static Result<BlockPos> nearestVanilla(ServerLevel level, TagKey<Structure> tag, BlockPos from, int blocks, boolean skipKnown, List<SearchedArea> searched) {
		HolderSet<Structure> wanted = wanted(level, tag);
		if (wanted == null || !level.getServer().getWorldData().worldGenSettings().generateStructures()) return new Result<>(null, false);
		var result = limited(level, wanted, from, blocks, skipKnown, searched, TIMEOUT_NANOS);
		return new Result<>(result.found == null ? null : result.found.getFirst(), result.complete);
	}

	/**
	 * The game's own search within {@code blocks} ({@link SearchLimit}); creativeworldgen's hooks on it also find structures
	 * that are part of a larger one. Those are placed by other sets, so the rings are counted in steps of at most
	 * {@link #SMALLEST_STEP} chunks; a ring outside the limit costs no chunk.
	 */
	static Result<Pair<BlockPos, Holder<Structure>>> limited(ServerLevel level, HolderSet<Structure> wanted, BlockPos from, int blocks, boolean skipKnown,
			List<SearchedArea> searched, long nanos) {
		int spacing = SMALLEST_STEP;
		for (Slot slot : slots(level, wanted)) spacing = Math.min(spacing, slot.placement.spacing());
		SearchLimit limit = SearchLimit.open(from, blocks, searched, nanos);
		try {
			var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, wanted, from, rings(blocks, spacing), skipKnown);
			if (found != null && !limit.reaches(found.getFirst())) found = null;   // strongholds: no rings of steps
			return new Result<>(found, !limit.wasCut() && level.getServer().isRunning());
		} finally {
			SearchLimit.close();
		}
	}

	private static int rings(int blocks, int spacing) { return (int) Math.ceil((blocks + SearchedArea.MARGIN) / 16.0 / spacing) + 1; }
}
