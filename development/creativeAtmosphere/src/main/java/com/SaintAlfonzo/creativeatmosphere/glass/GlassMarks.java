// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.glass;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

import org.jetbrains.annotations.Nullable;

/**
 * Glass a level remembers by position (row temperature #148): waxed glass, and the kind each frosted block turns back
 * into. A mark goes when its glass does.
 */
public final class GlassMarks extends SavedData {

	private static final String ID = "creativeatmosphere_glass";

	private final LongOpenHashSet waxed = new LongOpenHashSet();
	private final Long2ObjectOpenHashMap<ResourceLocation> frosted = new Long2ObjectOpenHashMap<>();

	static GlassMarks get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(GlassMarks::load, GlassMarks::new, ID);
	}

	private static GlassMarks load(CompoundTag tag) {
		GlassMarks m = new GlassMarks();
		for (long p : tag.getLongArray("waxed")) m.waxed.add(p);
		for (net.minecraft.nbt.Tag t : tag.getList("frosted", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
			CompoundTag c = (CompoundTag) t;
			ResourceLocation id = ResourceLocation.tryParse(c.getString("block"));
			if (id != null) for (long p : c.getLongArray("at")) m.frosted.put(p, id);
		}
		return m;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		tag.putLongArray("waxed", waxed.toLongArray());
		java.util.Map<ResourceLocation, LongOpenHashSet> kinds = new java.util.TreeMap<>();
		for (Long2ObjectMap.Entry<ResourceLocation> e : frosted.long2ObjectEntrySet()) {
			kinds.computeIfAbsent(e.getValue(), k -> new LongOpenHashSet()).add(e.getLongKey());
		}
		ListTag list = new ListTag();
		kinds.forEach((id, at) -> {
			CompoundTag c = new CompoundTag();
			c.putString("block", id.toString());
			c.putLongArray("at", at.toLongArray());
			list.add(c);
		});
		tag.put("frosted", list);
		return tag;
	}

	public static boolean waxed(ServerLevel level, BlockPos pos) {
		GlassMarks m = get(level);
		return !m.waxed.isEmpty() && m.waxed.contains(pos.asLong());
	}

	/** Sets or clears the wax; false when nothing changed. */
	static boolean wax(ServerLevel level, BlockPos pos, boolean on) {
		GlassMarks m = get(level);
		boolean changed = on ? m.waxed.add(pos.asLong()) : m.waxed.remove(pos.asLong());
		if (changed) m.setDirty();
		return changed;
	}

	static void frost(ServerLevel level, BlockPos pos, Block was) {
		GlassMarks m = get(level);
		m.frosted.put(pos.asLong(), ForgeRegistries.BLOCKS.getKey(was));
		m.setDirty();
	}

	/** The glass a frosted block was, or null when the frost was not ours. */
	@Nullable
	static Block under(ServerLevel level, BlockPos pos) {
		ResourceLocation id = get(level).frosted.get(pos.asLong());
		return id == null ? null : ForgeRegistries.BLOCKS.getValue(id);
	}

	/** The block at {@code pos} changed: marks of glass that is gone go. */
	static void changed(ServerLevel level, BlockPos pos, boolean glass, boolean frosty) {
		GlassMarks m = get(level);
		long p = pos.asLong();
		boolean dirty = !glass && m.waxed.remove(p);
		if (!frosty) dirty |= m.frosted.remove(p) != null;
		if (dirty) m.setDirty();
	}
}
