// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.glass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Glass near heat (row temperature #34, plan_cold_sweat.md 3.9 CSD-1). Only lava, fire and magma count:
 * <ul>
 * <li>lava (any lava fluid, source or flowing) within 2 blocks (5x5x5 cube) shatters glass blocks and panes; they
 * break as if mined by hand, so their loot tables drop shards (Quark's tables and Creative Compat's glass shard
 * modifier);</li>
 * <li>a block in {@code #creativeatmosphere:glass_soot_sources} (fire, soul fire, magma) on one of the 6 faces turns a
 * glass block into Quark's dirty glass and a pane into the dirty pane (pane connections kept). Stained and modded
 * glass soot to dirty glass too; glass with a block entity (framed camouflage) is left alone, it only shatters.</li>
 * </ul>
 * Glass = {@code #forge:glass} or {@code #forge:glass_panes}, minus {@code #creativeatmosphere:heat_proof_glass}
 * (tinted and heat-treated glass) and unbreakable blocks (reinforced glass). Driven by
 * {@link BlockEvent.NeighborNotifyEvent} only: a changed block queues the glass around it, and the queue is worked at
 * the end of the level tick, so blocks are never set inside another block's update. Never loads a chunk.
 */
public final class GlassHeat {

	private GlassHeat() {}

	static final TagKey<Block> GLASS = BlockTags.create(new ResourceLocation("forge", "glass"));
	static final TagKey<Block> GLASS_PANES = BlockTags.create(new ResourceLocation("forge", "glass_panes"));
	static final TagKey<Block> HEAT_PROOF = BlockTags.create(new ResourceLocation("creativeatmosphere", "heat_proof_glass"));
	static final TagKey<Block> SOOT_SOURCES = BlockTags.create(new ResourceLocation("creativeatmosphere", "glass_soot_sources"));

	private static final ResourceLocation DIRTY_GLASS = new ResourceLocation("quark", "dirty_glass");
	private static final ResourceLocation DIRTY_PANE = new ResourceLocation("quark", "dirty_glass_pane");

	/** Lava reach (Chebyshev distance), CSD-1. */
	static final int LAVA_RANGE = 2;
	/** Queue cap per level and tick: a lava lake poured over a glass wall is worked over a few ticks. */
	private static final int PER_TICK = 256;

	private static final Map<ResourceKey<Level>, Set<BlockPos>> QUEUE = new HashMap<>();

	@SubscribeEvent
	public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level)) return;
		BlockState state = event.getState();
		BlockPos pos = event.getPos();
		boolean glass = isGlass(state);
		GlassMarks.changed(level, pos, glass, glass && ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath().startsWith("frosty_"));
		if (isLava(state)) {
			queueAround(level, pos, LAVA_RANGE);
		} else if (state.is(SOOT_SOURCES)) {
			queueAround(level, pos, 1);
		} else if (glass) {
			queue(level, pos);
		}
	}

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		Set<BlockPos> set = QUEUE.get(level.dimension());
		if (set == null || set.isEmpty()) return;
		List<BlockPos> work = new ArrayList<>(Math.min(set.size(), PER_TICK));
		var it = set.iterator();
		while (it.hasNext() && work.size() < PER_TICK) {
			work.add(it.next());
			it.remove();
		}
		for (BlockPos pos : work) check(level, pos);
	}

	@SubscribeEvent
	public static void onLevelUnload(LevelEvent.Unload event) {
		if (event.getLevel() instanceof ServerLevel level) QUEUE.remove(level.dimension());
	}

	private static void queueAround(ServerLevel level, BlockPos center, int r) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = -r; dx <= r; dx++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dz = -r; dz <= r; dz++) {
					// contact sources reach only the 6 faces
					if (r == 1 && Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 1) continue;
					p.setWithOffset(center, dx, dy, dz);
					if (!level.hasChunkAt(p)) continue;
					if (isGlass(level.getBlockState(p))) queue(level, p.immutable());
				}
			}
		}
	}

	private static void queue(ServerLevel level, BlockPos pos) {
		QUEUE.computeIfAbsent(level.dimension(), k -> new LinkedHashSet<>()).add(pos);
	}

	/** One queued glass block: shatter when lava is in range, else soot when a source touches it. */
	static void check(ServerLevel level, BlockPos pos) {
		if (!level.hasChunkAt(pos)) return;
		BlockState state = level.getBlockState(pos);
		if (!isGlass(state)) return;
		if (lavaNear(level, pos)) {
			level.destroyBlock(pos, true);
			return;
		}
		if (touchesSource(level, pos)) soot(level, pos, state);
	}

	/** Turns a glass block or pane into dirty glass, unless it is waxed (row temperature #148) or holds another block. */
	private static void soot(ServerLevel level, BlockPos pos, BlockState state) {
		if (level.getBlockEntity(pos) != null || GlassMarks.waxed(level, pos)) return;
		boolean pane = state.is(GLASS_PANES);
		Block dirty = ForgeRegistries.BLOCKS.getValue(pane ? DIRTY_PANE : DIRTY_GLASS);
		if (dirty == null || dirty == Blocks.AIR || state.is(dirty)) return;
		level.setBlock(pos, copyShared(state, dirty.defaultBlockState()), Block.UPDATE_ALL);
	}

	/**
	 * A Create fan that smokes or blasts dirties the glass its air blows on (row temperature #148): once a second each
	 * block of the stream, and the one that ends it, with a chance of 1 in 8.
	 */
	public static void fan(ServerLevel level, BlockPos fan, Direction towards, int reach, java.util.function.IntPredicate hot) {
		if ((level.getGameTime() + fan.asLong()) % 20 != 0) return;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int i = 1; i <= reach; i++) {
			p.set(fan).move(towards, i);
			if (!level.hasChunkAt(p)) return;
			BlockState state = level.getBlockState(p);
			if (isGlass(state) && hot.test(i) && level.random.nextInt(8) == 0) soot(level, p.immutable(), state);
		}
	}

	static boolean isGlass(BlockState state) {
		return (state.is(GLASS) || state.is(GLASS_PANES)) && !state.is(HEAT_PROOF)
				&& state.getBlock().defaultDestroyTime() >= 0;
	}

	static boolean isLava(BlockState state) {
		return state.getFluidState().is(FluidTags.LAVA);
	}

	private static boolean lavaNear(ServerLevel level, BlockPos pos) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = -LAVA_RANGE; dx <= LAVA_RANGE; dx++) {
			for (int dy = -LAVA_RANGE; dy <= LAVA_RANGE; dy++) {
				for (int dz = -LAVA_RANGE; dz <= LAVA_RANGE; dz++) {
					p.setWithOffset(pos, dx, dy, dz);
					if (level.hasChunkAt(p) && isLava(level.getBlockState(p))) return true;
				}
			}
		}
		return false;
	}

	private static boolean touchesSource(ServerLevel level, BlockPos pos) {
		for (Direction d : Direction.values()) {
			BlockPos p = pos.relative(d);
			if (level.hasChunkAt(p) && level.getBlockState(p).is(SOOT_SOURCES)) return true;
		}
		return false;
	}

	/** Copies every property both states share (pane sides, waterlogged). */
	@SuppressWarnings({"unchecked", "rawtypes"})
	static BlockState copyShared(BlockState from, BlockState to) {
		for (Property prop : from.getProperties()) {
			if (to.hasProperty(prop)) to = to.setValue(prop, from.getValue(prop));
		}
		return to;
	}
}
