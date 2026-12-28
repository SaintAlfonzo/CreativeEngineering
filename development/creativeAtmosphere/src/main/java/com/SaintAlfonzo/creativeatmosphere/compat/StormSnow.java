// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMath;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPiles;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Storm snow (plan_cold_sweat.md 6.2, rulings SN-H10, SN-H11; {@code mod-integration #63}): the layers a thunder storm
 * piles on a column are recorded per column (its ground block), saved with the level. From
 * {@code [snow] stormMeltDelaySeconds} after the storm ends, whatever the temperature, every recorded column melts back
 * to its natural height (at most its storm layers) within {@code stormMeltTicks} (an in-game day), whatever its excess:
 * a pass every {@code stormMeltTicks / stormPeak} ticks takes the excess divided by the passes left, rounded up, so a
 * deeper excess melts in bigger steps (CS-42, {@code mod-integration #164}; {@code SnowPileMath#meltSteps}). Snow a player placed, or worldgen made, is never recorded.
 * Recording happens in {@code mixin/SrmHooksMixin} ({@link #beforePlace}, {@link #afterPlace}).
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID)
public final class StormSnow extends SavedData {

	static final String ID = "creativeatmosphere_storm_snow";

	final Long2IntOpenHashMap columns = new Long2IntOpenHashMap();
	boolean storm;
	long stormEnd = Long.MIN_VALUE;
	long nextMelt;
	/** Game time the melt of the last storm began (Long.MIN_VALUE: not yet). */
	long meltStart = Long.MIN_VALUE;

	static StormSnow get(ServerLevel level) {
		return com.SaintAlfonzo.creativeatmosphere.OldKeys.data(level, StormSnow::load, StormSnow::new, ID, "creativeelements_storm_snow");
	}

	static StormSnow load(CompoundTag tag) {
		StormSnow d = new StormSnow();
		long[] keys = tag.getLongArray("columns");
		int[] layers = tag.getIntArray("layers");
		for (int i = 0; i < Math.min(keys.length, layers.length); i++) d.columns.put(keys[i], layers[i]);
		d.storm = tag.getBoolean("storm");
		d.stormEnd = tag.contains("stormEnd") ? tag.getLong("stormEnd") : Long.MIN_VALUE;
		d.meltStart = tag.contains("meltStart") ? tag.getLong("meltStart") : Long.MIN_VALUE;
		return d;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		long[] keys = new long[columns.size()];
		int[] layers = new int[columns.size()];
		int i = 0;
		for (Long2IntMap.Entry e : columns.long2IntEntrySet()) {
			keys[i] = e.getLongKey();
			layers[i++] = e.getIntValue();
		}
		tag.putLongArray("columns", keys);
		tag.putIntArray("layers", layers);
		tag.putBoolean("storm", storm);
		if (stormEnd != Long.MIN_VALUE) tag.putLong("stormEnd", stormEnd);
		if (meltStart != Long.MIN_VALUE) tag.putLong("meltStart", meltStart);
		return tag;
	}

	// ---- recording (SrmHooksMixin, Snow! Real Magic's Hooks.placeLayersOn) ----

	/** Outer call state of placeLayersOn on this thread: {depth, ground, layers before, active}. */
	private static final ThreadLocal<long[]> PLACING = ThreadLocal.withInitial(() -> new long[4]);

	/**
	 * HEAD of a placement no player made: during a storm (thunder, or SRM's falling snow landing) a column at its storm
	 * peak takes no more (returns false = refuse); otherwise the outer call remembers the column's layers.
	 */
	public static boolean beforePlace(Level level, BlockPos pos, boolean falling) {
		long[] p = PLACING.get();
		p[0]++;
		if (p[0] > 1 || !(level instanceof ServerLevel sl)
				|| !(falling || com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.blizzard(sl, pos))) return true;
		BlockPos ground = ground(sl, pos);
		int before = SnowPiles.layersOn(sl, ground);
		if (before >= SnowHeights.stormPeak(sl, ground.above())) return false;
		p[1] = ground.asLong();
		p[2] = before;
		p[3] = 1;
		return true;
	}

	/** RETURN of the same placement: the layers it added are storm snow. Must follow every {@link #beforePlace}. */
	public static void afterPlace(Level level) {
		long[] p = PLACING.get();
		if (--p[0] > 0) return;
		p[0] = 0;
		if (p[3] == 0) return;
		p[3] = 0;
		if (TICK.get()[0] != 0) return; // inside a snow random tick: beforeTick / afterTick count the whole tick
		if (!(level instanceof ServerLevel sl)) return;
		BlockPos ground = BlockPos.of(p[1]);
		int added = SnowPiles.layersOn(sl, ground) - (int) p[2];
		if (added <= 0) return;
		StormSnow d = get(sl);
		d.columns.addTo(ground.asLong(), added);
		d.setDirty();
	}

	/** Snow random tick state on this thread: {active, then ground and layers before for the column and its 4 sides}. */
	private static final ThreadLocal<long[]> TICK = ThreadLocal.withInitial(() -> new long[11]);

	/**
	 * HEAD of SRM's snow random tick ({@code Hooks.randomTick}) during a thunder storm: remembers the layers of the
	 * column and its four neighbors. Storm piling grows a layer block one layer at a time in that tick (SRM's
	 * {@code accumulate}, which may level onto a lower neighbor), outside placeLayersOn, so only counting the whole tick
	 * records every storm layer (SRM-36, r1211w2b: half the pile stayed after the melt).
	 */
	public static void beforeTick(Level level, BlockPos pos) {
		long[] t = TICK.get();
		t[0] = 0;
		if (!(level instanceof ServerLevel sl) || !com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.blizzard(sl, pos)) return;
		BlockPos ground = ground(sl, pos.above());
		for (int k = 0; k < 5; k++) {
			BlockPos g = k == 0 ? ground : columnGround(sl, ground.relative(net.minecraft.core.Direction.from2DDataValue(k - 1)));
			t[1 + 2 * k] = g.asLong();
			t[2 + 2 * k] = SnowPiles.layersOn(sl, g);
		}
		t[0] = 1;
	}

	/** RETURN of the same random tick: the layers it added to those columns are storm snow. */
	public static void afterTick(Level level) {
		long[] t = TICK.get();
		if (t[0] == 0) return;
		t[0] = 0;
		if (!(level instanceof ServerLevel sl)) return;
		StormSnow d = null;
		for (int k = 0; k < 5; k++) {
			BlockPos g = BlockPos.of(t[1 + 2 * k]);
			int added = SnowPiles.layersOn(sl, g) - (int) t[2 + 2 * k];
			if (added <= 0) continue;
			if (d == null) d = get(sl);
			d.columns.addTo(g.asLong(), added);
		}
		if (d != null) d.setDirty();
	}

	/** The ground of the column at {@code side}, a block beside a column's ground: down through snow from its top. */
	static BlockPos columnGround(Level level, BlockPos side) {
		BlockPos.MutableBlockPos g = side.mutable();
		// climb to the first free cell (at most 8 blocks of snow), then down through the column's snow
		for (int i = 0; i < 8 && SnowPiles.isCell(level, g, level.getBlockState(g)); i++) g.move(0, 1, 0);
		g.move(0, 1, 0);
		return ground(level, g);
	}

	/** The block a column's snow rests on, from a cell of it or the free cell above it. */
	static BlockPos ground(Level level, BlockPos pos) {
		BlockPos.MutableBlockPos g = pos.below().mutable();
		for (int i = 0; i < 64 && SnowPiles.isCell(level, g, level.getBlockState(g)); i++) g.move(0, -1, 0);
		return g.immutable();
	}

	// ---- melting after the storm ----

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel sl)) return;
		long now = sl.getGameTime();
		if (now % 20 != 0) return;
		StormSnow d = sl.getDataStorage().get(StormSnow::load, ID);
		if (d == null) return;
		if (sl.isThundering()) {
			if (!d.storm) {
				d.storm = true;
				d.meltStart = Long.MIN_VALUE;
				d.setDirty();
			}
			return;
		}
		if (d.storm) {
			d.storm = false;
			d.stormEnd = now;
			d.setDirty();
		}
		if (d.columns.isEmpty()) return;
		int delay = 300, meltTicks = 24000, peak = 32;
		if (AtmosphereConfig.SPEC.isLoaded()) {
			delay = AtmosphereConfig.SNOW.stormMeltDelaySeconds.get();
			meltTicks = AtmosphereConfig.SNOW.stormMeltTicks.get();
			peak = AtmosphereConfig.SNOW.stormPeak.get();
		}
		if (d.stormEnd != Long.MIN_VALUE && now - d.stormEnd < delay * 20L) return;
		if (now < d.nextMelt) return;
		int step = Math.max(20, meltTicks / Math.max(1, peak));
		d.nextMelt = now + step;
		if (d.meltStart == Long.MIN_VALUE) d.meltStart = now;
		ObjectIterator<Long2IntMap.Entry> it = d.columns.long2IntEntrySet().fastIterator();
		while (it.hasNext()) {
			Long2IntMap.Entry e = it.next();
			BlockPos ground = BlockPos.of(e.getLongKey());
			if (!sl.isLoaded(ground)) continue;
			int pile = SnowPiles.layersOn(sl, ground);
			int natural = SnowHeights.natural(sl, sl.getBiome(ground.above()), ground.above());
			int excess = Math.min(pile - natural, e.getIntValue());
			int n = SnowPileMath.meltSteps(excess, now - d.meltStart, meltTicks, step);
			int melted = 0;
			while (melted < n && meltOne(sl, ground)) melted++;
			int left = e.getIntValue() - melted;
			if (melted < n || excess - melted <= 0 || left <= 0) it.remove();
			else e.setValue(left);
		}
		d.setDirty();
	}

	/** One layer off the top of the column on {@code ground}; false when it has no snow. */
	static boolean meltOne(ServerLevel level, BlockPos ground) {
		BlockPos top = SnowPiles.topCell(level, ground);
		if (top == null) return false;
		if (SrmHeldSnow.takeOne(level, top)) return true;
		BlockState s = level.getBlockState(top);
		int layers = s.getValue(SnowLayerBlock.LAYERS);
		if (layers > 1) {
			level.setBlockAndUpdate(top, s.setValue(SnowLayerBlock.LAYERS, layers - 1));
		} else {
			BlockState held = SnowRealMagic.held(level, top, s);
			level.setBlockAndUpdate(top, held != null ? held : Blocks.AIR.defaultBlockState());
		}
		return true;
	}
}
