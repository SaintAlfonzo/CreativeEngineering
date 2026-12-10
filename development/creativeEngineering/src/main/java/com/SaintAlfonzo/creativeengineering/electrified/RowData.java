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
 * it no longer fits, and otherwise bakes the row's makeup again (R102: which blocks are open and hinged, on which side),
 * which {@link Rows} turns into the live, dead and cut parts of the row.
 */
final class RowData extends SavedData {

	private static final String NAME = "creativeengineering_electrified";

	private final Set<Row> rows = new LinkedHashSet<>();
	/** Every block of a row and the two positions at its ends. */
	private final Long2ObjectMap<List<Row>> index = new Long2ObjectOpenHashMap<>();
	/** Baked makeup of each row ({@link RowRules#flow}), by index; not saved, baked again on first use. */
	private final java.util.Map<Row, byte[]> makeups = new java.util.HashMap<>();
	/** Pylon blocks placed or changed since the last tick. */
	private final Set<BlockPos> changedPylons = new HashSet<>();
	/** Connectors whose row to a pylon was hammered free: the pylon scan skips them until they are hammered again (R80). */
	private final Set<BlockPos> freed = new HashSet<>();
	/** Connector ends that were embedded or freed since the last tick: their wires move ({@link Embeds}). */
	private final Set<BlockPos> changedEnds = new HashSet<>();

	static RowData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(RowData::load, RowData::new, NAME);
	}

	private static RowData load(CompoundTag tag) {
		RowData data = new RowData();
		for (Tag row : tag.getList("rows", Tag.TAG_COMPOUND)) data.put(Row.load((CompoundTag) row));
		for (long pos : tag.getLongArray("freed")) data.freed.add(BlockPos.of(pos));
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag list = new ListTag();
		for (Row row : rows) list.add(row.save());
		tag.put("rows", list);
		tag.putLongArray("freed", freed.stream().mapToLong(BlockPos::asLong).toArray());
		return tag;
	}

	Collection<Row> rows() {
		return rows;
	}

	boolean idle() {
		return rows.isEmpty() && changedPylons.isEmpty() && changedEnds.isEmpty();
	}

	private void put(Row row) {
		if (!rows.add(row)) return;
		for (int i = -1; i <= row.length(); i++) index.computeIfAbsent(row.at(i).asLong(), k -> new ArrayList<>(2)).add(row);
		endsChanged(row);
	}

	private void endsChanged(Row row) {
		if (row.pylon()) return;
		changedEnds.add(row.startEnd());
		changedEnds.add(row.farEnd());
	}

	/** The connector ends embedded or freed since the last call. */
	Set<BlockPos> takeChangedEnds() {
		if (changedEnds.isEmpty()) return Set.of();
		Set<BlockPos> taken = Set.copyOf(changedEnds);
		changedEnds.clear();
		return taken;
	}

	/** True when the connector at {@code pos} is an end of a row: drawn sunk into the row's end block. Reads no blocks. */
	boolean embedded(BlockPos pos) {
		return !endingAt(pos).isEmpty();
	}

	/** Every connector end of a row (not a pylon). */
	List<BlockPos> embeddedEnds(Level level) {
		List<BlockPos> ends = new ArrayList<>();
		for (Row row : rows) {
			if (row.pylon()) continue;
			for (BlockPos end : new BlockPos[] {row.startEnd(), row.farEnd()}) {
				if (level.isLoaded(end) && !(level.getBlockState(end).getBlock() instanceof PylonBlock)) ends.add(end);
			}
		}
		return ends;
	}

	boolean freed(BlockPos connector) {
		return freed.contains(connector);
	}

	/** Marks or clears a connector whose row to a pylon was hammered free. */
	void setFreed(BlockPos connector, boolean free) {
		if (free ? freed.add(connector.immutable()) : freed.remove(connector)) setDirty();
	}

	void add(Row row) {
		put(row);
		setDirty();
	}

	/** Adds a row and bakes its makeup (R102). */
	void add(Level level, Row row) {
		if (rows.contains(row)) return;
		add(row);
		makeups.put(row, bake(level, row));
	}

	void remove(Row row) {
		if (!rows.remove(row)) return;
		makeups.remove(row);
		for (int i = -1; i <= row.length(); i++) {
			List<Row> here = index.get(row.at(i).asLong());
			here.remove(row);
			if (here.isEmpty()) index.remove(row.at(i).asLong());
		}
		endsChanged(row);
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
				} else if (!row.metal().equals(Conductors.metal(now, row.dir().getAxis()))) {
					remove(row);
				} else {
					// a door, trapdoor or gate toggled, or a block of the same metal swapped: bake the makeup again (R102)
					byte[] makeup = bake(level, row);
					makeup[row.dir().getAxis().choose(pos.getX(), pos.getY(), pos.getZ())
							- row.dir().getAxis().choose(row.first().getX(), row.first().getY(), row.first().getZ())] =
							Conductors.makeup(level, pos, now, row.dir().getAxis());
					makeups.put(row, makeup);
				}
			}
		}
		if (now.getBlock() instanceof PylonBlock) changedPylons.add(pos.immutable());
		// a freed connector that is gone, or turned, loses its mark
		if (freed.contains(pos) && !WirePower.connector(now)) setFreed(pos, false);
	}

	/** The makeup of {@code row} (R102), baked from the level when the row has none yet. */
	byte[] makeup(Level level, Row row) {
		byte[] makeup = makeups.get(row);
		if (makeup == null && rows.contains(row)) makeups.put(row, makeup = bake(level, row));
		return makeup != null ? makeup : bake(level, row);
	}

	private static byte[] bake(Level level, Row row) {
		byte[] makeup = new byte[row.length()];
		if (row.pylon()) return makeup;
		for (int i = 0; i < makeup.length; i++) {
			BlockPos pos = row.at(i);
			makeup[i] = Conductors.makeup(level, pos, level.getBlockState(pos), row.dir().getAxis());
		}
		return makeup;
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
		Direction.Axis axis = dir.getAxis();
		String metal = Conductors.metal(level.getBlockState(start), axis);
		if (metal == null) return null;
		int max = ElectrifiedConfig.maxLength(metal);
		// a fence gate across the row has no metal here, so the row ends short of its far end and is not made (R104)
		int length = RowRules.length(i -> level.isLoaded(start.relative(dir, i)) ? Conductors.metal(level.getBlockState(start.relative(dir, i)), axis) : null, max);
		if (length > max || !level.isLoaded(start.relative(dir, length)) || endTier(level, start.relative(dir, length), dir.getOpposite()) != tier) return null;
		Direction positive = Direction.get(Direction.AxisDirection.POSITIVE, dir.getAxis());
		return new Row(dir == positive ? start : start.relative(dir, length - 1), positive, length, tier, metal);
	}
}
