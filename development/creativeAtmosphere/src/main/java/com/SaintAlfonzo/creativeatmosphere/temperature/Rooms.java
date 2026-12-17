// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Rooms and roofs (feature_writeup/design_temperature_rooms.md, row temperature #136; numbers in {@link RoomRules}):
 * players, mobs and kegs in an enclosed space of the Overworld feel the outside value without weather, time of day,
 * depth and the daily fluctuation, pulled toward comfortable, with the heaters and coolers of the room spread over its
 * air. Under a roof that is no room only the smaller pull counts.
 *
 * A room is found on demand by filling the air from the position. Solid faces (of partial blocks too), doors and
 * trapdoors open or closed, glass blocks and panes close it; leaves do not. More than roomMaxAir blocks, or a block of
 * it open to the sky, means no room. What was found, rooms and open spaces, is kept until a block in or around it
 * changes or it gets old; nothing is saved. Server thread only.
 *
 * Cost with big rooms (CA-30): a space that is too big is looked at again after a minute only, a fill that meets a known
 * open space stops there, and mobs and kegs wait for a later tick once a tick has filled FILL_BUDGET blocks.
 */
public final class Rooms {

	private Rooms() {}

	/** Open and too big spaces are looked at again after this many ticks, rooms nobody asked for are dropped, all are refilled. */
	private static final int OPEN_LIFE = 200, BIG_LIFE = 1200, IDLE = 1200, LIFE = 12000, SWEEP = 200, SOURCES_EVERY = 20;
	/** Blocks filled in one tick after which a mob or keg waits; open spaces chained to each other at most. */
	private static final int FILL_BUDGET = 12000, CHAIN = 8;
	private static final byte ALL = 63;

	/** A heater or cooler that is no plain source block (Cold Sweat's Hearth, Boiler and Icebox; its bridge sets it). */
	public interface Machine {
		/** {worth in points, own temperature, blocks of air it fills whole}, {} for one that does nothing now, null for any other block entity. */
		double @Nullable [] of(BlockEntity be, double outside, TempParams p);
	}

	@Nullable public static volatile Machine machine;

	private static final Map<Level, Index> INDEX = new WeakHashMap<>();
	/** Closed faces by state, a bit per direction; states whose shape depends on the place are not kept. */
	private static final Map<BlockState, Byte> FACES = new IdentityHashMap<>();

	private static final class Index {
		final Long2ObjectOpenHashMap<Region> cells = new Long2ObjectOpenHashMap<>();
		final Long2ObjectOpenHashMap<List<Region>> shells = new Long2ObjectOpenHashMap<>();
		final List<Region> all = new ArrayList<>();
		long swept, tick;
		/** Blocks filled in {@code tick}. */
		int filled;
	}

	/** One filled space. */
	public static final class Region {
		final boolean room;
		final LongOpenHashSet cells, shell;
		final long born;
		long used, sourcesAt = Long.MIN_VALUE;
		/** Blocks in or around the room that can be a source in some state. */
		final LongOpenHashSet candidates = new LongOpenHashSet();
		/** The chunks of a room (as ChunkPos longs), whose block entities may heat it. */
		long[] chunks = {};
		/** No room because of its size alone. */
		boolean big;
		/** No room because it leads into this known open space; {@code chain} such steps in a row. */
		@Nullable Region into;
		int chain;
		boolean gone;
		double[] worth = new double[8], cap = new double[8];
		int count;
		/** A Hearth, Boiler or Icebox stands here: it heats the room in place of its own effect (D6). */
		boolean thermal;
		double outside;

		Region(boolean room, LongOpenHashSet cells, LongOpenHashSet shell, long now) {
			this.room = room;
			this.cells = cells;
			this.shell = shell;
			this.born = this.used = now;
		}

		public int air() {
			return cells.size();
		}

		public int sources() {
			return count;
		}

		void add(double w, double c) {
			if (count == worth.length) {
				worth = java.util.Arrays.copyOf(worth, count * 2);
				cap = java.util.Arrays.copyOf(cap, count * 2);
			}
			worth[count] = w;
			cap[count++] = c;
		}
	}

	static void onConfig() {
		INDEX.clear();
		FACES.clear();
	}

	// ── readings ──────────────────────────────────────────────────

	/**
	 * {@code r} as a creature at {@code pos} feels it: the room's value, the roof's pull, or {@code r} itself. In a room
	 * {@link WorldTemperature.Reading#room} is set and the sources of the room are in the value already. {@code soon}
	 * false: a space not known yet may read as open when this tick has filled enough.
	 */
	public static WorldTemperature.Reading apply(Level level, BlockPos pos, WorldTemperature.Reading r, boolean soon) {
		HeatParams h = BlockHeat.heat();
		if (!h.rooms || r.inputs == null || !(level instanceof ServerLevel server) || level.dimension() != Level.OVERWORLD
				|| !server.getServer().isSameThread()) return r;
		TempParams p = WorldTemperature.params();
		Region room = find(server, pos, h, soon);
		if (room == null) {
			if (r.inputs.sky || r.breakdown.underground || !roofed(level, pos)) return r;
			double before = r.breakdown.total, v = RoomRules.comfort(before, h.roofLevels, p);
			if (v == before) return r;
			WorldTemperature.Reading out = r.copy();
			out.breakdown.roof = v - before;
			out.breakdown.total = v;
			out.breakdown.raw = v;
			return out;
		}
		TempCurves.Breakdown b = TempCurves.overworld(TempCurves.indoors(r.inputs, p), p);
		double outside = b.total;
		sources(server, room, outside, p, h);
		double calm = RoomRules.comfort(outside, h.roomLevels, p), heat = RoomRules.heat(calm, room.worth, room.cap, room.count);
		double v = RoomRules.room(outside, room.worth, room.cap, room.count, p, h);
		WorldTemperature.Reading out = r.copy();
		out.room = room;
		out.breakdown = b;
		b.source = "room";
		b.heat = heat;
		b.roof = v - outside - heat;
		b.total = TempScale.clamp(v);
		b.raw = v;
		return out;
	}

	/** The room at {@code pos}, or null; {@code soon} as in {@link #apply}. */
	@Nullable
	public static Region at(Level level, BlockPos pos, boolean soon) {
		HeatParams h = BlockHeat.heat();
		if (!h.rooms || !(level instanceof ServerLevel server) || level.dimension() != Level.OVERWORLD
				|| !server.getServer().isSameThread()) return null;
		return find(server, pos, h, soon);
	}

	/** A Hearth, Boiler or Icebox heats the room at {@code pos}, so its own effect stays away there (D6). */
	public static boolean heatedByMachine(Level level, BlockPos pos) {
		Region r = at(level, pos, true);
		return r != null && r.thermal;
	}

	/** The keg's place: its own cell, or the first open one beside a keg that fills its cell. */
	static BlockPos beside(Level level, BlockPos pos) {
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
		if (chunk == null || faces(level, pos, chunk.getBlockState(pos)) != ALL) return pos;
		for (Direction d : new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
			BlockPos q = pos.relative(d);
			LevelChunk c = level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4);
			if (c != null && faces(level, q, c.getBlockState(q)) != ALL) return q;
		}
		return pos;
	}

	/** Something other than leaves is above. */
	private static boolean roofed(Level level, BlockPos pos) {
		return pos.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
	}

	// ── finding ───────────────────────────────────────────────────

	@Nullable
	private static Region find(ServerLevel level, BlockPos pos, HeatParams h, boolean soon) {
		if (!roofed(level, pos)) return null;
		long now = level.getGameTime();
		Index ix = INDEX.computeIfAbsent(level, k -> new Index());
		if (now - ix.swept >= SWEEP || now < ix.swept) sweep(ix, now);
		Region r = ix.cells.get(pos.asLong());
		if (r != null && !old(r, now)) {
			r.used = now;
			return r.room ? r : null;
		}
		if (ix.tick != now) {
			ix.tick = now;
			ix.filled = 0;
		}
		if (!soon && ix.filled >= FILL_BUDGET) return r != null && r.room ? r : null;
		if (r != null) drop(ix, r);
		r = fill(level, ix, pos, now, h);
		if (r == null) return null;
		ix.filled += r.air();
		ix.all.add(r);
		for (LongIterator it = r.cells.iterator(); it.hasNext(); ) ix.cells.put(it.nextLong(), r);
		if (r.room) {
			for (LongIterator it = r.shell.iterator(); it.hasNext(); ) ix.shells.computeIfAbsent(it.nextLong(), k -> new ArrayList<>(2)).add(r);
		}
		return r.room ? r : null;
	}

	private static boolean old(Region r, long now) {
		return r.gone || now < r.born || now - r.born >= (r.room ? LIFE : r.big ? BIG_LIFE : OPEN_LIFE) || r.room && now - r.used >= IDLE
				|| r.into != null && old(r.into, now);
	}

	private static void sweep(Index ix, long now) {
		ix.swept = now;
		for (Region r : new ArrayList<>(ix.all)) if (old(r, now)) drop(ix, r);
	}

	private static void drop(Index ix, Region r) {
		r.gone = true;
		ix.all.remove(r);
		for (LongIterator it = r.cells.iterator(); it.hasNext(); ) {
			long k = it.nextLong();
			if (ix.cells.get(k) == r) ix.cells.remove(k);
		}
		if (!r.room) return;
		for (LongIterator it = r.shell.iterator(); it.hasNext(); ) {
			long k = it.nextLong();
			List<Region> l = ix.shells.get(k);
			if (l != null && l.remove(r) && l.isEmpty()) ix.shells.remove(k);
		}
	}

	/** The space around {@code start}; null where the start itself is closed on every side. */
	@Nullable
	private static Region fill(ServerLevel level, Index ix, BlockPos start, long now, HeatParams h) {
		LongOpenHashSet cells = new LongOpenHashSet(), shell = new LongOpenHashSet(), candidates = new LongOpenHashSet();
		LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
		BlockPos.MutableBlockPos a = new BlockPos.MutableBlockPos(), b = new BlockPos.MutableBlockPos();
		LevelChunk chunk = level.getChunkSource().getChunkNow(start.getX() >> 4, start.getZ() >> 4);
		if (chunk == null || faces(level, start, chunk.getBlockState(start)) == ALL) return null;
		cells.add(start.asLong());
		queue.enqueue(start.asLong());
		boolean open = false, big = false;
		Region into = null;
		while (!queue.isEmpty() && !open) {
			long at = queue.dequeueLong();
			a.set(at);
			LevelChunk ca = chunk(level, chunk, a);
			if (ca == null || a.getY() > ca.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a.getX() & 15, a.getZ() & 15)
					|| level.isOutsideBuildHeight(a)) {
				open = true;
				break;
			}
			chunk = ca;
			BlockState sa = ca.getBlockState(a);
			if (BlockHeat.candidate(sa)) candidates.add(at);
			byte fa = faces(level, a, sa);
			for (Direction d : Direction.values()) {
				if ((fa >> d.ordinal() & 1) != 0) continue;
				b.setWithOffset(a, d);
				long to = b.asLong();
				if (cells.contains(to)) continue;
				LevelChunk cb = chunk(level, ca, b);
				if (cb == null) {
					open = true;
					break;
				}
				BlockState sb = cb.getBlockState(b);
				byte fb = faces(level, b, sb);
				if ((fb >> d.getOpposite().ordinal() & 1) != 0) {
					if (shell.add(to) && BlockHeat.candidate(sb)) candidates.add(to);
					continue;
				}
				// air of a known open space: this one is open too
				Region known = ix.cells.get(to);
				if (known != null && !known.room && known.chain < CHAIN && !old(known, now)) {
					into = known;
					open = true;
					break;
				}
				cells.add(to);
				queue.enqueue(to);
				if (cells.size() > h.roomMaxAir) {
					open = big = true;
					break;
				}
			}
		}
		Region r = new Region(!open, cells, shell, now);
		if (!open) {
			r.candidates.addAll(candidates);
			LongOpenHashSet chunks = new LongOpenHashSet();
			for (LongIterator it = shell.iterator(); it.hasNext(); ) {
				long k = it.nextLong();
				chunks.add(net.minecraft.world.level.ChunkPos.asLong(BlockPos.getX(k) >> 4, BlockPos.getZ(k) >> 4));
			}
			r.chunks = chunks.toLongArray();
		}
		r.big = big || into != null && into.big;
		r.into = into;
		r.chain = into == null ? 0 : into.chain + 1;
		return r;
	}

	@Nullable
	private static LevelChunk chunk(Level level, LevelChunk last, BlockPos pos) {
		int x = pos.getX() >> 4, z = pos.getZ() >> 4;
		return last.getPos().x == x && last.getPos().z == z ? last : level.getChunkSource().getChunkNow(x, z);
	}

	/** The closed faces of a block (D5): doors, trapdoors and panes of glass close their whole cell, leaves nothing. */
	private static byte faces(Level level, BlockPos pos, BlockState state) {
		if (state.isAir()) return 0;
		Byte known = FACES.get(state);
		if (known != null) return known;
		byte f = 0;
		if (state.getBlock() instanceof DoorBlock || state.getBlock() instanceof TrapDoorBlock || pane(state)) f = ALL;
		else if (!(state.getBlock() instanceof LeavesBlock)) {
			for (Direction d : Direction.values()) if (state.isFaceSturdy(level, pos, d)) f |= 1 << d.ordinal();
		}
		if (!state.getBlock().hasDynamicShape()) FACES.put(state, f);
		return f;
	}

	private static boolean pane(BlockState state) {
		if (!(state.getBlock() instanceof IronBarsBlock)) return false;
		var id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
		return id != null && id.getPath().contains("glass");
	}

	// ── changes ───────────────────────────────────────────────────

	/** Every block change (LevelChunkPassMixin): a room whose shape may differ now is forgotten, its sources are read again. */
	public static void blockChanged(LevelChunk chunk, BlockPos pos, BlockState old, BlockState now) {
		if (INDEX.isEmpty() || !(chunk.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
				|| !level.getServer().isSameThread()) return;
		Index ix = INDEX.get(level);
		if (ix == null || ix.all.isEmpty()) return;
		long key = pos.asLong();
		Region in = ix.cells.get(key);
		List<Region> around = ix.shells.get(key);
		if (in == null && around == null) return;
		boolean same = faces(level, pos, old) == faces(level, pos, now);
		if (in != null) touched(ix, in, key, same, now);
		if (around != null) for (Region r : new ArrayList<>(around)) touched(ix, r, key, same, now);
	}

	private static void touched(Index ix, Region r, long key, boolean same, BlockState now) {
		if (!same) {
			drop(ix, r);
			return;
		}
		if (BlockHeat.candidate(now)) r.candidates.add(key);
		r.sourcesAt = Long.MIN_VALUE;
	}

	/** Reads the room's sources again when they are due: blocks, machines and tanks, the Hearth kind. */
	private static void sources(ServerLevel level, Region r, double outside, TempParams p, HeatParams h) {
		long now = level.getGameTime();
		if (r.sourcesAt != Long.MIN_VALUE && now - r.sourcesAt < SOURCES_EVERY && now >= r.sourcesAt && Math.abs(outside - r.outside) < 0.5) return;
		r.sourcesAt = now;
		r.outside = outside;
		r.count = 0;
		r.thermal = false;
		if (!BlockHeat.sourcesOn()) return;
		double c = TempScale.comfortableCenter(p), spread = RoomRules.spread(r.air(), h.roomFullAir);
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (LongIterator it = r.candidates.iterator(); it.hasNext(); ) {
			m.set(it.nextLong());
			LevelChunk chunk = level.getChunkSource().getChunkNow(m.getX() >> 4, m.getZ() >> 4);
			if (chunk == null) continue;
			double t = BlockHeat.sourceTemp(chunk.getBlockState(m), h);
			if (!Double.isNaN(t) && Math.abs(t - c) > 0.5) r.add((t - c) * spread, t);
		}
		boolean machines = com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig.TEMPERATURE.heat.machines.get();
		Machine hook = machine;
		for (long k : r.chunks) {
			LevelChunk chunk = level.getChunkSource().getChunkNow(net.minecraft.world.level.ChunkPos.getX(k), net.minecraft.world.level.ChunkPos.getZ(k));
			if (chunk == null) continue;
			for (Iterator<BlockEntity> bes = chunk.getBlockEntities().values().iterator(); bes.hasNext(); ) {
				BlockEntity be = bes.next();
				if (be.isRemoved() || !touches(chunk, r, be)) continue;
				double[] own = hook == null ? null : hook.of(be, outside, p);
				if (own != null) {
					r.thermal = true;
					if (own.length == 3) r.add(own[0] * RoomRules.spread(r.air(), own[2]), own[1]);
					continue;
				}
				double[] tw = machines ? FluidHeat.blockEntity(be, h) : null;
				if (tw != null && Math.abs(tw[0] - c) > 0.5) r.add((tw[0] - c) * Math.min(1, tw[1]) * spread, tw[0]);
			}
		}
	}

	/** The block entity stands in or around the room, or inside a machine whose outer blocks do. */
	private static boolean touches(LevelChunk chunk, Region r, BlockEntity be) {
		BlockPos p = be.getBlockPos();
		long k = p.asLong();
		if (r.cells.contains(k) || r.shell.contains(k)) return true;
		for (Direction d : Direction.values()) {
			BlockPos q = p.relative(d);
			if (r.shell.contains(q.asLong()) && q.getX() >> 4 == p.getX() >> 4 && q.getZ() >> 4 == p.getZ() >> 4
					&& chunk.getBlockState(q).is(be.getBlockState().getBlock())) return true;
		}
		return false;
	}

	/** The faces where the room ends, for the particles of /elementstemp room: cell and direction, at most {@code most}. */
	static List<net.minecraft.world.phys.Vec3> outline(Region r, int most) {
		List<net.minecraft.world.phys.Vec3> out = new ArrayList<>();
		BlockPos.MutableBlockPos a = new BlockPos.MutableBlockPos();
		for (LongIterator it = r.cells.iterator(); it.hasNext(); ) {
			a.set(it.nextLong());
			for (Direction d : Direction.values()) {
				if (r.cells.contains(BlockPos.offset(a.asLong(), d))) continue;
				out.add(new net.minecraft.world.phys.Vec3(a.getX() + 0.5 + 0.45 * d.getStepX(), a.getY() + 0.5 + 0.45 * d.getStepY(),
						a.getZ() + 0.5 + 0.45 * d.getStepZ()));
			}
		}
		if (out.size() <= most) return out;
		List<net.minecraft.world.phys.Vec3> some = new ArrayList<>(most);
		for (int i = 0; i < most; i++) some.add(out.get((int) ((long) i * out.size() / most)));
		return some;
	}
}
