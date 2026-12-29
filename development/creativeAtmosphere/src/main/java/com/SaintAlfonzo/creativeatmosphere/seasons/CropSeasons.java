package com.SaintAlfonzo.creativeatmosphere.seasons;

import com.SaintAlfonzo.creativeatmosphere.CalendarConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.config.BiomeConfig;
import sereneseasons.config.FertilityConfig;
import sereneseasons.config.ServerConfig;
import sereneseasons.init.ModTags;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Crop growing seasons by crop type (owner spec, feature_writeup/crops.md 2.12.1). Replaces Serene Seasons'
 * "in season / out of season at 1/6 speed" rule (its fertility.toml {@code seasonal_crops} is off).
 *
 * <p>Each crop block is in at most one block tag {@code creativeatmosphere:crop_seasons/<type>} (filled from
 * kubejs/generation_scripts/worldgen/crop_seasons.json by server_scripts/tags/cropseasontags.js). Where it stands,
 * each type is {@link Fertility#FERTILE} (growth +25 %), {@link Fertility#NEUTRAL} or {@link Fertility#OFF}
 * (growth -25 %), read from the biome's own calendar after the pack's season types ({@link SeasonTypes}):
 * <ul>
 *   <li>four seasons in temperate and cold biomes (and untagged ones Serene Seasons calls temperate); frozen and
 *       permanent winter biomes and any spot too cold to rain count as winter, a permanent season as that season;
 *   <li>wet / dry in tropical, dry and arid biomes (and untagged ones Serene Seasons calls tropical), from
 *       Serene Seasons' tropical season (wet = Early, Mid, Late Wet).
 * </ul>
 * Seasons only reach the overworld (Serene Seasons' whitelisted dimensions) and the surface: elsewhere, in a
 * blacklisted biome or below Serene Seasons' underground_fertility_level without sky, seasonal types are neutral.
 * An infertile biome (Serene Seasons' config) is off. Greenhouse glass above makes any season neutral.
 * Arid biomes and fungal biomes ({@link SeasonTypes#fungal}) have one column all year ({@link Type#arid},
 * {@link Type#fungal}); frozen ones count as winter (crops #66, crops.md 2.12.1 redesign).
 * Nether and End types go by dimension, cave crops by height, mushroom colonies by mushroom biome, grapes by
 * the chain of biome families ({@link #familyAt}, {@link #grapeFertility}).
 *
 * <p>Growth: every growth check fires Forge's CropGrowEvent.Pre. Off refuses {@code offPenalty} of them. Fertile
 * queues {@code fertileBonus} of them for a second random tick of the same block at the end of the level tick
 * (never nested inside the crop's own tick, and the second tick never queues a third), so the crop's own growth
 * odds, light and soil rules apply to the extra check too. Seasons do not limit bone meal; depth does
 * ({@link #onBonemealDeep}).
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID)
public final class CropSeasons {

	public enum Fertility { FERTILE, NEUTRAL, OFF }

	private static final Fertility F = Fertility.FERTILE, N = Fertility.NEUTRAL, O = Fertility.OFF;

	/**
	 * Biome families, for the grape types (by biome, not by season), on the chain frozen - cold - temperate - warm
	 * (dry, wet) - arid ({@code rank}); warm dry and warm wet share a rank and neighbor each other.
	 */
	public enum Family {
		FROZEN(0), COLD(1), TEMPERATE(2), WARM_DRY(3), WARM_WET(3), ARID(4);

		public final int rank;

		Family(int rank) {
			this.rank = rank;
		}
	}

	/**
	 * Crop types (crops #66). {@code fourSeasons} = spring, summer, autumn, winter (frozen biomes: the winter
	 * column); {@code wetDry} = wet, dry in tropical and dry biomes; {@code arid} all year in arid biomes;
	 * {@code fungal} all year in fungal biomes. Desert crops in a tropical (wet) biome are off in both seasons.
	 * Special types (nether, end, cave, none) do not read the calendar; mushroom is fertile in any mushroom
	 * biome ({@code #forge:is_mushroom}, caves included). Grape types read the biome family instead
	 * ({@link #grapeFertility}); {@code grape} resolves from the block's {@code grape} property (Vinery's stem
	 * and lattice hold any grape kind).
	 */
	public enum Type {
		TEMPERATE("temperate", new Fertility[]{F, N, N, O}, new Fertility[]{N, N}, O, N),
		COLD("cold", new Fertility[]{N, O, N, F}, new Fertility[]{O, O}, O, N),
		WARM_DRY("warm_dry", new Fertility[]{N, F, N, O}, new Fertility[]{N, F}, N, N),
		WARM_WET("warm_wet", new Fertility[]{N, F, N, O}, new Fertility[]{F, N}, O, N),
		/** Fertile autumn, neutral spring and summer, off winter; otherwise as temperate. */
		AUTUMN_FRUIT("autumn_fruit", new Fertility[]{N, N, F, O}, new Fertility[]{N, N}, O, N),
		/**
		 * Grasses (farming/crops #28): off in winter (and frozen) and all year in arid biomes (owner ruling DF36),
		 * neutral everywhere else; their spread, see {@link #refuseSpread}.
		 */
		GRASS("grass", new Fertility[]{N, N, N, O}, new Fertility[]{N, N}, O, N),
		/** Cactus (crops #66): fertile in arid biomes; neutral in summer and the dry season of dry biomes; else off. */
		DESERT("desert", new Fertility[]{O, N, O, O}, new Fertility[]{O, N}, F, N),
		NETHER("nether", null, null, null, null),
		END("end", null, null, null, null),
		CAVE("cave", null, null, null, null),
		/** Mushroom colonies: fertile in mushroom biomes and fungal ones, off in winter, frozen and arid, else neutral. */
		MUSHROOM("mushroom", new Fertility[]{N, N, N, O}, new Fertility[]{N, N}, O, F),
		GRAPE_TEMPERATE("grape_temperate", Family.TEMPERATE),
		GRAPE_COLD("grape_cold", Family.COLD),
		GRAPE_WARM_DRY("grape_warm_dry", Family.WARM_DRY),
		GRAPE_WARM_WET("grape_warm_wet", Family.WARM_WET),
		/** The grape type of the grape the block holds (Vinery stem and lattice); none while it holds no grape. */
		GRAPE("grape", null, null, null, null),
		/** Listed so the json documents it: seasons never apply (kelp, sea grapes). */
		NONE("none", null, null, null, null);

		public final String id;
		@Nullable public final Fertility[] fourSeasons;
		@Nullable public final Fertility[] wetDry;
		@Nullable public final Fertility arid;
		@Nullable public final Fertility fungal;
		@Nullable public final Family family;
		public final TagKey<Block> blockTag;
		public final TagKey<Item> itemTag;

		Type(String id, Family family) {
			this(id, null, null, null, null, family);
		}

		Type(String id, @Nullable Fertility[] fourSeasons, @Nullable Fertility[] wetDry, @Nullable Fertility arid,
			 @Nullable Fertility fungal) {
			this(id, fourSeasons, wetDry, arid, fungal, null);
		}

		Type(String id, @Nullable Fertility[] fourSeasons, @Nullable Fertility[] wetDry, @Nullable Fertility arid,
			 @Nullable Fertility fungal, @Nullable Family family) {
			this.id = id;
			this.fourSeasons = fourSeasons;
			this.wetDry = wetDry;
			this.arid = arid;
			this.fungal = fungal;
			this.family = family;
			ResourceLocation rl = new ResourceLocation(CreativeAtmosphere.MOD_ID, "crop_seasons/" + id);
			this.blockTag = TagKey.create(Registry.BLOCK_REGISTRY, rl);
			this.itemTag = TagKey.create(Registry.ITEM_REGISTRY, rl);
		}

		public boolean seasonal() {
			return fourSeasons != null;
		}
	}

	private static final Type[] TYPES = Type.values();
	private static final Object UNTYPED = new Object();
	/** Type per block (holders compare by identity); replaced on tag reload. */
	private static volatile Map<Block, Object> BLOCK_CACHE = new ConcurrentHashMap<>();
	private static final int GLASS_REACH = 16;

	/** Positions queued for a second random tick, per level, in queue order. Server thread only. */
	private static final Map<ServerLevel, LongLinkedOpenHashSet> EXTRA = new WeakHashMap<>();
	private static boolean inExtraTick;

	private CropSeasons() {}

	public static boolean enabled() {
		return CalendarConfig.CROP_SEASONS.enabled.get();
	}

	@Nullable
	public static Type typeOf(BlockState state) {
		Block block = state.getBlock();
		Map<Block, Object> cache = BLOCK_CACHE;
		Object hit = cache.get(block);
		if (hit == null) {
			hit = UNTYPED;
			for (Type t : TYPES) {
				if (state.is(t.blockTag)) {
					hit = t;
					break;
				}
			}
			cache.put(block, hit);
		}
		if (hit == UNTYPED) return null;
		Type type = (Type) hit;
		return type == Type.GRAPE ? heldGrape(state) : type;
	}

	/** Vinery grape kinds by id: taiga_* cold, savanna_* warm dry, jungle_* warm wet, the rest temperate. */
	@Nullable
	private static Type heldGrape(BlockState state) {
		Property<?> prop = state.getBlock().getStateDefinition().getProperty("grape");
		if (prop == null) return null;
		String kind = valueName(state, prop);
		if (kind.isEmpty() || kind.equals("none")) return null;
		if (kind.startsWith("taiga")) return Type.GRAPE_COLD;
		if (kind.startsWith("savanna")) return Type.GRAPE_WARM_DRY;
		if (kind.startsWith("jungle")) return Type.GRAPE_WARM_WET;
		return Type.GRAPE_TEMPERATE;
	}

	private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> prop) {
		return prop.getName(state.getValue(prop));
	}

	/** The type shown on a planting item: its own item tag first, else the block it places. */
	@Nullable
	public static Type typeOf(ItemStack stack) {
		for (Type t : TYPES) {
			if (stack.is(t.itemTag)) return t;
		}
		if (stack.getItem() instanceof BlockItem bi) return typeOf(bi.getBlock().defaultBlockState());
		return null;
	}

	/**
	 * The type to show players (tooltip, WTHIT): like {@link #typeOf(BlockState)}, but null for plants that do not grow
	 * (grass, tall grass, ferns: bush-shaped blocks of the grass type). They stay typed for the spread hooks.
	 */
	@Nullable
	public static Type displayTypeOf(BlockState state) {
		Type type = typeOf(state);
		return type == Type.GRASS && state.getBlock() instanceof net.minecraft.world.level.block.BushBlock ? null : type;
	}

	/** Item form of {@link #displayTypeOf(BlockState)}; the planting-item tag types always show. */
	@Nullable
	public static Type displayTypeOf(ItemStack stack) {
		Type type = typeOf(stack);
		if (type == Type.GRASS && stack.getItem() instanceof BlockItem bi) return displayTypeOf(bi.getBlock().defaultBlockState());
		return type;
	}

	/** What the crop's type makes of where it stands; NEUTRAL for an untyped block or with the feature off. */
	public static Fertility fertility(Level level, BlockPos pos, BlockState state) {
		if (!enabled()) return N;
		Type type = typeOf(state);
		return type == null ? N : fertility(level, pos, type);
	}

	public static Fertility fertility(Level level, BlockPos pos, Type type) {
		return fertility(level, pos, type, true);
	}

	/** {@code glass} false: as if no greenhouse glass were above (WTHIT uses it to say the glass is working). */
	public static Fertility fertility(Level level, BlockPos pos, Type type, boolean glass) {
		switch (type) {
			case NONE, GRAPE:
				return N;
			case GRAPE_TEMPERATE, GRAPE_COLD, GRAPE_WARM_DRY, GRAPE_WARM_WET: {
				Family here = familyAt(level, pos);
				return here == null ? N : greenhouse(level, pos, grapeFertility(type.family, here), glass);
			}
			case NETHER:
				return level.dimension() == Level.NETHER ? F : O;
			case END:
				return level.dimension() == Level.END ? F : O;
			case CAVE: {
				int y = pos.getY();
				if (y < CalendarConfig.CROP_SEASONS.caveFertileBelowY.get()) return F;
				return y > CalendarConfig.CROP_SEASONS.caveOffAboveY.get() ? O : N;
			}
			case MUSHROOM: {
				Holder<Biome> biome = level.getBiome(pos);
				if (biome.is(Biomes.MUSHROOM_FIELDS) || biome.is(Tags.Biomes.IS_MUSHROOM)) return F;
				return greenhouse(level, pos, seasonal(level, pos, type), glass);
			}
			default:
				return greenhouse(level, pos, seasonal(level, pos, type), glass);
		}
	}

	/**
	 * Greenhouse rule (owner): a greenhouse removes season fertility. Any block in
	 * {@code #sereneseasons:greenhouse_glass} (the pack fills it from crop_seasons.json greenhouse_glass) in the 16
	 * blocks straight above the crop makes a fertile or off result neutral. Only that column counts, other blocks
	 * between the crop and the glass do not matter, and light is not checked. Nether, End and cave crops ignore it
	 * (they are not seasonal).
	 */
	private static Fertility greenhouse(Level level, BlockPos pos, Fertility f, boolean glass) {
		if (glass && f != N && CalendarConfig.CROP_SEASONS.greenhouse.get() && glassAbove(level, pos)) return N;
		return f;
	}

	/** The calendar rule for a seasonal type, before greenhouse glass. */
	public static Fertility seasonal(Level level, BlockPos pos, Type type) {
		if (!ServerConfig.isDimensionWhitelisted(level.dimension())) return N;
		int underground = FertilityConfig.undergroundFertilityLevel.get();
		if (underground > -1 && pos.getY() < underground && !level.canSeeSky(pos)) return N;
		Holder<Biome> biome = SeasonTypes.resolve(level, level.getBiome(pos), pos);
		if (BiomeConfig.infertileBiome(biome)) return O;
		if (!BiomeConfig.enablesSeasonalEffects(biome)) return N; // answers from the season tags (SeasonBiomeConfigMixin)
		if (SeasonTypes.fungal(biome)) return type.fungal;
		SeasonTypes.Type t = SeasonTypes.tagged(biome);
		if (SeasonTypes.frozenLike(t)) return type.fourSeasons[3];
		Season permanent = SeasonTypes.permanentSeason(t);
		if (permanent != null) return type.fourSeasons[permanent.ordinal()];
		if (t == SeasonTypes.Type.ARID) return type.arid;
		if ((t != null && SeasonTypes.wetDryCycle(t)) || (t == null && BiomeConfig.usesTropicalSeasons(biome))) {
			// desert crops: only the dry season of a dry biome is neutral; a tropical (wet) biome is off all year
			if (type == Type.DESERT && wetBiome(biome, t)) return O;
			return type.wetDry[wet(SeasonHelper.getSeasonState(level).getTropicalSeason()) ? 0 : 1];
		}
		if (!biome.value().warmEnoughToRain(pos)) return type.fourSeasons[3];
		return type.fourSeasons[SeasonHelper.getSeasonState(level).getSeason().ordinal()];
	}

	/** A wet/dry biome that is tropical (wet) rather than dry: tagged tropical, or untagged and rainy (familyAt's rule). */
	private static boolean wetBiome(Holder<Biome> biome, @Nullable SeasonTypes.Type t) {
		if (t != null) return t == SeasonTypes.Type.TROPICAL;
		Biome b = biome.value();
		return !(b.getPrecipitation() == Biome.Precipitation.NONE || b.getDownfall() < 0.4F);
	}

	/**
	 * Grape chain (crops #66, crops.md 2.12.1): fertile in the grape's own family, neutral one step away on the chain
	 * frozen - cold - temperate - warm (dry, wet) - arid (warm dry and warm wet neighbor each other), off two or more
	 * steps away. Wins over the all-year frozen and arid rules (DF35).
	 */
	public static Fertility grapeFertility(Family grape, Family here) {
		if (grape == here) return F;
		int steps = Math.abs(grape.rank - here.rank);
		if (steps == 0) steps = 1; // warm dry against warm wet
		return steps <= 1 ? N : O;
	}

	/**
	 * The biome family at {@code pos} (after rivers and beaches take the land's), null outside Serene Seasons'
	 * dimensions and in fungal biomes (every grape neutral there). Tagged biomes by their season type: frozen and
	 * permanent winter frozen; cold cold; dry warm dry; arid arid; tropical warm wet; temperate and the other
	 * permanent seasons temperate. Untagged: Serene Seasons' tropical ones warm dry when they never rain or their
	 * downfall is below 0.4, else warm wet; others cold below base temperature 0.3, else temperate.
	 */
	@Nullable
	public static Family familyAt(Level level, BlockPos pos) {
		if (!ServerConfig.isDimensionWhitelisted(level.dimension())) return null;
		Holder<Biome> biome = SeasonTypes.resolve(level, level.getBiome(pos), pos);
		if (SeasonTypes.fungal(biome)) return null;
		SeasonTypes.Type t = SeasonTypes.tagged(biome);
		if (t != null) {
			return switch (t) {
				case FROZEN, PERMANENT_WINTER -> Family.FROZEN;
				case COLD -> Family.COLD;
				case DRY -> Family.WARM_DRY;
				case ARID -> Family.ARID;
				case TROPICAL -> Family.WARM_WET;
				default -> Family.TEMPERATE;
			};
		}
		Biome b = biome.value();
		if (BiomeConfig.usesTropicalSeasons(biome)) {
			return wetBiome(biome, null) ? Family.WARM_WET : Family.WARM_DRY;
		}
		return b.getBaseTemperature() < 0.3F ? Family.COLD : Family.TEMPERATE;
	}

	/** Whether the crop at {@code pos} is under the wet/dry calendar (for the WTHIT line's wording). */
	public static boolean wetDryAt(Level level, BlockPos pos) {
		if (!ServerConfig.isDimensionWhitelisted(level.dimension())) return false;
		Holder<Biome> biome = SeasonTypes.resolve(level, level.getBiome(pos), pos);
		if (SeasonTypes.fungal(biome)) return false;
		SeasonTypes.Type t = SeasonTypes.tagged(biome);
		return (t != null && SeasonTypes.wetDryCycle(t)) || (t == null && BiomeConfig.usesTropicalSeasons(biome));
	}

	public static boolean wet(Season.TropicalSeason s) {
		return s == Season.TropicalSeason.EARLY_WET || s == Season.TropicalSeason.MID_WET || s == Season.TropicalSeason.LATE_WET;
	}

	public static boolean glassAbove(Level level, BlockPos pos) {
		BlockPos.MutableBlockPos p = pos.mutable();
		for (int i = 1; i <= GLASS_REACH; i++) {
			p.setY(pos.getY() + i);
			if (level.getBlockState(p).is(ModTags.Blocks.GREENHOUSE_GLASS)) return true;
		}
		return false;
	}

	// ── growth ──────────────────────────────────────────────────────────

	/**
	 * Crops below {@code deepBelowY} in the Overworld grow slower ({@code deepPenalty}; farming/crops #44), whether crop
	 * seasons are on or not. Before {@link #onCropGrow}, so a refused check earns no fertile bonus; the bonus's own
	 * second check is not refused again.
	 */
	@SubscribeEvent
	public static void onCropGrowDeep(BlockEvent.CropGrowEvent.Pre event) {
		if (inExtraTick || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
		if (event.getResult() == Event.Result.DENY || event.getPos().getY() >= CalendarConfig.CROP_SEASONS.deepBelowY.get()) return;
		if (!growsSlowDeep(typeOf(event.getState()))) return;
		if (level.random.nextDouble() < CalendarConfig.CROP_SEASONS.deepPenalty.get()) event.setResult(Event.Result.DENY);
	}

	/**
	 * Bone meal does nothing on the same crops down there (owner; {@code deepBoneMeal}): refused before it is
	 * used up, from a hand, a Dispenser or a Deployer. Grass is no crop and still takes it.
	 */
	@SubscribeEvent
	public static void onBonemealDeep(BonemealEvent event) {
		if (CalendarConfig.CROP_SEASONS.deepBoneMeal.get() || event.getLevel().dimension() != Level.OVERWORLD) return;
		if (event.getPos().getY() < CalendarConfig.CROP_SEASONS.deepBelowY.get() && refusesBonemealDeep(typeOf(event.getBlock()))) event.setCanceled(true);
	}

	static boolean refusesBonemealDeep(@Nullable Type type) {
		return type != Type.GRASS && growsSlowDeep(type);
	}

	/** Not the crops that belong underground or in another dimension, and none without a crop type. */
	static boolean growsSlowDeep(@Nullable Type type) {
		if (type == null) return false;
		return switch (type) {
			case NETHER, END, CAVE, MUSHROOM, NONE -> false;
			default -> true;
		};
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onCropGrow(BlockEvent.CropGrowEvent.Pre event) {
		if (!enabled() || !(event.getLevel() instanceof ServerLevel level)) return;
		if (event.getResult() == Event.Result.DENY) return;
		Type type = typeOf(event.getState());
		if (type == null || type == Type.NONE) return;
		BlockPos pos = event.getPos();
		Fertility f = fertility(level, pos, type);
		if (f == O) {
			if (level.random.nextDouble() < CalendarConfig.CROP_SEASONS.offPenalty.get()) event.setResult(Event.Result.DENY);
		} else if (f == F && !inExtraTick) {
			if (level.random.nextDouble() < CalendarConfig.CROP_SEASONS.fertileBonus.get()) {
				EXTRA.computeIfAbsent(level, l -> new LongLinkedOpenHashSet()).add(pos.asLong());
			}
		}
	}

	/**
	 * Spreading that fires no crop-grow event (farming/crops #28): vanilla grass-block spread
	 * ({@code GrassSpreadSeasonMixin}) and Immersive Weathering's block growths ({@code IWGrowthSeasonMixin}) ask here
	 * before each try. True = skip it: a seasonal type that is off where the block stands refuses {@code offPenalty}
	 * ({@code grassOffPenalty} for the grass type) of its spreads, like the crop-grow rule. Fertile seasons add nothing here (the grass type has none).
	 * The season is read one block up: a grass block is solid, so its own position never sees the sky, and below Serene
	 * Seasons' {@code underground_fertility_level} that made every season neutral (plan_scratch_findings_1121 F2).
	 */
	public static boolean refuseSpread(ServerLevel level, BlockPos pos, @Nullable Type type) {
		if (type == null || !type.seasonal() || !enabled()) return false;
		double penalty = type == Type.GRASS ? CalendarConfig.CROP_SEASONS.grassOffPenalty.get() : CalendarConfig.CROP_SEASONS.offPenalty.get();
		return level.random.nextDouble() < penalty && fertility(level, pos.above(), type) == O;
	}

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		LongLinkedOpenHashSet queue = EXTRA.get(level);
		if (queue == null || queue.isEmpty()) return;
		long[] positions = queue.toLongArray();
		queue.clear();
		inExtraTick = true;
		try {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (long packed : positions) {
				pos.set(packed);
				if (!level.isLoaded(pos)) continue;
				BlockState state = level.getBlockState(pos);
				if (state.isRandomlyTicking()) state.randomTick(level, pos.immutable(), level.random);
			}
		} finally {
			inExtraTick = false;
		}
	}

	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		BLOCK_CACHE = new ConcurrentHashMap<>();
	}
}
