// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Heat and cold sources (plan_cold_sweat.md 2.11; rows temperature #14, #16, #13 for tanks and pipes): one heat value
 * per block ({@code [temperature.sources] blocks}), lit / active / on blocks only while running, Create's Blaze Burner by its heat, soul
 * flames toward warm; tanks, pipes and Power Grid devices through {@link FluidHeat}; burning mobs and fueled furnace
 * minecarts. Worked out only between the target and the sources within reach, walls weakening the pull
 * ({@link HeatRules#applySources}); nothing is stored in the world.
 *
 * Cost (the radiant melting approach, melting.md): the chunk sections in reach are checked by palette first
 * ({@code LevelChunkSection.maybeHas} with a cached per-state flag), so a reading with no source block in reach costs
 * at most 8 palette checks plus one pass over the block entities of up to 4 chunks; only sections holding a source are
 * walked (11 x 11 x 11 at most), and only the nearest {@code maxSources} get a wall ray (at most 2 x reach block reads
 * each). Players reuse their reading while they stay in the same block ({@code cacheTicks}). Loaded chunks only.
 *
 * API: {@link #at} (the block's heat value), {@link #kegAt} (the same for a keg or wine rack), {@link #kegStep},
 * {@link #kegSpeed} (Brewin' and Chewin' calls the last three by reflection, BnCPackHeat), {@link #sourceTemp} (WTHIT),
 * {@link #scan}.
 */
public final class BlockHeat {

	private BlockHeat() {}

	/** Marker values of a rule. */
	private static final double SOUL = -1, BLAZE = -2, NONE = Double.NaN;

	private record Rule(@Nullable Block block, @Nullable TagKey<Block> tag, double value) {}

	private static volatile List<Rule> rules;
	/** Per state: the rule value (SOUL, BLAZE, a temperature) or NaN. Cleared with the config and tags. */
	private static final Map<BlockState, Double> STATES = new ConcurrentHashMap<>();
	/** Per player: the last reading. */
	private static final Map<java.util.UUID, Cached> CACHE = new ConcurrentHashMap<>();

	private record Cached(long pos, boolean water, long tick, Level level, double[] temps, double[] weights, boolean[] open, int count) {}

	public static void onConfig() {
		rules = null;
		STATES.clear();
		CACHE.clear();
	}

	/** Tags reloaded (join, /reload): rules may match other blocks. */
	public static void onTags() {
		STATES.clear();
		CACHE.clear();
	}

	public static void forget(java.util.UUID player) {
		CACHE.remove(player);
	}

	private static List<Rule> rules() {
		List<Rule> r = rules;
		if (r != null) return r;
		r = new ArrayList<>();
		List<String> bad = new ArrayList<>();
		List<? extends String> raw;
		try {
			raw = AtmosphereConfig.TEMPERATURE.heat.blocks.get();
		} catch (IllegalStateException notLoaded) {
			raw = HeatConfig.defaultBlocks();
		}
		for (String s : raw) {
			int eq = s.lastIndexOf('=');
			if (eq <= 0) {
				bad.add(s);
				continue;
			}
			String id = s.substring(0, eq).trim(), val = s.substring(eq + 1).trim();
			double v;
			if (val.equals("soul")) v = SOUL;
			else if (val.equals("blaze")) v = BLAZE;
			else {
				try {
					v = TempScale.clamp(Double.parseDouble(val));
				} catch (NumberFormatException e) {
					bad.add(s);
					continue;
				}
			}
			if (id.startsWith("#")) {
				ResourceLocation rl = ResourceLocation.tryParse(id.substring(1));
				if (rl == null) bad.add(s);
				else r.add(new Rule(null, TagKey.create(Registry.BLOCK_REGISTRY, rl), v));
			} else {
				ResourceLocation rl = ResourceLocation.tryParse(id);
				Block b = rl == null ? null : ForgeRegistries.BLOCKS.getValue(rl);
				// a missing mod's block reads as air: skipped quietly
				if (b != null && rl.equals(ForgeRegistries.BLOCKS.getKey(b))) r.add(new Rule(b, null, v));
				else if (rl == null) bad.add(s);
			}
		}
		if (!bad.isEmpty()) CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.sources] blocks: skipped {}", bad);
		rules = r;
		return r;
	}

	/** The rule value of a state (lit or not), or NaN. */
	private static double rule(BlockState state) {
		Double v = STATES.get(state);
		if (v != null) return v;
		double found = NONE;
		for (Rule r : rules()) {
			if (r.block != null ? state.is(r.block) : state.is(r.tag)) {
				found = r.value;
				break;
			}
		}
		STATES.put(state, found);
		return found;
	}

	/** Whether a state can be a source at all (the palette check). */
	static boolean candidate(BlockState state) {
		return !Double.isNaN(rule(state));
	}

	/**
	 * The temperature a block state pulls toward now, or NaN: unlit lit-blocks give nothing, a Blaze Burner by its heat
	 * (smouldering is idle, as the keg's rule), soul flames {@code soulTarget}.
	 */
	public static double sourceTemp(BlockState state, HeatParams h) {
		double v = rule(state);
		if (Double.isNaN(v)) return NONE;
		if (!running(state)) return NONE;
		if (v == SOUL) return h.soulTarget;
		if (v == BLAZE) return blaze(state);
		if (idleBlaze(state)) return NONE;
		return v;
	}

	/** Boolean running properties, as the keg's old count (BnCHeatSources): furnaces, IE machines, PneumaticCraft compressors. */
	private static final java.util.Set<String> RUNNING = java.util.Set.of("lit", "active", "on");

	/** False while any lit / active / on property is false (row brewin-port #2). */
	private static boolean running(BlockState state) {
		for (Property<?> prop : state.getProperties()) {
			if (prop instanceof net.minecraft.world.level.block.state.properties.BooleanProperty b
					&& RUNNING.contains(prop.getName()) && !state.getValue(b)) return false;
		}
		return true;
	}

	/** A blaze heater without fuel (blaze none or smouldering: Liquid Blaze Burner, Blaze Enchanter) under a numeric rule. */
	private static boolean idleBlaze(BlockState state) {
		for (Property<?> prop : state.getProperties()) {
			if (!prop.getName().equals("blaze")) continue;
			String v = String.valueOf(state.getValue(prop)).toLowerCase(java.util.Locale.ROOT);
			return v.equals("none") || v.equals("smouldering");
		}
		return false;
	}

	public static boolean soul(BlockState state) {
		return rule(state) == SOUL;
	}

	private static double blaze(BlockState state) {
		for (Property<?> prop : state.getProperties()) {
			if (!prop.getName().equals("blaze")) continue;
			String v = String.valueOf(state.getValue(prop)).toLowerCase(java.util.Locale.ROOT);
			return switch (v) {
				case "fading" -> 75;
				case "kindled" -> 82.5;
				case "seething" -> 95;
				default -> NONE; // none, smouldering (idle)
			};
		}
		return NONE;
	}

	// ── the reading ─────────────────────────────────────────────────────

	/** Sources found by one scan: their temperatures and weights, the first {@code count} filled. */
	public static final class Reading {
		public double[] temps = new double[16], weights = new double[16];
		/** No wall between the source and the target (CS-68: only these dry a player, row temperature #72). */
		public boolean[] open = new boolean[16];
		public int count;

		void add(double t, double w) {
			add(t, w, true);
		}

		void add(double t, double w, boolean clear) {
			if (count == temps.length) {
				temps = java.util.Arrays.copyOf(temps, count * 2);
				weights = java.util.Arrays.copyOf(weights, count * 2);
				open = java.util.Arrays.copyOf(open, count * 2);
			}
			temps[count] = t;
			weights[count] = w;
			open[count] = clear;
			count++;
		}
	}

	private record Found(BlockPos pos, double temp, double dist, double strength) {}

	/**
	 * Every source within reach of {@code target}. {@code water}: the target is water, so sources under it heat it
	 * through blocks at {@code belowWater} times (2.10).
	 */
	public static Reading scan(Level level, BlockPos target, boolean water, HeatParams h) {
		return scan(level, target, water, true, h);
	}

	/** {@code self} false: the target block itself is no source (a keg is not warmed by its own contents). */
	private static Reading scan(Level level, BlockPos target, boolean water, boolean self, HeatParams h) {
		Reading out = new Reading();
		if (!AtmosphereConfig.TEMPERATURE.heat.sources.get()) return out;
		int r = h.reach;
		int x0 = target.getX() - r, x1 = target.getX() + r, y0 = target.getY() - r, y1 = target.getY() + r,
				z0 = target.getZ() - r, z1 = target.getZ() + r;
		double reachSq = (r + 0.5) * (r + 0.5);
		List<Found> found = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) continue;
				for (int sy = Math.max(y0, level.getMinBuildHeight()) >> 4; sy <= Math.min(y1, level.getMaxBuildHeight() - 1) >> 4; sy++) {
					int idx = chunk.getSectionIndexFromSectionY(sy);
					if (idx < 0 || idx >= chunk.getSections().length) continue;
					LevelChunkSection sec = chunk.getSection(idx);
					if (sec.hasOnlyAir() || !sec.getStates().maybeHas(BlockHeat::candidate)) continue;
					int bx0 = Math.max(x0, cx << 4), bx1 = Math.min(x1, (cx << 4) + 15);
					int by0 = Math.max(y0, sy << 4), by1 = Math.min(y1, (sy << 4) + 15);
					int bz0 = Math.max(z0, cz << 4), bz1 = Math.min(z1, (cz << 4) + 15);
					for (int y = by0; y <= by1; y++) {
						for (int x = bx0; x <= bx1; x++) {
							for (int z = bz0; z <= bz1; z++) {
								BlockState s = sec.getBlockState(x & 15, y & 15, z & 15);
								if (!candidate(s)) continue;
								double t = sourceTemp(s, h);
								if (Double.isNaN(t)) continue;
								double dx = x - target.getX(), dy = y - target.getY(), dz = z - target.getZ();
								double d2 = dx * dx + dy * dy + dz * dz;
								if (d2 > reachSq || !self && d2 == 0) continue;
								found.add(new Found(new BlockPos(x, y, z), t, Math.sqrt(d2), 1));
							}
						}
					}
				}
				if (AtmosphereConfig.TEMPERATURE.heat.machines.get()) {
					for (BlockEntity be : chunk.getBlockEntities().values()) {
						BlockPos p = be.getBlockPos();
						double dx = p.getX() - target.getX(), dy = p.getY() - target.getY(), dz = p.getZ() - target.getZ();
						double d2 = dx * dx + dy * dy + dz * dz;
						if (d2 > reachSq || !self && d2 == 0 || be.isRemoved()) continue;
						double[] tw = FluidHeat.blockEntity(be, h);
						if (tw == null) continue;
						found.add(new Found(p, tw[0], Math.sqrt(d2), tw[1]));
					}
				}
			}
		}
		found.sort((a, b) -> Double.compare(a.dist, b.dist));
		int n = Math.min(found.size(), h.maxSources);
		for (int i = 0; i < n; i++) {
			Found f = found.get(i);
			double dist = f.dist, strength = f.strength;
			boolean below = water && f.pos.getY() < target.getY();
			int walls = below ? 0 : walls(level, f.pos, target);
			out.add(f.temp, HeatRules.weight(dist, walls, below, h) * strength, walls == 0);
		}
		if (AtmosphereConfig.TEMPERATURE.heat.entities.get()) {
			AABB box = new AABB(target).inflate(r);
			for (Entity e : level.getEntities((Entity) null, box, BlockHeat::hotEntity)) {
				double d = Math.sqrt(e.distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5));
				if (d > r + 0.5) continue;
				out.add(e.isOnFire() ? 90 : 75, HeatRules.weight(d, 0, false, h));
			}
		}
		return out;
	}

	private static boolean hotEntity(Entity e) {
		if (e.isOnFire() && !e.isSpectator()) return true;
		// a furnace minecart pushes only while it has fuel
		return e instanceof MinecartFurnace cart && (cart.xPush != 0 || cart.zPush != 0);
	}

	/** Full blocks on the line between the two block centers, ends excluded, at most 4. */
	static int walls(Level level, BlockPos from, BlockPos to) {
		double ax = from.getX() + 0.5, ay = from.getY() + 0.5, az = from.getZ() + 0.5;
		double bx = to.getX() + 0.5, by = to.getY() + 0.5, bz = to.getZ() + 0.5;
		double len = Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az));
		int steps = (int) Math.ceil(len * 2);
		int walls = 0;
		long last = from.asLong();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int i = 1; i < steps; i++) {
			double t = (double) i / steps;
			m.set(Math.floor(ax + (bx - ax) * t), Math.floor(ay + (by - ay) * t), Math.floor(az + (bz - az) * t));
			long key = m.asLong();
			if (key == last || key == to.asLong() || key == from.asLong()) continue;
			last = key;
			LevelChunk chunk = level.getChunkSource().getChunkNow(m.getX() >> 4, m.getZ() >> 4);
			if (chunk == null) continue;
			BlockState s = chunk.getBlockState(m);
			if (s.isCollisionShapeFullBlock(level, m) && ++walls >= 4) return walls;
		}
		return walls;
	}

	// ── readings ────────────────────────────────────────────────────────

	/**
	 * The block's heat value (2.11): the world temperature at {@code pos} with every source in reach, 0 to 100, or NaN
	 * when the pack temperature is off. Server or client thread; loaded chunks only.
	 */
	public static double at(Level level, BlockPos pos) {
		if (!WorldTemperature.enabled()) return Double.NaN;
		WorldTemperature.Reading r = WorldTemperature.felt(level, Rooms.beside(level, pos), false);
		return r.room != null ? r.total() : withSources(level, pos, r.total(), false);
	}

	/**
	 * {@link #at} for a keg or wine rack at {@code pos}: its own contents do not count, and outside a room one source
	 * beside it is enough for warm at a chilly or comfortable base, or for chilly at a comfortable one ({@link HeatRules#kegHeat}). Brewin' and Chewin's keg
	 * reads it every 80 ticks, Vinery's wine storage through BnCHeatSources.climate.
	 */
	public static double kegAt(Level level, BlockPos pos) {
		if (!WorldTemperature.enabled()) return Double.NaN;
		WorldTemperature.Reading felt = WorldTemperature.felt(level, Rooms.beside(level, pos), false);
		double base = felt.total();
		if (felt.room != null) return base;
		HeatParams h = heat();
		TempParams p = WorldTemperature.params();
		boolean nether = level.dimension() == Level.NETHER, end = level.dimension() == Level.END;
		if (!HeatRules.worthScanning(base, nether, end, 100, 0, p, h)) return base;
		Reading r = scan(level, pos, false, false, h);
		return HeatRules.kegHeat(base, r.temps, r.weights, r.count, nether, end, p, h);
	}

	/** {@code base} at {@code pos} after the sources in reach (2.11 skips included). */
	public static double withSources(Level level, BlockPos pos, double base, boolean water) {
		HeatParams h = heat();
		TempParams p = WorldTemperature.params();
		boolean nether = level.dimension() == Level.NETHER, end = level.dimension() == Level.END;
		if (!HeatRules.worthScanning(base, nether, end, 100, 0, p, h)) return base;
		Reading r = scan(level, pos, water, h);
		return HeatRules.applySources(base, r.temps, r.weights, r.count, nether, end, p, h);
	}

	/**
	 * A player's sources, reused while the player stays in the same block for {@code cacheTicks}. {@code room}: they are in
	 * {@code base} already, the scan is only kept for {@link #dryingForPlayer}.
	 */
	static double forPlayer(net.minecraft.world.entity.player.Player player, BlockPos eyes, double base, boolean water, boolean room) {
		HeatParams h = heat();
		TempParams p = WorldTemperature.params();
		Level level = player.level;
		boolean nether = level.dimension() == Level.NETHER, end = level.dimension() == Level.END;
		if (!HeatRules.worthScanning(base, nether, end, 100, 0, p, h)) {
			CACHE.remove(player.getUUID()); // nothing to dry with either (dryingForPlayer)
			return base;
		}
		long now = level.getGameTime();
		Cached c = CACHE.get(player.getUUID());
		if (c == null || c.level != level || c.pos != eyes.asLong() || c.water != water || now - c.tick > h.cacheTicks || now < c.tick) {
			Reading r = scan(level, eyes, water, h);
			c = new Cached(eyes.asLong(), water, now, level, r.temps, r.weights, r.open, r.count);
			CACHE.put(player.getUUID(), c);
		}
		return room ? base : HeatRules.applySources(base, c.temps, c.weights, c.count, nether, end, p, h);
	}

	/**
	 * A player's sources for drying (CS-68, row temperature #72): as {@link #forPlayer}, from its cached scan, but only
	 * the sources with no wall between them and the player; a walled source still warms but no longer dries.
	 */
	static double dryingForPlayer(net.minecraft.world.entity.player.Player player, double base) {
		Cached c = CACHE.get(player.getUUID());
		if (c == null || c.level != player.level) return base;
		HeatParams h = heat();
		boolean nether = player.level.dimension() == Level.NETHER, end = player.level.dimension() == Level.END;
		double[] w = HeatRules.openOnly(c.weights, c.open, c.count);
		return HeatRules.applySources(base, c.temps, w, c.count, nether, end, WorldTemperature.params(), h);
	}

	/** Block sources are switched on ([temperature.sources] enabled). */
	static boolean sourcesOn() {
		try {
			return WorldTemperature.enabled() && AtmosphereConfig.TEMPERATURE.heat.sources.get();
		} catch (IllegalStateException notLoaded) {
			return false;
		}
	}

	public static HeatParams heat() {
		return AtmosphereConfig.TEMPERATURE.heat.params();
	}

	/** The keg's step (1 to 5) for a heat value; pure math, client safe. */
	public static int kegStep(double t) {
		return HeatRules.kegStep(t, WorldTemperature.params());
	}

	/** The keg's fermenting speed for a heat value; pure math, client safe. */
	public static double kegSpeed(double t) {
		return HeatRules.kegSpeed(t, WorldTemperature.params(), heat());
	}
}
