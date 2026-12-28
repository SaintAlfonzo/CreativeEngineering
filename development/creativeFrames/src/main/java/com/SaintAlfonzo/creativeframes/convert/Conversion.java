// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.convert;

import com.SaintAlfonzo.creativeframes.CreativeFrames;
import com.SaintAlfonzo.creativeframes.FramesConfig;
import com.SaintAlfonzo.creativeframes.table.FrameTable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkDataEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Old placed blocks change when their chunk loads. {@link ChunkDataEvent.Load} of a full chunk runs on the server thread, with
 * the sections built and the block entities not yet made from the same tag: the state goes straight into the section and the
 * saved block entity is rewritten in place, so nothing is removed, dropped or told to its neighbors. A chunk that is still
 * generating is converted when it loads as a full chunk. What stays and why is counted in the log.
 */
public final class Conversion {

	/**
	 * Placed blocks convert only once plants, torches and ladders keep their hold on the new blocks: plan step 3f (plant
	 * support, collision of slopes). Until then every old block stays (step6b_premises.md L6).
	 */
	public static final boolean READY = false;

	private static volatile Map<Block, String> old;
	private static volatile Set<String> oldIds;
	/** Reason -> number of blocks since the last report; {@code null} reasons are under "converted". */
	private static final Map<String, AtomicInteger> COUNTS = new ConcurrentHashMap<>();
	/** Positions to light again, per chunk, between its data event and its load event. */
	private static final Map<LevelChunk, List<BlockPos>> RELIGHT = java.util.Collections.synchronizedMap(new IdentityHashMap<>());

	private Conversion() {}

	public static boolean on() {
		return READY && FramesConfig.SPEC.isLoaded() && FramesConfig.CONVERT_BLOCKS.get();
	}

	/** Old blocks that are registered and whose new block is too. */
	static Map<Block, String> old() {
		Map<Block, String> m = old;
		if (m != null) return m;
		m = new IdentityHashMap<>();
		for (Map.Entry<String, String> e : FrameTable.get().converts().entrySet()) {
			ResourceLocation from = new ResourceLocation(e.getKey());
			if (ForgeRegistries.BLOCKS.containsKey(from) && ForgeRegistries.BLOCKS.containsKey(new ResourceLocation(e.getValue()))) {
				m.put(ForgeRegistries.BLOCKS.getValue(from), e.getKey());
			}
		}
		return old = m;
	}

	public static Set<String> oldIds() {
		Set<String> s = oldIds;
		return s != null ? s : (oldIds = Set.copyOf(old().values()));
	}

	public static void count(String id, String reason) {
		COUNTS.computeIfAbsent(reason == null ? "converted" : "left, " + reason + " (" + id + ")", k -> new AtomicInteger()).incrementAndGet();
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onChunkData(ChunkDataEvent.Load event) {
		if (!(event.getLevel() instanceof ServerLevel) || !(event.getChunk() instanceof LevelChunk chunk) || !on()) return;
		try {
			chunk(chunk, event.getData());
		} catch (RuntimeException e) {
			CreativeFrames.LOGGER.error("[creativeframes] chunk {}: conversion stopped, the rest of its old blocks stay", chunk.getPos(), e);
		}
	}

	private record Door(BlockState state, FrameConverter.Result result) {}

	private static void chunk(LevelChunk chunk, CompoundTag tag) {
		Map<Block, String> old = old();
		Map<BlockPos, CompoundTag> entries = null;
		Map<BlockPos, Door> doors = new HashMap<>();
		List<BlockPos> changed = new ArrayList<>();
		LevelChunkSection[] sections = chunk.getSections();
		for (int i = 0; i < sections.length; i++) {
			LevelChunkSection section = sections[i];
			if (section.hasOnlyAir() || !section.maybeHas(s -> old.containsKey(s.getBlock()))) continue;
			if (entries == null) entries = entries(tag);
			BlockPos origin = new BlockPos(chunk.getPos().getMinBlockX(), SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i)),
					chunk.getPos().getMinBlockZ());
			for (int c = 0; c < 4096; c++) {
				int x = c & 15, z = c >> 4 & 15, y = c >> 8;
				BlockState state = section.getBlockState(x, y, z);
				String id = old.get(state.getBlock());
				if (id == null) continue;
				BlockPos pos = origin.offset(x, y, z);
				FrameConverter.Result r = FrameConverter.convert(id, properties(state), entries.get(pos), GameEnv.INSTANCE);
				BlockState to = r.converted() ? state(r) : null;
				if (r.converted() && to == null) r = new FrameConverter.Result(null, null, null, "no such state: " + r.id() + r.state());
				if (FrameConverter.isDoor(id)) {
					doors.put(pos, new Door(to, r));
					continue;
				}
				count(id, r.reason());
				if (to != null) set(chunk, entries, pos, to, r, changed);
			}
		}
		for (Map.Entry<BlockPos, Door> e : doors.entrySet()) {
			Door door = e.getValue();
			boolean lower = door.state() != null && "lower".equals(door.result().state().get("half"));
			Door other = doors.get(lower ? e.getKey().above() : e.getKey().below());
			boolean pair = door.state() != null && other != null && other.state() != null && other.state().is(door.state().getBlock())
					&& !other.result().state().get("half").equals(door.result().state().get("half"));
			count("a door half", pair ? null : door.state() != null ? "the other door half stays" : door.result().reason());
			if (pair) set(chunk, entries, e.getKey(), door.state(), door.result(), changed);
		}
		if (changed.isEmpty()) return;
		chunk.setUnsaved(true);
		RELIGHT.put(chunk, changed);
	}

	private static void set(LevelChunk chunk, Map<BlockPos, CompoundTag> entries, BlockPos pos, BlockState to, FrameConverter.Result r, List<BlockPos> changed) {
		CompoundTag entry = entries.get(pos);
		if (entry != null) {
			CompoundTag data = r.data();
			for (String key : List.copyOf(entry.getAllKeys())) entry.remove(key);
			for (String key : data.getAllKeys()) entry.put(key, data.get(key));
		}
		chunk.getSection(chunk.getSectionIndex(pos.getY())).setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, to, false);
		changed.add(pos);
	}

	/** Saved block entities by position: the very tags the chunk makes its block entities from. */
	private static Map<BlockPos, CompoundTag> entries(CompoundTag tag) {
		Map<BlockPos, CompoundTag> out = new HashMap<>();
		ListTag list = tag.getList("block_entities", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag be = list.getCompound(i);
			out.put(new BlockPos(be.getInt("x"), be.getInt("y"), be.getInt("z")), be);
		}
		return out;
	}

	private static Map<String, String> properties(BlockState state) {
		Map<String, String> out = new TreeMap<>();
		for (Property<?> p : state.getProperties()) out.put(p.getName(), name(state, p));
		return out;
	}

	private static <T extends Comparable<T>> String name(BlockState state, Property<T> p) {
		return p.getName(state.getValue(p));
	}

	/** The answer as a block state; null when the block has no such property or value. */
	static BlockState state(FrameConverter.Result r) {
		ResourceLocation id = new ResourceLocation(r.id());
		if (!ForgeRegistries.BLOCKS.containsKey(id)) return null;
		BlockState state = ForgeRegistries.BLOCKS.getValue(id).defaultBlockState();
		if (state.is(Blocks.AIR)) return null;
		for (Map.Entry<String, String> e : r.state().entrySet()) {
			Property<?> p = state.getBlock().getStateDefinition().getProperty(e.getKey());
			state = p == null ? null : with(state, p, e.getValue());
			if (state == null) return null;
		}
		return state;
	}

	private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> p, String value) {
		return p.getValue(value).map(v -> state.setValue(p, v)).orElse(null);
	}

	/** Light: the new blocks may let through or give off light the old ones did not. */
	@SubscribeEvent
	public static void onChunkLoad(ChunkEvent.Load event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) return;
		List<BlockPos> changed = RELIGHT.remove(chunk);
		if (changed != null) for (BlockPos pos : changed) level.getChunkSource().getLightEngine().checkBlock(pos);
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && !COUNTS.isEmpty() && event.getServer().getTickCount() % 200 == 0) report();
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		report();
		RELIGHT.clear();
	}

	private static void report() {
		if (COUNTS.isEmpty()) return;
		Map<String, Integer> now = new TreeMap<>();
		for (String key : List.copyOf(COUNTS.keySet())) {
			AtomicInteger n = COUNTS.remove(key);
			if (n != null) now.put(key, n.get());
		}
		CreativeFrames.LOGGER.info("[creativeframes] old framed blocks: {}", now);
	}
}
