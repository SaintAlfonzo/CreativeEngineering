// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.config.ServerConfig;

/**
 * Rain or snow (CS-197, row temperature #117; plan_cold_sweat.md 11.16): the season -> weather rule of the pack, owned
 * by Creative Atmosphere since the boundary redraw (Creative Atmosphere keeps the season types and the season rain
 * rule: arid and fungal never, dry Mid Wet only, tropical not in Mid Dry, a biome that declares no precipitation dry).
 *
 * <ul>
 *   <li>{@link #temperature}: Serene Seasons' {@code getBiomeTemperature(Level, ...)} at RETURN
 *       ({@code mixin/SereneSeasonsPrecipitationMixin}). Every rain-or-snow read goes through it (client rendering, Pretty
 *       Rain and Cool Rain through {@code SeasonTypes.precipitationAt}, snow layers, ice, melting), so the one bool lands
 *       everywhere: 0.1 or colder where it snows, 0.15 or warmer where it rains. Seasonal dimensions only (the Nether and
 *       the End stay vanilla); biomes with a season type, the extreme cold tag, or a listed cave biome ([temperature.
 *       underground] caves: with sky access at precipDecisionY the surface season's answer, CS-214; covered, its value
 *       decides, depth rains); any other biome keeps Serene Seasons' answer.</li>
 *   <li>{@link #blizzard}: any snowy thunderstorm, the same in every biome and season (CA-28).</li>
 *   <li>The rule itself is {@link TempCurves#precipSnows}: the climate's fixed height snowline, else season value plus
 *       time of day under cold's top edge; below precipDecisionY the answer at precipDecisionY.</li>
 *   <li>{@link #reaches}: nothing falls below precipFloorY (Level.isRainingAt and precipitationAt answer no), and
 *       {@link #layerReaches}: snowfall places no layers below snowLayerFloorY ({@code compat/SrmSnowfall}).</li>
 *   <li>Client: the server's precipitation settings arrive on join and after a config reload (TempSync message 6), so
 *       the client never draws rain where the server snows.</li>
 * </ul>
 */
public final class Precipitation {

	private Precipitation() {}

	/** Rain is warm enough at 0.15 (Biome.warmEnoughToRain); 0.1 snows. */
	static final float RAIN_MIN = 0.15F, SNOW_MAX = 0.1F;

	/** The server's settings on a client (null: its own config). */
	@Nullable private static volatile Synced synced;
	@Nullable private static volatile Local local;

	/** What the server sends: whether the rule is on, its numbers, and the extreme cold tag. */
	public record Synced(boolean enabled, TempParams params, String extremeColdTag) {}

	/** The own config, read once per load. */
	private record Local(@Nullable TagKey<Biome> extremeCold) {}

	static void onConfig() {
		local = null;
		var server = ServerLifecycleHooks.getCurrentServer();
		if (server != null) server.execute(() -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) send(player);
		});
	}

	public static void setSynced(@Nullable Synced s) {
		synced = s;
		syncedTag = s == null ? null : tag(s.extremeColdTag);
	}

	public static void clearSynced() {
		setSynced(null);
	}

	@Nullable private static volatile TagKey<Biome> syncedTag;

	@Nullable
	private static TagKey<Biome> tag(String id) {
		ResourceLocation rl = id == null || id.isBlank() ? null : ResourceLocation.tryParse(id);
		return rl == null ? null : TagKey.create(Registry.BIOME_REGISTRY, rl);
	}

	static TempParams params(Level level) {
		Synced s = synced;
		return level.isClientSide && s != null ? s.params : WorldTemperature.params();
	}

	private static boolean enabled(Level level) {
		Synced s = synced;
		if (level.isClientSide && s != null) return s.enabled;
		return WorldTemperature.enabled();
	}

	@Nullable
	private static TagKey<Biome> extremeTag(Level level) {
		if (level.isClientSide && synced != null) return syncedTag;
		Local l = local;
		if (l == null) {
			TagKey<Biome> t;
			try {
				t = tag(AtmosphereConfig.TEMPERATURE.extremeColdTag.get());
			} catch (IllegalStateException notLoaded) {
				t = null;
			}
			l = new Local(t);
			local = l;
		}
		return l.extremeCold;
	}

	/** True when the pack decides rain or snow in this level at all (Serene Seasons' seasonal dimensions). */
	private static boolean applies(Level level) {
		return enabled(level) && ServerConfig.isDimensionWhitelisted(level.dimension());
	}

	/**
	 * Serene Seasons' temperature {@code t} for {@code pos}, with the pack's rain-or-snow answer applied: at most 0.1
	 * where it snows, at least 0.15 where it rains; unchanged where the pack does not decide.
	 */
	public static float temperature(Level level, Holder<Biome> biome, BlockPos pos, float t) {
		if (!applies(level)) return t;
		Boolean snow = snows(level, biome, pos);
		if (snow == null) return t;
		return snow ? Math.min(t, SNOW_MAX) : Math.max(t, RAIN_MIN);
	}

	/**
	 * True where the pack decides and snow is what falls at {@code pos}. {@code Level.isRainingAt} asks it: Serene Seasons
	 * answers for a biome without seasons (every cave biome, so the floor of a pit) by its plain temperature, and that
	 * called a pit rainy in which snow fell: Immersive Weathering's rain melt took the layers away again (CSW-238).
	 */
	public static boolean snowsHere(Level level, BlockPos pos) {
		return applies(level) && Boolean.TRUE.equals(snows(level, level.getBiome(pos), pos));
	}

	/** Rain (false) or snow (true) at {@code pos}; null where the pack does not decide (untagged non-cave biomes). */
	@Nullable
	public static Boolean snows(Level level, Holder<Biome> biome, BlockPos pos) {
		TempParams p = params(level);
		Double cave = caveValue(biome, p);
		if (cave != null) {
			// CS-214: a cave column with sky access at precipDecisionY takes the surface season's answer (the pit rule),
			// whether the cave goes by depth or has a value; without it the cave's value decides (depth: rain)
			Holder<Biome> surface = openSurface(level, pos, p);
			if (surface != null) {
				Climate climate = climate(level, surface);
				if (climate != Climate.SEASONLESS) return seasonSnows(level, climate, pos, p);
			}
			return !Double.isNaN(cave) && cave < p.edges[1];
		}
		Climate climate = climate(level, biome);
		if (climate == Climate.SEASONLESS) return null;
		return seasonSnows(level, climate, pos, p);
	}

	/** The season rule (CS-197) for {@code climate} at {@code pos}. */
	private static boolean seasonSnows(Level level, Climate climate, BlockPos pos, TempParams p) {
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = climate;
		in.y = pos.getY();
		ISeasonState season = SeasonHelper.getSeasonState(level);
		in.sub = season.getSubSeason().ordinal();
		in.tropical = season.getTropicalSeason().ordinal();
		in.sky = true;
		in.dayTime = level.getDayTime();
		WorldTemperature.seasonPosition(season, in);
		return TempCurves.precipSnows(in, p);
	}

	/**
	 * The surface biome over a cave position whose column is open to the sky at precipDecisionY (or at the position,
	 * when higher): the column's top block is at or below that height. A pit's or ravine's floor stores the cave biome
	 * itself, so the biome is the first one above it that is no listed cave (CS-214). Null when the column is covered, its
	 * chunk is not loaded, or it is cave to the build height. Rivers and beaches resolve to their land.
	 */
	@Nullable
	private static Holder<Biome> openSurface(Level level, BlockPos pos, TempParams p) {
		int x = pos.getX(), z = pos.getZ();
		if (!level.hasChunk(x >> 4, z >> 4)) return null;
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		if (!TempCurves.caveOpen(top, pos.getY(), p)) return null;
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(x, top, z);
		int y = TempCurves.surfaceAbove(top, level.getMaxBuildHeight(), h -> caveValue(level.getBiome(at.setY(h)), p) != null);
		if (y == Integer.MIN_VALUE) return null;
		at.setY(y);
		return SeasonTypes.resolve(level, level.getBiome(at), at.immutable());
	}

	/**
	 * A blizzard (snow with thunder: storm peak, SRM's falling snow and storm piling, the blizzard temperature) at
	 * {@code pos}: thundering, and snow is what falls on the column now ({@link SeasonTypes#precipitationAt}; a cave takes
	 * the surface biome above it). The same in every biome and season (CA-28, row temperature #153); a thunderstorm that
	 * rains is none. Levels the pack does not decide (the Nether, the End) keep thunder as is.
	 */
	public static boolean blizzard(Level level, BlockPos pos) {
		if (!level.isThundering()) return false;
		if (!applies(level)) return true;
		Holder<Biome> biome = level.getBiome(pos);
		if (caveValue(biome, params(level)) != null) {
			int x = pos.getX(), z = pos.getZ();
			if (!level.hasChunk(x >> 4, z >> 4)) return false;
			int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			biome = level.getBiome(new BlockPos(x, Math.max(top, pos.getY()), z));
		}
		return SeasonTypes.precipitationAt(level, biome, pos) == Biome.Precipitation.SNOW;
	}

	/** The climate for the rule: extreme cold by tag, else Creative Atmosphere's season type (seasonless when untagged). */
	static Climate climate(Level level, Holder<Biome> biome) {
		TagKey<Biome> extreme = extremeTag(level);
		if (extreme != null && biome.is(extreme)) return Climate.EXTREME_COLD;
		SeasonTypes.Type type = SeasonTypes.tagged(biome);
		if (type == null) return Climate.SEASONLESS;
		return WorldTemperature.climate(type);
	}

	/** A listed cave biome's value ([temperature.underground] caves), null otherwise. */
	@Nullable
	private static Double caveValue(Holder<Biome> biome, TempParams p) {
		if (p.caves.isEmpty()) return null;
		ResourceLocation id = biome.unwrapKey().map(ResourceKey::location).orElse(null);
		return id == null ? null : p.caves.get(id.toString());
	}

	/** False below precipFloorY in a seasonal dimension: rain and snow stop there (pits). */
	public static boolean reaches(Level level, BlockPos pos) {
		return !applies(level) || TempCurves.precipReaches(pos.getY(), params(level));
	}

	/** False below snowLayerFloorY in a seasonal dimension: snowfall places no layers there. */
	public static boolean layerReaches(Level level, BlockPos pos) {
		return !applies(level) || TempCurves.snowLayerReaches(pos.getY(), params(level));
	}

	// ── sync (G6) ───────────────────────────────────────────────────────

	/** Forge bus: a joining player gets the server's precipitation settings. */
	public static void onLogin(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) send(player);
	}

	private static void send(ServerPlayer player) {
		String tag;
		try {
			tag = AtmosphereConfig.TEMPERATURE.extremeColdTag.get();
		} catch (IllegalStateException notLoaded) {
			return;
		}
		TempSync.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
				new TempSync.Weather(WorldTemperature.enabled(), WorldTemperature.params(), tag));
	}
}
