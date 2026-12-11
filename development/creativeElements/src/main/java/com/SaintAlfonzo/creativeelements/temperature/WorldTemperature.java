// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativecalendar.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Breakdown;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Precip;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;

/**
 * The pack's world temperature at a position (plan_cold_sweat.md 2.2 to 2.5, rows temperature #2 to #4), 0 to 100.
 * Gathers the inputs and hands them to {@link TempCurves}; fluids (2.10) and heat sources (2.11) are later phases.
 *
 * API for later phases: {@link #at} (the value), {@link #level} (its level), {@link #explain} (each factor), and
 * {@link #heightSnows} (Creative Calendar's snow rules call it through SeasonTypes.setHeightSnow).
 *
 * Climate: Creative Calendar's season type of the biome (rivers and beaches resolved to their land), extreme cold for
 * the biomes in [temperature.climate] extremeColdTag, seasonless otherwise. Season: Serene Seasons' sub-season and
 * tropical season of the level. Below the underground line the climate is the surface biome's (the biome at the chunk's
 * saved surface height), and a cave biome listed in [temperature.underground] caves sets the value.
 */
public final class WorldTemperature {

	private WorldTemperature() {}

	private static volatile Cache cache;

	/** Ids and tags read from the config strings, rebuilt with the config. */
	private record Cache(@Nullable TagKey<Biome> extremeCold, Set<ResourceLocation> netherWarm,
						 Map<ResourceLocation, Double> caves) {}

	static void onConfig() {
		cache = null;
	}

	private static Cache cache() {
		Cache c = cache;
		if (c != null) return c;
		TempConfig cfg = ElementsConfig.TEMPERATURE;
		TagKey<Biome> extreme = null;
		ResourceLocation tagId = ResourceLocation.tryParse(cfg.extremeColdTag.get());
		if (tagId != null && !cfg.extremeColdTag.get().isBlank()) extreme = TagKey.create(Registry.BIOME_REGISTRY, tagId);
		Set<ResourceLocation> warm = new HashSet<>();
		for (String s : cfg.netherWarmBiomes.get()) {
			ResourceLocation id = ResourceLocation.tryParse(s);
			if (id != null) warm.add(id);
		}
		Map<ResourceLocation, Double> caves = new HashMap<>();
		params().caves.forEach((k, v) -> {
			ResourceLocation id = ResourceLocation.tryParse(k);
			if (id != null) caves.put(id, v);
		});
		c = new Cache(extreme, warm, caves);
		cache = c;
		return c;
	}

	public static TempParams params() {
		return ElementsConfig.TEMPERATURE.params();
	}

	public static boolean enabled() {
		try {
			return ElementsConfig.TEMPERATURE.enabled.get();
		} catch (IllegalStateException notLoaded) {
			return false;
		}
	}

	/** World temperature at {@code pos}, 0 to 100. */
	public static double at(Level level, BlockPos pos) {
		return explain(level, pos).total();
	}

	/** Its level. */
	public static TempScale.Level level(Level level, BlockPos pos) {
		return TempScale.levelOf(at(level, pos), params());
	}

	/**
	 * The steady temperature at {@code pos}: as {@link #at}, but read as if without sky access, so no weather and no time
	 * of day (water freezing, 2.12: one edge that does not flip between day and night).
	 */
	public static double steady(Level level, BlockPos pos) {
		return explain(level, pos, false).total();
	}

	/** The value with each factor's share, and what was read (the /elementstemp readout). */
	public static Reading explain(Level level, BlockPos pos) {
		return explain(level, pos, true);
	}

	private static Reading explain(Level level, BlockPos pos, boolean weather) {
		TempParams p = params();
		Reading r = new Reading();
		ResourceKey<Level> dim = level.dimension();
		Holder<Biome> here = level.getBiome(pos);
		r.biome = key(here);
		if (dim == Level.NETHER) {
			r.dimension = "nether";
			boolean warm = r.biome != null && cache().netherWarm.contains(r.biome);
			r.breakdown.source = warm ? "nether (warm biome)" : "nether";
			r.breakdown.base = r.breakdown.total = warm ? p.netherWarm : p.nether;
			return r;
		}
		if (dim == Level.END) {
			r.dimension = "end";
			r.breakdown.source = "end";
			r.breakdown.base = r.breakdown.total = p.end;
			return r;
		}
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.y = pos.getY();
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
		if (chunk != null && !level.isClientSide) in.surfaceY = SurfaceHeights.get(chunk);
		else if (chunk != null && SurfaceHeights.peek(chunk) != SurfaceHeights.UNKNOWN) in.surfaceY = SurfaceHeights.peek(chunk);
		r.surfaceY = in.surfaceY;
		double line = TempCurves.undergroundLine(in.surfaceY, p);

		Holder<Biome> climateBiome = here;
		if (in.y < line) {
			Double cave = r.biome == null ? null : cache().caves.get(r.biome);
			if (cave != null) in.cave = cave;
			int top = Double.isNaN(in.surfaceY) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ())
					: (int) in.surfaceY;
			climateBiome = level.getBiome(new BlockPos(pos.getX(), Math.max(top, pos.getY()), pos.getZ()));
		}
		climateBiome = SeasonTypes.resolve(level, climateBiome, pos);
		r.climateBiome = key(climateBiome);
		in.climate = climate(climateBiome);
		r.climate = in.climate;
		ISeasonState season = SeasonHelper.getSeasonState(level);
		in.sub = season.getSubSeason().ordinal();
		in.tropical = season.getTropicalSeason().ordinal();
		r.subSeason = season.getSubSeason().name();
		seasonPosition(season, in);
		in.sky = weather && level.canSeeSky(pos);
		if (in.sky) {
			in.rain = level.getRainLevel(1.0F);
			in.thunder = level.getThunderLevel(1.0F);
			if (in.rain > 0) {
				Biome.Precipitation pr = SeasonTypes.precipitationAt(level, here, pos);
				in.precip = pr == Biome.Precipitation.RAIN ? Precip.RAIN : pr == Biome.Precipitation.SNOW ? Precip.SNOW : Precip.NONE;
			}
		}
		in.dayTime = level.getDayTime();
		r.inputs = in;
		r.breakdown = TempCurves.overworld(in, p);
		return r;
	}

	/** The pack's climate for a biome (already resolved for rivers and beaches). */
	public static Climate climate(Holder<Biome> biome) {
		TagKey<Biome> extreme = cache().extremeCold;
		if (extreme != null && biome.is(extreme)) return Climate.EXTREME_COLD;
		SeasonTypes.Type type = SeasonTypes.tagged(biome);
		if (type == null) return Climate.SEASONLESS;
		return switch (type) {
			case TEMPERATE -> Climate.TEMPERATE;
			case COLD -> Climate.COLD;
			case TROPICAL -> Climate.TROPICAL;
			case DRY -> Climate.DRY;
			case ARID -> Climate.ARID;
			case FROZEN -> Climate.FROZEN;
			case PERMANENT_SPRING -> Climate.PERMANENT_SPRING;
			case PERMANENT_SUMMER -> Climate.PERMANENT_SUMMER;
			case PERMANENT_AUTUMN -> Climate.PERMANENT_AUTUMN;
			case PERMANENT_WINTER -> Climate.PERMANENT_WINTER;
		};
	}

	/**
	 * Height snow (2.4, row temperature #3), for Creative Calendar's snow rules: true when the season's temperature plus
	 * the height offset at {@code pos} is cold or colder. Called on every biome temperature read in a seasonal
	 * dimension, so it returns early below the start height and when even the coldest season would not snow there.
	 */
	public static boolean heightSnows(Level level, Holder<Biome> biome, BlockPos pos) {
		if (!enabled()) return false;
		TempParams p = params();
		if (pos.getY() < p.regionY && pos.getY() <= p.heightStartY) return false;
		Climate c = climate(biome);
		if (TempCurves.inRegion(c, pos.getY(), p)) {
			// snow line region (CS-48): one value from regionY to the snow line, nights earlier in the blend (CS-49)
			ISeasonState season = SeasonHelper.getSeasonState(level);
			TempCurves.Inputs in = new TempCurves.Inputs();
			in.climate = c;
			in.y = pos.getY();
			in.sub = season.getSubSeason().ordinal();
			in.tropical = season.getTropicalSeason().ordinal();
			in.sky = true;
			in.dayTime = level.getDayTime();
			seasonPosition(season, in);
			return TempCurves.regionSnows(in, p);
		}
		if (pos.getY() <= p.heightStartY) return false;
		double off = TempCurves.heightOffset(c.row(), pos.getY(), p);
		if (TempCurves.minBase(c, p) + off > p.edges[1]) return false;
		ISeasonState season = SeasonHelper.getSeasonState(level);
		return TempCurves.heightSnows(c, season.getSubSeason().ordinal(), season.getTropicalSeason().ordinal(), pos.getY(), p);
	}

	/** The season position for the blend (CS-49): sub-seasons into the year and days per sub-season. */
	private static void seasonPosition(ISeasonState season, TempCurves.Inputs in) {
		int sub = season.getSubSeasonDuration(), day = season.getDayDuration();
		if (sub <= 0 || day <= 0) return;
		in.subPos = (double) season.getSeasonCycleTicks() / sub;
		in.subDays = (double) sub / day;
	}

	@Nullable
	private static ResourceLocation key(Holder<Biome> biome) {
		return biome.unwrapKey().map(ResourceKey::location).orElse(null);
	}

	/** What {@link #explain} read and worked out. */
	public static final class Reading {
		public String dimension = "overworld";
		@Nullable public ResourceLocation biome, climateBiome;
		@Nullable public Climate climate;
		public String subSeason = "";
		public double surfaceY = Double.NaN;
		@Nullable public TempCurves.Inputs inputs;
		public Breakdown breakdown = new Breakdown();

		public double total() {
			return breakdown.total;
		}
	}
}
