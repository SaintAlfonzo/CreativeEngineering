// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.SaintAlfonzo.creativecalendar.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;

/**
 * Water temperature (plan_cold_sweat.md 2.9, 2.10; rows temperature #10, #12): constant by biome and season
 * ({@link HeatRules#water}, the season changes it at once), warmed by heat sources near it, those up to the reach under
 * it through blocks at 3x ({@link #heated}). Water cauldrons keep their own temperature ({@link Cauldrons}, saved per
 * level): a bucket or bottle poured in mixes the biome's water in by levels, a waterskin its own water (the Cold Sweat
 * bridge), and a waterskin filled from a cauldron takes the cauldron's. Waterlogged blocks are plain water.
 */
public final class WaterTemp {

	private WaterTemp() {}

	private static volatile Set<ResourceLocation> warm;

	public static void onConfig() {
		warm = null;
	}

	private static Set<ResourceLocation> warm() {
		Set<ResourceLocation> w = warm;
		if (w != null) return w;
		w = new HashSet<>();
		for (String s : BlockHeat.heat().warmWaterBiomes) {
			ResourceLocation rl = ResourceLocation.tryParse(s);
			if (rl != null) w.add(rl);
		}
		warm = w;
		return w;
	}

	/** The biome's water at {@code pos}: biome and season only (no weather, time, height or sources). */
	public static double base(Level level, BlockPos pos) {
		TempParams p = WorldTemperature.params();
		HeatParams h = BlockHeat.heat();
		Holder<Biome> biome = level.getBiome(pos);
		boolean warmWater = biome.unwrapKey().map(ResourceKey::location).map(warm()::contains).orElse(false);
		double seasonal;
		if (level.dimension() == Level.NETHER) seasonal = p.nether;
		else if (level.dimension() == Level.END) seasonal = p.end;
		else {
			Climate c = WorldTemperature.climate(SeasonTypes.resolve(level, biome, pos));
			ISeasonState season = SeasonHelper.getSeasonState(level);
			seasonal = TempCurves.base(c, season.getSubSeason().ordinal(), season.getTropicalSeason().ordinal(), p);
		}
		return HeatRules.water(seasonal, warmWater, p, h);
	}

	/** Water at {@code pos}: a water cauldron's own temperature, else the biome's water. */
	public static double at(Level level, BlockPos pos) {
		if (level instanceof ServerLevel sl && level.getBlockState(pos).is(Blocks.WATER_CAULDRON)) return Cauldrons.get(sl).temp(level, pos);
		return base(level, pos);
	}

	/** {@link #at} warmed by the sources near it (a waterskin filled here takes this). */
	public static double heated(Level level, BlockPos pos) {
		return BlockHeat.withSources(level, pos, at(level, pos), true);
	}

	// ── cauldrons ───────────────────────────────────────────────────────

	/** Buckets and bottles poured into a cauldron mix the biome's water in (Forge bus, server). */
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Level level = event.getLevel();
		if (!(level instanceof ServerLevel sl) || !WorldTemperature.enabled()) return;
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		boolean empty = state.is(Blocks.CAULDRON), water = state.is(Blocks.WATER_CAULDRON);
		if (!empty && !water) return;
		int levels = water ? state.getValue(LayeredCauldronBlock.LEVEL) : 0;
		ItemStack stack = event.getItemStack();
		if (stack.is(Items.WATER_BUCKET)) {
			pour(sl, pos, levels, base(level, pos), 3 - levels);
		} else if (stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER && levels < 3) {
			pour(sl, pos, levels, base(level, pos), 1);
		} else if (stack.is(Items.BUCKET) && water && levels == 3) {
			Cauldrons.get(sl).remove(pos);
		}
	}

	/** {@code added} levels of water at {@code temp} poured into a cauldron holding {@code levels}. */
	public static void pour(ServerLevel level, BlockPos pos, int levels, double temp, int added) {
		if (added <= 0) return;
		Cauldrons c = Cauldrons.get(level);
		double current = levels > 0 ? c.temp(level, pos) : temp;
		c.set(pos, HeatRules.mix(current, levels, temp, added));
	}

	/** Water cauldron temperatures of one level (2.9): pos to points; a missing entry is the biome's water. */
	public static final class Cauldrons extends SavedData {

		private static final String ID = "creativeelements_cauldrons";
		private final Long2DoubleOpenHashMap temps = new Long2DoubleOpenHashMap();

		public static Cauldrons get(ServerLevel level) {
			return level.getDataStorage().computeIfAbsent(Cauldrons::load, Cauldrons::new, ID);
		}

		static Cauldrons load(CompoundTag tag) {
			Cauldrons c = new Cauldrons();
			long[] pos = tag.getLongArray("pos");
			List<net.minecraft.nbt.Tag> t = tag.getList("temp", net.minecraft.nbt.Tag.TAG_DOUBLE);
			for (int i = 0; i < pos.length && i < t.size(); i++) {
				c.temps.put(pos[i], ((net.minecraft.nbt.DoubleTag) t.get(i)).getAsDouble());
			}
			return c;
		}

		@Override
		public CompoundTag save(CompoundTag tag) {
			long[] pos = new long[temps.size()];
			net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
			int i = 0;
			for (var e : temps.long2DoubleEntrySet()) {
				pos[i++] = e.getLongKey();
				list.add(net.minecraft.nbt.DoubleTag.valueOf(e.getDoubleValue()));
			}
			tag.putLongArray("pos", pos);
			tag.put("temp", list);
			return tag;
		}

		/** The cauldron's water; an entry left by a cauldron that is gone is dropped. */
		public double temp(Level level, BlockPos pos) {
			long key = pos.asLong();
			if (temps.containsKey(key)) {
				if (level.getBlockState(pos).is(Blocks.WATER_CAULDRON)) return temps.get(key);
				remove(pos);
			}
			return base(level, pos);
		}

		public void set(BlockPos pos, double temp) {
			temps.put(pos.asLong(), TempScale.clamp(temp));
			setDirty();
		}

		public void remove(BlockPos pos) {
			long key = pos.asLong();
			if (temps.containsKey(key)) {
				temps.remove(key);
				setDirty();
			}
		}
	}
}
