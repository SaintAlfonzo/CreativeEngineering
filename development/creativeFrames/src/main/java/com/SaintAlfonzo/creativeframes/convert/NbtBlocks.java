// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.convert;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Old blocks in a saved list of blocks with a palette: a structure template or schematic ({@code palette}, {@code blocks})
 * and a contraption ({@code Palette}, {@code BlockList}). Rewrites both lists in place; new states are added to the end of
 * the palette, so the entries of every other block keep their number. A door converts with its other half or not at all.
 */
public final class NbtBlocks {

	private NbtBlocks() {}

	/** @param old ids to convert; {@code log} gets the old id and the reason (null: converted) of each */
	public static int template(CompoundTag tag, Set<String> old, FrameConverter.Env env, BiConsumer<String, String> log) {
		// a template with several palettes picks one at random: left as it is
		if (!tag.contains("palette", Tag.TAG_LIST) || tag.contains("palettes", Tag.TAG_LIST)) return 0;
		return list(tag.getList("palette", Tag.TAG_COMPOUND), tag.getList("blocks", Tag.TAG_COMPOUND), "state", "nbt", b -> {
			ListTag p = b.getList("pos", Tag.TAG_INT);
			return new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2));
		}, old, env, log);
	}

	public static int contraption(CompoundTag tag, Set<String> old, FrameConverter.Env env, BiConsumer<String, String> log) {
		CompoundTag blocks = tag.getCompound("Blocks");
		if (!blocks.contains("Palette", Tag.TAG_LIST)) return 0;
		return list(blocks.getList("Palette", Tag.TAG_COMPOUND), blocks.getList("BlockList", Tag.TAG_COMPOUND), "State", "Data",
				b -> BlockPos.of(b.getLong("Pos")), old, env, log);
	}

	public static boolean hasOld(ListTag palette, Set<String> old) {
		for (int i = 0; i < palette.size(); i++) if (old.contains(palette.getCompound(i).getString("Name"))) return true;
		return false;
	}

	private static int list(ListTag palette, ListTag blocks, String stateKey, String dataKey, Function<CompoundTag, BlockPos> pos,
							Set<String> old, FrameConverter.Env env, BiConsumer<String, String> log) {
		if (!hasOld(palette, old)) return 0;
		int size = palette.size();
		Map<BlockPos, FrameConverter.Result> doors = new HashMap<>();
		Map<BlockPos, CompoundTag> doorEntries = new HashMap<>();
		Map<CompoundTag, Integer> added = new HashMap<>();
		int n = 0;
		for (int i = 0; i < blocks.size(); i++) {
			CompoundTag block = blocks.getCompound(i);
			int state = block.getInt(stateKey);
			if (state < 0 || state >= size) continue;
			CompoundTag saved = palette.getCompound(state);
			String id = saved.getString("Name");
			if (!old.contains(id)) continue;
			CompoundTag data = block.contains(dataKey, Tag.TAG_COMPOUND) ? block.getCompound(dataKey) : null;
			FrameConverter.Result r = FrameConverter.convert(id, properties(saved), data, env);
			if (FrameConverter.isDoor(id)) {
				doors.put(pos.apply(block), r);
				doorEntries.put(pos.apply(block), block);
				continue;
			}
			log.accept(id, r.reason());
			if (!r.converted()) continue;
			write(palette, block, stateKey, dataKey, r, added);
			n++;
		}
		for (Map.Entry<BlockPos, FrameConverter.Result> e : doors.entrySet()) {
			FrameConverter.Result r = e.getValue();
			FrameConverter.Result other = doors.get("lower".equals(r.converted() ? r.state().get("half") : null) ? e.getKey().above() : e.getKey().below());
			boolean pair = r.converted() && other != null && other.converted() && other.id().equals(r.id())
					&& !Objects.equals(other.state().get("half"), r.state().get("half"));
			log.accept("a door half", pair ? null : r.converted() ? "the other door half stays" : r.reason());
			if (!pair) continue;
			write(palette, doorEntries.get(e.getKey()), stateKey, dataKey, r, added);
			n++;
		}
		return n;
	}

	private static void write(ListTag palette, CompoundTag block, String stateKey, String dataKey, FrameConverter.Result r, Map<CompoundTag, Integer> added) {
		CompoundTag state = state(r.id(), r.state());
		Integer index = added.get(state);
		if (index == null) {
			index = palette.size();
			palette.add(state);
			added.put(state, index);
		}
		block.putInt(stateKey, index);
		block.put(dataKey, r.data());
	}

	/** Properties of a saved block state. */
	public static Map<String, String> properties(CompoundTag state) {
		CompoundTag saved = state.getCompound("Properties");
		Map<String, String> out = new TreeMap<>();
		for (String key : saved.getAllKeys()) out.put(key, saved.getString(key));
		return out;
	}

	public static CompoundTag state(String id, Map<String, String> properties) {
		CompoundTag out = new CompoundTag();
		out.putString("Name", id);
		if (!properties.isEmpty()) {
			CompoundTag p = new CompoundTag();
			properties.forEach(p::putString);
			out.put("Properties", p);
		}
		return out;
	}
}
