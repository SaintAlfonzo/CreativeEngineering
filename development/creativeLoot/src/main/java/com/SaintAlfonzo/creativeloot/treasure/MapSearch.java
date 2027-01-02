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

	/** The structure sets a tag's structures are placed by. */
	private static List<Slot> slots(ServerLevel level, TagKey<Structure> tag) {
		HolderSet<Structure> wanted = level.registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY).getTag(tag)
				.<HolderSet<Structure>>map(s -> s).orElse(null);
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

	/** The nearest structure of the tag within {@code blocks} whose chunk isn't passed over, or null. */
	static BlockPos nearest(ServerLevel level, TagKey<Structure> tag, BlockPos from, int blocks, Set<Long> passedOver) {
		if (!level.getServer().getWorldData().worldGenSettings().generateStructures()) return null;
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		RandomState random = level.getChunkSource().randomState();
		long seed = level.getSeed();
		ChunkPos center = new ChunkPos(from);
		List<Candidate> candidates = new ArrayList<>();
		for (Slot slot : slots(level, tag)) {
			int spacing = slot.placement.spacing(), reach = rings(blocks, spacing);
			for (int i = -reach; i <= reach; i++) {
				for (int j = -reach; j <= reach; j++) {
					ChunkPos chunk = slot.placement.getPotentialStructureChunk(seed, center.x + i * spacing, center.z + j * spacing);
					double d = flat(slot.placement.getLocatePos(chunk), from);
					if (d > (double) blocks * blocks || passedOver.contains(chunk.toLong())) continue;
					if (slot.placement.isStructureChunk(generator, random, seed, chunk.x, chunk.z)) candidates.add(new Candidate(slot, chunk, d));
				}
			}
		}
		candidates.sort(Comparator.comparingDouble(Candidate::distance));
		long end = System.nanoTime() + TIMEOUT_NANOS;
		for (Candidate c : candidates) {
			if (Thread.currentThread().isInterrupted() || !level.getServer().isRunning()) return null;
			if (System.nanoTime() > end) {
				CreativeLoot.LOGGER.warn("[treasure] search for {} around {} gave up after 60 s", tag.location(), from.toShortString());
				return null;
			}
			BlockPos found = structureAt(level, c);
			if (found != null) return found;
		}
		return null;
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

	/**
	 * The game's own search, cut off at {@code blocks}. Its radius counts steps of the structure set's spacing, not
	 * chunks; creativeworldgen's hooks on it also find structures that are part of a larger one.
	 */
	static BlockPos nearestVanilla(ServerLevel level, TagKey<Structure> tag, BlockPos from, int blocks, boolean skipKnown) {
		int rings = 0;
		for (Slot slot : slots(level, tag)) rings = Math.max(rings, rings(blocks, slot.placement.spacing()));
		if (rings == 0) return null;
		BlockPos found = level.findNearestMapStructure(tag, from, rings, skipKnown);
		return found == null || flat(found, from) > (double) blocks * blocks ? null : found;
	}

	private static int rings(int blocks, int spacing) { return (int) Math.ceil(blocks / 16.0 / spacing) + 1; }

	private static double flat(BlockPos a, BlockPos b) {
		double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
		return dx * dx + dz * dz;
	}
}
