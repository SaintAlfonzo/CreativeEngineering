package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Structures in shallow water, by structure tag (kubejs worldgen/terrain_adaptation.js).
 *
 * <p>{@code creativeworldgen:wet_ground/paths}: the streets of a village (terrain-matching pieces, which lie on the
 * water like a raft). Where the ground is at most {@link #DEPTH} blocks below a street block, dirt fills the space
 * under it, the dark oak plank the mod's street processor lays over water becomes packed mud again, and some of the water beside the street
 * ({@link #VERGE}) becomes grass on dirt. Over deeper water the plank bridge stays.
 *
 * <p>{@code creativeworldgen:wet_ground/sunk}: a structure whose start height sinks it into the ground. Its template
 * saves air, which would cut a dry hole into the water around it: open air and plants in the water are left out, so the
 * water stays. Air behind walls is kept, so a closed room stays dry. "Open" is what the outer edge of the layer reaches
 * without passing a block.
 *
 * <p>Runs at the end of the template hook (mixin/StructureTemplateGroundMatchMixin), in the chunk being placed only.
 */
public final class WetGround {

	static final TagKey<Structure> PATHS = tag("wet_ground/paths"), SUNK = tag("wet_ground/sunk");
	/** Blocks of water or air under a street that are filled up. */
	static final int DEPTH = 4;
	/** Share of the water blocks beside a street that turn into grass. */
	static final double VERGE = 0.45;

	private WetGround() {}

	private static TagKey<Structure> tag(String path) {
		return TagKey.create(Registry.STRUCTURE_REGISTRY, new ResourceLocation(CreativeWorldgen.NS, path));
	}

	/** The new block list, or null when nothing changes. */
	public static List<StructureBlockInfo> apply(LevelAccessor level, BlockPos offset, StructurePlaceSettings settings, List<StructureBlockInfo> infos) {
		StructureStart placing = GroundMatch.placing();
		if (placing == null || infos == null || infos.isEmpty()) return null;
		Structure structure = MetaStructure.structureAt(placing, offset);
		Registry<Structure> reg = level.registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY);
		Holder<Structure> holder = reg.getResourceKey(structure).flatMap(reg::getHolder).orElse(null);
		if (holder == null) return null;
		boolean street = settings.getProcessors().stream().anyMatch(p -> p instanceof GravityProcessor);
		if (street && holder.is(PATHS)) return paths(infos, level::getBlockState, settings.getBoundingBox(), level.getMinBuildHeight());
		if (!street && holder.is(SUNK)) return keepWater(infos, level::getBlockState, settings.getBoundingBox());
		return null;
	}

	private static boolean empty(BlockState s) {
		return s.isAir() || s.is(Blocks.JIGSAW) || s.is(Blocks.STRUCTURE_VOID);
	}

	private static boolean water(BlockState s) { return Fluids.WATER.isSame(s.getFluidState().getType()); }

	/** Blocks to fill under pos until something solid, or -1 past DEPTH. */
	private static int gap(BlockPos pos, Function<BlockPos, BlockState> world, int minY) {
		for (int d = 0; d <= DEPTH && pos.getY() - 1 - d >= minY; d++) {
			if (world.apply(pos.below(d + 1)).getMaterial().isSolid()) return d;
		}
		return -1;
	}

	static List<StructureBlockInfo> paths(List<StructureBlockInfo> infos, Function<BlockPos, BlockState> world, BoundingBox box, int minY) {
		Map<Long, StructureBlockInfo> road = new HashMap<>();   // the lowest block of every column
		for (StructureBlockInfo i : infos) {
			if (empty(i.state)) continue;
			road.merge(BlockPos.asLong(i.pos.getX(), 0, i.pos.getZ()), i, (a, b) -> a.pos.getY() <= b.pos.getY() ? a : b);
		}
		List<StructureBlockInfo> added = new ArrayList<>();
		Map<StructureBlockInfo, StructureBlockInfo> changed = new HashMap<>();
		Set<BlockPos> verge = new HashSet<>();
		for (StructureBlockInfo i : road.values()) {
			if (inside(box, i.pos)) {
				int gap = gap(i.pos, world, minY);
				if (gap >= 0) {
					if (i.state.is(Blocks.DARK_OAK_PLANKS) && (gap > 0 || water(world.apply(i.pos))))
						changed.put(i, new StructureBlockInfo(i.pos, Blocks.PACKED_MUD.defaultBlockState(), i.nbt));
					fill(added, i.pos, gap);
				}
			}
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos n = i.pos.relative(d);
				if (!inside(box, n) || road.containsKey(BlockPos.asLong(n.getX(), 0, n.getZ())) || !world.apply(n).is(Blocks.WATER) || !verge.add(n)) continue;
				int gap = gap(n, world, minY);
				if (gap < 0 || share(n) >= VERGE) continue;
				added.add(new StructureBlockInfo(n, Blocks.GRASS_BLOCK.defaultBlockState(), null));
				fill(added, n, gap);
			}
		}
		if (added.isEmpty() && changed.isEmpty()) return null;
		List<StructureBlockInfo> out = new ArrayList<>(added);   // the ground first: lanterns and roots stand on it
		for (StructureBlockInfo i : infos) out.add(changed.getOrDefault(i, i));
		return out;
	}

	private static void fill(List<StructureBlockInfo> added, BlockPos pos, int gap) {
		for (int d = 1; d <= gap; d++) added.add(new StructureBlockInfo(pos.below(d), Blocks.DIRT.defaultBlockState(), null));
	}

	static List<StructureBlockInfo> keepWater(List<StructureBlockInfo> infos, Function<BlockPos, BlockState> world, BoundingBox box) {
		Map<Integer, Map<Long, StructureBlockInfo>> wet = new HashMap<>();   // by layer: the passable blocks of the template
		Set<Integer> layers = new HashSet<>();
		for (StructureBlockInfo i : infos) if (passable(i.state) && inside(box, i.pos) && water(world.apply(i.pos))) layers.add(i.pos.getY());
		if (layers.isEmpty()) return null;
		int x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = Integer.MAX_VALUE, z1 = Integer.MIN_VALUE;
		Set<BlockPos> solid = new HashSet<>();
		for (StructureBlockInfo i : infos) {
			x0 = Math.min(x0, i.pos.getX()); x1 = Math.max(x1, i.pos.getX()); z0 = Math.min(z0, i.pos.getZ()); z1 = Math.max(z1, i.pos.getZ());
			if (!layers.contains(i.pos.getY())) continue;
			if (passable(i.state)) wet.computeIfAbsent(i.pos.getY(), k -> new HashMap<>()).put(BlockPos.asLong(i.pos.getX(), 0, i.pos.getZ()), i);
			else solid.add(i.pos);
		}
		Set<StructureBlockInfo> drop = new HashSet<>();
		for (int y : layers) {
			// from one block outside the template, so an edge of walls with a gap in it is entered through the gap
			ArrayDeque<BlockPos> open = new ArrayDeque<>(List.of(new BlockPos(x0 - 1, y, z0 - 1)));
			Set<BlockPos> seen = new HashSet<>(open);
			while (!open.isEmpty()) {
				BlockPos p = open.poll();
				StructureBlockInfo i = wet.get(y).get(BlockPos.asLong(p.getX(), 0, p.getZ()));
				if (i != null && inside(box, p) && water(world.apply(p))) drop.add(i);
				for (Direction d : Direction.Plane.HORIZONTAL) {
					BlockPos n = p.relative(d);
					if (n.getX() < x0 - 1 || n.getX() > x1 + 1 || n.getZ() < z0 - 1 || n.getZ() > z1 + 1 || solid.contains(n) || !seen.add(n)) continue;
					open.add(n);
				}
			}
		}
		if (drop.isEmpty()) return null;
		List<StructureBlockInfo> out = new ArrayList<>(infos.size() - drop.size());
		for (StructureBlockInfo i : infos) if (!drop.contains(i)) out.add(i);
		return out;
	}

	/** Air and plants: water flows through them, and they cannot hold it. */
	private static boolean passable(BlockState s) {
		return s.isAir() || s.getMaterial() == Material.PLANT || s.getMaterial() == Material.REPLACEABLE_PLANT;
	}

	private static boolean inside(BoundingBox box, BlockPos p) { return box == null || box.isInside(p); }

	/** 0..1, fixed per position. */
	private static double share(BlockPos p) {
		long h = p.asLong() * 0x9E3779B97F4A7C15L;
		h = (h ^ (h >>> 32)) * 0xD6E8FEB86659FD93L;
		return (h >>> 11) * 0x1.0p-53;
	}
}
