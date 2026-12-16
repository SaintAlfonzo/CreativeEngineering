// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.weather;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeatmosphere.surface.FallingLayers;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sand piled up by sandstorms (row {@code misc-gameplay #13}, ruling CA-9): while it thunders, open sand in arid biomes
 * near a player gains Immersive Weathering sand layers (red sand: red ones), up to {@code maxLayers} (4). After the
 * storm they wear away again, one layer per {@code erodeTicks} on average. Only layers a storm laid are recorded and
 * taken back: piles a player placed and the dunes of world generation stay. Registered only with Immersive Weathering
 * and Serene Seasons (the arid biomes) loaded.
 */
public final class StormSand extends SavedData {

	private static final String ID = "creativeatmosphere_storm_sand";
	/** Columns tried per player and tick within {@link #REACH} blocks: about 1.5 layers per column in a long storm. */
	private static final int TRIES = 6, REACH = 96;
	private static final int ERODE_STEP = 600;

	/** Layer block position -> layers a storm laid there. */
	private final Long2IntOpenHashMap laid = new Long2IntOpenHashMap();

	private static StormSand get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(StormSand::load, StormSand::new, ID);
	}

	private static StormSand load(CompoundTag tag) {
		StormSand d = new StormSand();
		long[] keys = tag.getLongArray("pos");
		int[] n = tag.getIntArray("layers");
		for (int i = 0; i < Math.min(keys.length, n.length); i++) d.laid.put(keys[i], n[i]);
		return d;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		long[] keys = laid.keySet().toLongArray();
		int[] n = new int[keys.length];
		for (int i = 0; i < n.length; i++) n[i] = laid.get(keys[i]);
		tag.putLongArray("pos", keys);
		tag.putIntArray("layers", n);
		return tag;
	}

	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || !AtmosphereConfig.SPEC.isLoaded()) return;
		if (!AtmosphereConfig.WEATHER.sandPiles.get()) return;
		try {
			if (level.isThundering()) {
				for (ServerPlayer p : level.players()) {
					if (p.isSpectator()) continue;
					RandomSource r = level.random;
					for (int i = 0; i < TRIES; i++) {
						lay(level, p.getBlockX() + r.nextInt(2 * REACH + 1) - REACH, p.getBlockZ() + r.nextInt(2 * REACH + 1) - REACH);
					}
				}
			} else if (level.getGameTime() % ERODE_STEP == 0) {
				StormSand d = level.getDataStorage().get(StormSand::load, ID);
				if (d != null && !d.laid.isEmpty()) d.erode(level);
			}
		} catch (Throwable t) {
			HookFaults.once("StormSand", t);
		}
	}

	/** One sand layer on the column, when it is open sand in an arid biome with fewer than the most layers. */
	static boolean lay(ServerLevel level, int x, int z) {
		if (!level.hasChunk(x >> 4, z >> 4)) return false;
		BlockPos air = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
		BlockPos ground = air.below();
		BlockState s = level.getBlockState(ground);
		Block layer = layerOf(s);
		if (layer == null || !level.canSeeSky(air) || SeasonTypes.yearRoundTypeAt(level, air) != SeasonTypes.Type.ARID) return false;
		if (s.is(layer)) {
			int n = FallingLayers.layers(s);
			if (n >= AtmosphereConfig.WEATHER.sandMaxLayers.get()) return false;
			return set(level, ground, FallingLayers.withLayers(s, n + 1));
		}
		BlockState up = level.getBlockState(air);
		// the heightmap passes over blocks without a collision box: a plant, a rail or a thin layer is left alone
		if (up.is(layer)) {
			int n = FallingLayers.layers(up);
			if (n >= AtmosphereConfig.WEATHER.sandMaxLayers.get()) return false;
			return set(level, air, FallingLayers.withLayers(up, n + 1));
		}
		return up.isAir() && set(level, air, FallingLayers.withLayers(layer.defaultBlockState(), 1));
	}

	private static boolean set(ServerLevel level, BlockPos pos, BlockState state) {
		if (state == null || !state.canSurvive(level, pos)) return false;
		level.setBlock(pos, state, Block.UPDATE_ALL);
		StormSand d = get(level);
		d.laid.addTo(pos.asLong(), 1);
		d.setDirty();
		return true;
	}

	/** The sand layer block for sand, red sand or one of the two layers; null for any other ground. */
	private static Block layerOf(BlockState s) {
		Block red = block("red_sand_layer_block"), plain = block("sand_layer_block");
		if (s.is(Blocks.RED_SAND) || s.is(red)) return red;
		return s.is(BlockTags.SAND) || s.is(plain) ? plain : null;
	}

	private static Block block(String path) {
		return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("immersive_weathering", path));
	}

	private void erode(ServerLevel level) {
		double chance = ERODE_STEP / (double) AtmosphereConfig.WEATHER.sandErodeTicks.get();
		ObjectIterator<Long2IntMap.Entry> it = laid.long2IntEntrySet().fastIterator();
		while (it.hasNext()) {
			Long2IntMap.Entry e = it.next();
			if (level.random.nextDouble() >= chance) continue;
			BlockPos pos = BlockPos.of(e.getLongKey());
			if (!level.isLoaded(pos)) continue;
			BlockState s = level.getBlockState(pos);
			setDirty();
			if (!s.is(block("sand_layer_block")) && !s.is(block("red_sand_layer_block"))) {
				it.remove(); // dug up, fallen or built over
				continue;
			}
			int n = FallingLayers.layers(s);
			level.setBlock(pos, n > 1 ? FallingLayers.withLayers(s, n - 1) : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			if (n <= 1 || e.getIntValue() <= 1) it.remove();
			else e.setValue(e.getIntValue() - 1);
		}
	}
}
