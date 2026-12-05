// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The rows and pylons of one dimension. Nothing in a row ticks: a block change inside a row or at its ends drops it when
 * it no longer fits, and an open door only breaks the circuit, which {@link Rows} reads from the block states.
 */
final class RowData extends SavedData {

	private static final String NAME = "creativeengineering_electrified";

	private final Set<Row> rows = new LinkedHashSet<>();
	/** Every block of a row and the two positions at its ends. */
	private final Long2ObjectMap<List<Row>> index = new Long2ObjectOpenHashMap<>();
	/** Pylon blocks placed or changed since the last tick. */
	private final Set<BlockPos> changedPylons = new HashSet<>();

	static RowData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(RowData::load, RowData::new, NAME);
	}

	private static RowData load(CompoundTag tag) {
		RowData data = new RowData();
		for (Tag row : tag.getList("rows", Tag.TAG_COMPOUND)) data.put(Row.load((CompoundTag) row));
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag list = new ListTag();
		for (Row row : rows) list.add(row.save());
		tag.put("rows", list);
		return tag;
	}

	Collection<Row> rows() {
		return rows;
	}

	boolean idle() {
		return rows.isEmpty() && changedPylons.isEmpty();
	}

	private void put(Row row) {
		if (!rows.add(row)) return;
		for (int i = -1; i <= row.length(); i++) index.computeIfAbsent(row.at(i).asLong(), k -> new ArrayList<>(2)).add(row);
	}

	void add(Row row) {
		put(row);
		setDirty();
	}

	void remove(Row row) {
		if (!rows.remove(row)) return;
		for (int i = -1; i <= row.length(); i++) {
			List<Row> here = index.get(row.at(i).asLong());
			here.remove(row);
			if (here.isEmpty()) index.remove(row.at(i).asLong());
		}
		setDirty();
	}

	/** Rows with {@code pos} as one of their blocks, not as an end. */
	List<Row> through(BlockPos pos) {
		List<Row> here = index.get(pos.asLong());
		if (here == null) return List.of();
		return here.stream().filter(r -> !pos.equals(r.startEnd()) && !pos.equals(r.farEnd())).toList();
	}

	/** Rows with the connector or pylon block at {@code pos} as an end. */
	List<Row> endingAt(BlockPos pos) {
		List<Row> here = index.get(pos.asLong());
		if (here == null) return List.of();
		return here.stream().filter(r -> !r.pylon() && (pos.equals(r.startEnd()) || pos.equals(r.farEnd()))).toList();
	}

	Row pylonAt(BlockPos pos) {
		for (Row row : through(pos)) if (row.pylon()) return row;
		return null;
	}

	/** Called for every block change in the dimension ({@code mixin/ServerLevelBlockChangeMixin}). */
	void changed(Level level, BlockPos pos, BlockState now) {
		List<Row> here = index.get(pos.asLong());
		if (here != null) {
			for (Row row : List.copyOf(here)) {
				if (row.pylon()) {
					// its length, ends or faces may differ now: built again at the end of the tick
					remove(row);
					changedPylons.add(row.first());
				} else if (pos.equals(row.startEnd())) {
					if (endTier(level, pos, row.dir()) != row.tier()) remove(row);
				} else if (pos.equals(row.farEnd())) {
					if (endTier(level, pos, row.dir().getOpposite()) != row.tier()) remove(row);
				} else if (!row.metal().equals(Conductors.metal(now))) {
					remove(row);
				}
			}
		}
		if (now.getBlock() instanceof PylonBlock) changedPylons.add(pos.immutable());
	}

	void rebuildPylons(Level level) {
		if (changedPylons.isEmpty()) return;
		for (BlockPos pos : List.copyOf(changedPylons)) {
			if (!level.isLoaded(pos)) continue;
			changedPylons.remove(pos);
			Row row = PylonBlock.find(level, pos);
			if (row == null) continue;
			for (Row old : List.copyOf(through(row.first()))) if (old.pylon() && !old.equals(row)) remove(old);
			add(row);
		}
	}

	/** Tier of the connector or pylon at {@code pos} that meets a row in direction {@code on}, 0 for neither. */
	static int endTier(Level level, BlockPos pos, Direction on) {
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof PylonBlock pylon) return PylonBlock.open(state, on) ? pylon.tier() : 0;
		return WirePower.tier(level, pos, on);
	}

	/** The row from {@code start} (its first block) in direction {@code dir}, or null when it does not reach an end of its tier. */
	static Row find(Level level, BlockPos start, Direction dir, int tier) {
		String metal = Conductors.metal(level.getBlockState(start));
		if (metal == null) return null;
		int max = ElectrifiedConfig.maxLength(metal);
		int length = RowRules.length(i -> level.isLoaded(start.relative(dir, i)) ? Conductors.metal(level.getBlockState(start.relative(dir, i))) : null, max);
		if (length > max || !level.isLoaded(start.relative(dir, length)) || endTier(level, start.relative(dir, length), dir.getOpposite()) != tier) return null;
		Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, dir.getAxis());
		return new Row(dir == positive ? start : start.relative(dir, length - 1), positive, length, tier, metal);
	}
}
