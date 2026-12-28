package com.SaintAlfonzo.creativeatmosphere.melting;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.compat.SnowRealMagic;
import com.SaintAlfonzo.creativeatmosphere.compat.SrmHeldSnow;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITagManager;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * Melting (feature_writeup/melting.md, plan_bugfix_1114.md 3.8, plan_post_scratch_1115.md G7, G8, G11, E1): salt, fire and lava
 * melt ice and snow. Sources and targets are the {@link MeltTags} block tags, rules and chances {@code [melting]} in
 * creativeatmosphere-common.toml.
 *
 * <p>Sources find, targets schedule (G8). A pair is found from either side: a target's random tick
 * ({@code mixin.MeltingBlockStateMixin}, BlockStateBase.randomTick) rolls its chance, then looks at its 6 neighbors,
 * then, only when block light reaches it, scans a sphere for fire and lava; a source that random ticks (magma, lava,
 * salt blocks) scans its own sphere, the chunk sections in reach asked first how many targets they hold ({@link MeltSection}). Each target found gets a
 * vanilla scheduled tick ({@code meltTickInterval}, saved with the chunk by the game); on that tick
 * ({@link #onScheduledTick}) it looks for a source again, rolls, melts one stage and schedules the next, until it is gone
 * or no source is in reach. Only a tick {@link MeltTicks} says is ours and due melts (another mod's tick on the
 * block, such as Snow! Real Magic's gravity tick, re-arms ours instead); that table is in memory, the tick itself is
 * saved by the game, and a saved tick after a restart re-arms the melt ticks. No save data of our own.
 *
 * <p>Snow melts one layer per melt ({@code snowLayerMeltChance}); magma melts snow within {@code magmaInstantRange} at
 * once and stops snow forming and water freezing within {@code fireRange} ({@code mixin.BiomeMeltMixin}). Salt melts
 * only {@link MeltTags#SALTABLE} blocks, into {@code saltProducts} (else the heat product). Frozen decor melts into
 * its {@code meltProducts} row with shared properties (E1). Packed ice and cryosol (meltable_slow) take heat only from
 * magma and lava within the slow ranges; blue ice and permafrost ({@link MeltTags#LAVA_ONLY}) only from touching lava
 * (G11). Snow resting on a {@link MeltTags#KEEPS_SNOW} block ignores heat and vanilla light, not salt (G6 4b).
 *
 * <p>Hot places (G11): in an ultra-warm dimension every target but the lava_only ones, in a
 * {@link MeltTags#HOT_BIOMES} biome the meltable tier, melts on its own melt ticks ({@code hotMeltTickInterval}) with no
 * source. The End: sources melt only touching blocks ({@code endContactOnly}), and {@code minecraft:fire} is refused
 * there ({@code endNoFire}, {@code mixin.EndFireMixin}).
 *
 * <p>Ultra-warm dimensions: melted ice leaves air, and blocks in {@link MeltTags#ULTRAWARM_INSTANT} become air the
 * moment they are placed ({@link #onPlaced}). Vanilla light melting is cut by {@code mixin.VanillaLightMeltMixin}
 * unless {@code vanillaLightMelting} is on.
 */
public final class Melting {

	private static final Logger LOGGER = LogUtils.getLogger();

	/** Fire sources giving less light than this are found only by their own tick (magma, 3). Light 4 reaches 3 blocks. */
	public static final int DIM_LIGHT = 4;
	/** Largest range the config allows (sphere offsets are precomputed to it). */
	private static final int MAX_RANGE = 8;

	private static final int MELTABLE = 1, SLOW = 2, SALT = 4, FIRE = 8, LAVA = 16, DRIVEN = 32, INSTANT = 64,
			SALTABLE = 128, KEEPS_SNOW = 256, MAGMA = 512, SRC_TICK = 1024, LAVA_ONLY = 2048, SLUGGISH = 4096;
	private static final int TARGET = MELTABLE | SLOW;
	/** What {@link #findSource} found. */
	private static final int NONE = 0, BY_SALT = 1, BY_HEAT = 2, BY_MAGMA_INSTANT = 3;
	private static final Direction[] DIRECTIONS = Direction.values();
	/** {dx, dy, dz, d2} for every offset within MAX_RANGE except the center, nearest first. */
	private static final int[][] OFFSETS = buildOffsets();

	private static volatile Reference2IntOpenHashMap<Block> flags = new Reference2IntOpenHashMap<>();
	/** Raised when {@link #flags} is rebuilt: section counts from before it are void. */
	private static volatile int generation;
	private static List<? extends String> stepsSource, saltSource, productsSource;
	private static Map<Block, BlockState> steps = Map.of(), saltProducts = Map.of(), meltProducts = Map.of();

	/**
	 * The [melting] config values the tick paths read, copied from the spec on config load and reload so a tick reads
	 * plain fields instead of ForgeConfigSpec values (SQ-MELT-P1). Before the first load: melting and the ultra-warm
	 * melt off, vanilla light melting as vanilla, the same as the former isLoaded() checks.
	 */
	record Values(boolean enabled, int saltRange, int fireRange, int lavaRange, int slowLavaRange,
			int slowMagmaRange, double meltChance, double slowMeltChance, double snowLayerMeltChance, boolean placeWater,
			boolean vanillaLightMelting, boolean ultraWarmInstantMelt, int meltTickInterval,
			int magmaInstantRange, boolean magmaStopsFreezing, int saltMeltSnowLayers, double sluggishMeltFactor,
			int hotMeltTickInterval, boolean endContactOnly, boolean endNoFire, int[] saltSourceOdds) {
		static final Values UNLOADED = new Values(false, 0, 0, 0, 0, 0, 0, 0, 0, true, true, false, 0, 0, false, 1, 1,
				0, false, false, new int[0]);

		static Values read() {
			AtmosphereConfig.MeltingConfig c = AtmosphereConfig.MELTING;
			return new Values(c.enabled.get(), c.saltRange.get(), c.fireRange.get(), c.lavaRange.get(),
					c.slowLavaRange.get(), c.slowMagmaRange.get(), c.meltChance.get(), c.slowMeltChance.get(),
					c.snowLayerMeltChance.get(), c.placeWater.get(), c.vanillaLightMelting.get(),
					c.ultraWarmInstantMelt.get(), c.meltTickInterval.get(),
					c.magmaInstantRange.get(), c.magmaStopsFreezing.get(), c.saltMeltSnowLayers.get(),
					c.sluggishMeltFactor.get(), c.hotMeltTickInterval.get(), c.endContactOnly.get(), c.endNoFire.get(),
					c.saltSourceSnowLayerOdds.get().stream().mapToInt(Integer::intValue).toArray());
		}

		/** Snow layers one melt by a salt source removes, rolled by saltSourceSnowLayerOdds (ruling R18). */
		int saltSourceLayers(RandomSource random) {
			return rollLayers(saltSourceOdds, random);
		}
	}

	private static volatile Values cfg = Values.UNLOADED;

	/** Weights for 1, 2, 3, ... layers: the layer count rolled; 1 when the weights are empty or all 0. */
	static int rollLayers(int[] weights, RandomSource random) {
		int total = 0;
		for (int w : weights) total += Math.max(0, w);
		if (total <= 0) return 1;
		int r = random.nextInt(total);
		for (int i = 0; i < weights.length; i++) {
			r -= Math.max(0, weights[i]);
			if (r < 0) return i + 1;
		}
		return 1;
	}

	/**
	 * Told when a salt source melts a target by a tick (plan_post_scratch_1115 B3), just before the target changes:
	 * Creative Delight removes a salt layer by chance, while the target still holds the layer up. Not called for {@link #meltStep} (the caller spends its own salt).
	 */
	@FunctionalInterface
	public interface SaltMeltListener {
		void onSaltMelt(ServerLevel level, BlockPos source, BlockState sourceState, RandomSource random);
	}

	private static volatile SaltMeltListener saltListener;

	/** One listener (the last set wins); null removes it. */
	public static void setSaltMeltListener(SaltMeltListener listener) {
		saltListener = listener;
	}

	private Melting() {}

	/** Mod bus: ModConfigEvent.Loading and Reloading of Compat's config refresh {@link #cfg}. */
	public static void onConfig(ModConfigEvent event) {
		if (event.getConfig().getSpec() == AtmosphereConfig.SPEC && AtmosphereConfig.SPEC.isLoaded())
			reloadConfig();
	}

	/** Copies the [melting] values (config events; the headless test). */
	static void reloadConfig() {
		cfg = Values.read();
	}

	// ------------------------------------------------------------------ setup

	/** Common setup, before any chunk loads (a section counts its random tickers when it loads). */
	public static void initRandomTicks() {
		Field ticking;
		try {
			ticking = ObfuscationReflectionHelper.findField(BlockBehaviour.class, "f_60445_");
		} catch (RuntimeException e) {
			LOGGER.error("[melting] could not reach BlockBehaviour.isRandomlyTicking; extraRandomTickBlocks ignored", e);
			return;
		}
		int done = 0;
		for (String id : AtmosphereConfig.MELTING.extraRandomTickBlocks.get()) {
			ResourceLocation rl = ResourceLocation.tryParse(id);
			Block block = rl == null ? null : ForgeRegistries.BLOCKS.getValue(rl);
			if (block == null || block == Blocks.AIR) continue; // absent mod
			try {
				ticking.setBoolean(block, true);
				done++;
			} catch (IllegalAccessException e) {
				LOGGER.error("[melting] could not turn on random ticks for {}", id, e);
			}
		}
		LOGGER.info("[melting] random ticks on for {} extra blocks", done);
	}

	/** Rebuilds the per-block flags whenever tags (re)load: server data load and the client's copy. */
	@SubscribeEvent
	public static void onTagsUpdated(TagsUpdatedEvent event) {
		ITagManager<Block> tags = ForgeRegistries.BLOCKS.tags();
		if (tags == null) return;
		Reference2IntOpenHashMap<Block> map = new Reference2IntOpenHashMap<>();
		mark(map, tags, MeltTags.MELTABLE, MELTABLE);
		mark(map, tags, MeltTags.MELTABLE_SLOW, SLOW);
		mark(map, tags, MeltTags.SALT, SALT);
		mark(map, tags, MeltTags.FIRE, FIRE);
		mark(map, tags, MeltTags.LAVA, LAVA);
		mark(map, tags, MeltTags.ULTRAWARM_INSTANT, INSTANT);
		mark(map, tags, MeltTags.SALTABLE, SALTABLE);
		mark(map, tags, MeltTags.KEEPS_SNOW, KEEPS_SNOW);
		mark(map, tags, MeltTags.MAGMA, MAGMA | FIRE); // a magma block is a fire source with the magma rules
		mark(map, tags, MeltTags.LAVA_ONLY, LAVA_ONLY);
		mark(map, tags, MeltTags.SLUGGISH, SLUGGISH);
		map.put(Blocks.LAVA, map.getInt(Blocks.LAVA) | LAVA); // the lava block itself (its fluid counts anyway)

		// Fire blocks that give little light are found only by their own tick; any source that random ticks scans
		TreeSet<String> driven = new TreeSet<>(), dimStill = new TreeSet<>();
		int fire = 0, ticking = 0;
		java.util.Set<Block> fireBlocks = new java.util.LinkedHashSet<>();
		for (Block block : tags.getTag(MeltTags.FIRE)) fireBlocks.add(block);
		for (Block block : tags.getTag(MeltTags.MAGMA)) fireBlocks.add(block);
		for (Block block : fireBlocks) {
			fire++;
			int light = 0;
			boolean ticks = false;
			for (BlockState s : block.getStateDefinition().getPossibleStates()) {
				if (!fireActive(s)) continue;
				light = Math.max(light, s.getLightEmission());
				ticks |= s.isRandomlyTicking();
			}
			if (ticks) map.put(block, map.getInt(block) | SRC_TICK);
			if (light >= DIM_LIGHT) continue;
			String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(block));
			if (ticks) {
				map.put(block, map.getInt(block) | DRIVEN);
				driven.add(id + " (light " + light + ")");
			} else {
				dimStill.add(id + " (light " + light + ")");
			}
		}
		for (Block block : tags.getTag(MeltTags.SALT)) markTicking(map, block);
		for (Block block : tags.getTag(MeltTags.LAVA)) markTicking(map, block);
		markTicking(map, Blocks.LAVA);
		for (var e : map.reference2IntEntrySet()) if ((e.getIntValue() & SRC_TICK) != 0) ticking++;
		map.trim();
		flags = map;
		generation++;
		if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
			LOGGER.info("[melting] tags: {} meltable, {} slow, {} salt, {} fire, {} lava, {} ultra-warm instant, {} saltable,"
							+ " {} keeps snow, {} magma, {} lava only, {} sluggish; {} sources scan on their own tick",
					count(tags, MeltTags.MELTABLE), count(tags, MeltTags.MELTABLE_SLOW), count(tags, MeltTags.SALT),
					fire, count(tags, MeltTags.LAVA), count(tags, MeltTags.ULTRAWARM_INSTANT),
					count(tags, MeltTags.SALTABLE), count(tags, MeltTags.KEEPS_SNOW), count(tags, MeltTags.MAGMA),
					count(tags, MeltTags.LAVA_ONLY), count(tags, MeltTags.SLUGGISH), ticking);
			LOGGER.info("[melting] source-driven fire (light below {}, random ticks): {}", DIM_LIGHT, driven);
			if (!dimStill.isEmpty())
				LOGGER.warn("[melting] fire tag blocks with light below {} that do not random tick (they melt only touching"
						+ " targets): {}", DIM_LIGHT, dimStill);
		}
	}

	private static void markTicking(Reference2IntOpenHashMap<Block> map, Block block) {
		for (BlockState s : block.getStateDefinition().getPossibleStates())
			if (s.isRandomlyTicking()) {
				map.put(block, map.getInt(block) | SRC_TICK);
				return;
			}
	}

	private static void mark(Reference2IntOpenHashMap<Block> map, ITagManager<Block> tags, TagKey<Block> key, int bit) {
		for (Block block : tags.getTag(key)) map.put(block, map.getInt(block) | bit);
	}

	private static int count(ITagManager<Block> tags, TagKey<Block> key) {
		return tags.getTag(key).size();
	}

	// ------------------------------------------------------------------ hooks

	/**
	 * BlockStateBase.randomTick, before the block's own. True when the block melted (the caller skips the block's own
	 * random tick, which would act on a state that is gone).
	 */
	public static boolean onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int f = flags.getInt(state.getBlock());
		if ((f & (TARGET | SRC_TICK)) == 0) return false;
		if (!cfg.enabled()) return false;
		if ((f & TARGET) != 0) {
			// stairs pass their random tick on to their base block's state at the same position: only the real one melts
			if (level.getBlockState(pos) != state) return false;
			return targetTick(state, f, level, pos, random);
		}
		sourceTick(state, f, level, pos, random);
		return false;
	}

	/**
	 * BlockStateBase.tick (scheduled ticks), before the block's own: a target near a source melts one stage by chance
	 * and schedules its next tick. True when it melted (the caller skips the block's own tick).
	 */
	public static boolean onScheduledTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getBlock() == Blocks.FIRE && cfg.endNoFire() && isEnd(level)) { // fire from before G11 goes out
			level.removeBlock(pos, false);
			return true;
		}
		int f = flags.getInt(state.getBlock());
		Values c = cfg;
		if ((f & INSTANT) != 0 && level.dimensionType().ultraWarm() && c.ultraWarmInstantMelt()
				&& SnowRealMagic.isVariant(state)) {
			// a Snow! Real Magic block placed in an ultra-warm dimension (onPlaced scheduled this tick): its snow goes
			meltTo(level, pos, state, Blocks.AIR.defaultBlockState());
			level.levelEvent(1501, pos, 0);
			return true;
		}
		if ((f & TARGET) == 0) return false;
		if (!c.enabled() || state.getBlock() instanceof FrostedIceBlock) return false; // frosted ice runs its own ticks
		// only a melt tick of ours melts (MeltTicks): Snow! Real Magic's gravity tick 2 ticks after each layer change
		// used to melt the next layer at once, so a stack went in about a second (r1130pub SQ-PS15-17 to -19)
		MeltTicks ticks = ticks(level);
		long key = pos.asLong(), time = level.getGameTime();
		int kind = ticks.kind(key, time);
		if (kind == MeltTicks.EARLY) {
			// another tick on this block before our melt tick (which it took the place of): keep ours
			if (!level.getBlockTicks().hasScheduledTick(pos, state.getBlock()))
				level.scheduleTick(pos.immutable(), state.getBlock(), ticks.left(key, time));
			return false;
		}
		if (kind == MeltTicks.UNKNOWN) {
			// not scheduled by us this session (saved before a restart, or another mod's): start the melt ticks when a
			// source still reaches the target, melt on the next one
			if (isHot(state, f, level, pos, c)) schedule(level, pos, state.getBlock(), random, c.hotMeltTickInterval());
			else if (findSource(state, f, level, pos, true, new Hit()) != NONE)
				schedule(level, pos, state.getBlock(), random, c.meltTickInterval());
			return false;
		}
		ticks.consume(key);
		if (isHot(state, f, level, pos, c)) return hotTick(state, f, level, pos, random, c);
		Hit hit = new Hit();
		if (findSource(state, f, level, pos, true, hit) == NONE) return false; // gone out of reach: no next tick
		boolean melted = false;
		if (hit.kind == BY_MAGMA_INSTANT) {
			meltTo(level, pos, state, Blocks.AIR.defaultBlockState());
			return true;
		}
		if (random.nextDouble() < chance(state, f, c)) {
			meltBy(level, pos, state, f, hit, random);
			melted = true;
		}
		BlockState now = melted ? level.getBlockState(pos) : state;
		if (isTarget(now)) schedule(level, pos, now.getBlock(), random, c.meltTickInterval());
		return melted;
	}

	/** BlockStateBase.onPlace, after the block's own: snow placed in an ultra-warm dimension or beside magma melts. */
	public static void onPlaced(BlockState state, Level level, BlockPos pos) {
		if (level.isClientSide) return;
		int f = flags.getInt(state.getBlock());
		if ((f & (INSTANT | TARGET)) == 0) return;
		Values c = cfg;
		if (SnowRealMagic.isVariant(state) && level instanceof ServerLevel sl) {
			// Snow! Real Magic fills the held block in after this runs: look again on the next tick
			sl.scheduleTick(pos, state.getBlock(), 1);
			return;
		}
		if (level.dimensionType().ultraWarm() && (f & INSTANT) != 0 && c.ultraWarmInstantMelt()) {
			if (level.getBlockState(pos) != state) return; // already replaced by the block's own onPlace
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			level.levelEvent(1501, pos, 0); // lava fizz: hiss and smoke
			return;
		}
		if (!c.enabled() || !(level instanceof ServerLevel sl) || (f & TARGET) == 0) return;
		if (level.getBlockState(pos) != state) return;
		// hot places (G11): the target starts its rapid melt ticks at once; packed ice and cryosol do not random tick
		if (isHot(state, f, sl, pos, c)) {
			schedule(sl, pos, state.getBlock(), sl.getRandom(), c.hotMeltTickInterval());
			return;
		}
		int instant = endContact(sl, c) ? Math.min(1, c.magmaInstantRange()) : c.magmaInstantRange();
		if (instant < 1 || !state.is(BlockTags.SNOW) || keepsSnow(sl, pos)) return;
		if (!magmaWithin(sl, pos, instant)) return;
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		level.levelEvent(1501, pos, 0);
	}

	/**
	 * Level.setBlock (mixin.EndFireMixin, both sides): true refuses the placement of ordinary fire in the End (G11,
	 * {@code endNoFire}): flint and steel, fire charges, lava, End crystals, commands. Soul fire is another block.
	 */
	public static boolean refusesFire(Level level, BlockState state) {
		return state.getBlock() == Blocks.FIRE && cfg.endNoFire() && isEnd(level);
	}

	/**
	 * Biome.shouldSnow / shouldFreeze on the server (mixin.BiomeMeltMixin): true when magma within {@code fireRange} of
	 * the position stops snow forming or water freezing there (G7.13, G6 A).
	 */
	public static boolean magmaBlocksFreezing(LevelReader reader, BlockPos pos) {
		if (!(reader instanceof ServerLevel level)) return false; // worldgen regions: no check
		Values c = cfg;
		if (!c.enabled() || !c.magmaStopsFreezing() || c.fireRange() < 1) return false;
		if (magmaWithin(level, pos, endContact(level, c) ? 1 : c.fireRange())) return true;
		// floors over magma take no snow (row temperature #158)
		return com.SaintAlfonzo.creativeatmosphere.temperature.MagmaHeat.floorGap(level, pos.below()) >= 0;
	}

	/** The light vanilla IceBlock / SnowLayerBlock (and Rare Ice) melt by: 0 unless vanillaLightMelting is on. */
	public static int vanillaLight(ServerLevel level, LightLayer layer, BlockPos pos) {
		if (!cfg.vanillaLightMelting()) return 0;
		if (keepsSnow(level, pos) && level.getBlockState(pos).is(BlockTags.SNOW)) return 0; // snow on blue ice (G6 4b)
		return level.getBrightness(layer, pos);
	}

	// ------------------------------------------------------------------ public API (salt dispenser, Salt Melt, other jars)

	/** Whether the state is a melting target (meltable or meltable_slow): heat, salt or both may melt it. */
	public static boolean isTarget(BlockState state) {
		return (flags.getInt(state.getBlock()) & TARGET) != 0;
	}

	/** {@link MeltSection}: which tag load a section count belongs to. */
	public static int generation() {
		return generation;
	}

	/** {@link MeltSection}: the targets in a section, counted from its blocks (0 at once when its palette holds none). */
	public static int countTargets(LevelChunkSection section) {
		if (section.hasOnlyAir() || !section.maybeHas(Melting::isTarget)) return 0;
		int[] n = {0};
		section.getStates().count((state, count) -> {
			if (isTarget(state)) n[0] += count;
		});
		return n[0];
	}

	/** Whether salt can melt the state (tag creativeatmosphere:melting/saltable, G7.11). Drives the "Saltable" tooltip. */
	public static boolean isSaltable(BlockState state) {
		return (flags.getInt(state.getBlock()) & SALTABLE) != 0;
	}

	/**
	 * One salt melt at once, no roll and no source needed: what a salt dispenser and a Salt Melt use do
	 * (plan_post_scratch_1115 B2, B6, G7.11, G7.14). Removes {@code saltMeltSnowLayers} snow layers (a snow block counts
	 * as 8 layers), else melts into the block's {@code saltProducts} row, water for ice, or air. False when salt cannot
	 * melt the block (not saltable: blue ice, permafrost, non-targets).
	 */
	public static boolean meltStep(ServerLevel level, BlockPos pos) {
		return saltMelt(level, pos, cfg.saltMeltSnowLayers());
	}

	/** {@link #meltStep} with an explicit number of snow layers to remove (at least 1). */
	public static boolean saltMelt(ServerLevel level, BlockPos pos, int snowLayers) {
		BlockState state = level.getBlockState(pos);
		if (!isSaltable(state)) return false;
		if (heldMelt(level, pos, state, SrmHeldSnow.SALT_LAYERS)) return true;
		meltTo(level, pos, state, saltedState(state, level.dimensionType().ultraWarm(), Math.max(1, snowLayers)));
		return true;
	}

	/** What the state becomes when heat melts it once: one snow layer less, a slow step, water for ice, else air. */
	public static BlockState meltedState(BlockState state, Level level, boolean slow) {
		return meltedState(state, level.dimensionType().ultraWarm(), slow);
	}

	/** What the state becomes when salt melts it, {@code snowLayers} snow layers at a time. */
	public static BlockState saltedState(BlockState state, Level level, int snowLayers) {
		return saltedState(state, level.dimensionType().ultraWarm(), snowLayers);
	}

	static BlockState meltedState(BlockState state, boolean ultraWarm, boolean slow) {
		if (state.getBlock() instanceof SnowLayerBlock && state.hasProperty(SnowLayerBlock.LAYERS)) {
			int layers = state.getValue(SnowLayerBlock.LAYERS);
			if (layers > 1) return state.setValue(SnowLayerBlock.LAYERS, layers - 1);
		}
		BlockState product = (slow ? steps() : meltProducts()).get(state.getBlock());
		if (product != null) return productOf(state, product, ultraWarm);
		return waterOrAir(state, ultraWarm);
	}

	static BlockState saltedState(BlockState state, boolean ultraWarm, int snowLayers) {
		int layers = -1;
		if (state.getBlock() instanceof SnowLayerBlock && state.hasProperty(SnowLayerBlock.LAYERS))
			layers = state.getValue(SnowLayerBlock.LAYERS);
		else if (state.is(Blocks.SNOW_BLOCK))
			layers = SnowLayerBlock.MAX_HEIGHT;
		if (layers > 0) {
			int left = layers - snowLayers;
			if (left <= 0) return Blocks.AIR.defaultBlockState();
			BlockState base = state.getBlock() instanceof SnowLayerBlock ? state : Blocks.SNOW.defaultBlockState();
			return base.setValue(SnowLayerBlock.LAYERS, left);
		}
		// salt: its own row first, then the heat product (frozen decor rows, slow steps), then water or air
		BlockState product = saltProducts().get(state.getBlock());
		if (product == null) product = meltProducts().get(state.getBlock());
		if (product == null) product = steps().get(state.getBlock());
		if (product != null) return productOf(state, product, ultraWarm);
		return waterOrAir(state, ultraWarm);
	}

	private static BlockState waterOrAir(BlockState state, boolean ultraWarm) {
		if (!ultraWarm && cfg.placeWater() && state.is(BlockTags.ICE)) return Blocks.WATER.defaultBlockState();
		return Blocks.AIR.defaultBlockState();
	}

	/** A product row: water follows the ice rule (air when ultra-warm or placeWater is off), else shared properties. */
	private static BlockState productOf(BlockState from, BlockState product, boolean ultraWarm) {
		if (product.is(Blocks.WATER))
			return !ultraWarm && cfg.placeWater() ? product : Blocks.AIR.defaultBlockState();
		return withShared(from, product);
	}

	/**
	 * {@code to} with every property it shares with {@code from} copied over (facing, half, slab type, wall sides,
	 * waterlogged). Matched by name and value name, so two mods' own vertical slab types carry over too; a value the
	 * product does not have is left at its default.
	 */
	static BlockState withShared(BlockState from, BlockState to) {
		for (Property<?> p : from.getProperties()) {
			if (to.hasProperty(p)) {
				to = copy(from, to, p);
				continue;
			}
			for (Property<?> q : to.getProperties())
				if (q.getName().equals(p.getName())) {
					to = copyByName(from, to, p, q);
					break;
				}
		}
		return to;
	}

	private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> p) {
		return to.setValue(p, from.getValue(p));
	}

	private static <T extends Comparable<T>, U extends Comparable<U>> BlockState copyByName(BlockState from, BlockState to,
			Property<T> p, Property<U> q) {
		return q.getValue(p.getName(from.getValue(p))).map(v -> to.setValue(q, v)).orElse(to);
	}

	// ------------------------------------------------------------------ rules

	/** A target's random tick: roll (cheap gate for dark glaciers), find a source, melt, schedule the follow-up. */
	private static boolean targetTick(BlockState state, int f, ServerLevel level, BlockPos pos, RandomSource random) {
		Values c = cfg;
		if (isHot(state, f, level, pos, c)) return hotTick(state, f, level, pos, random, c);
		if (random.nextDouble() >= chance(state, f, c)) return false;
		Hit hit = new Hit();
		int kind = findSource(state, f, level, pos, false, hit);
		if (kind == NONE) return false;
		meltBy(level, pos, state, f, hit, random);
		BlockState now = level.getBlockState(pos);
		if (isTarget(now)) schedule(level, pos, now.getBlock(), random, c.meltTickInterval());
		return true;
	}

	/**
	 * A tick of a target in a hot place (G11): no source needed. Rolls its chance, melts one stage as heat would, and
	 * keeps its melt ticks coming every {@code hotMeltTickInterval}. The slow tier (packed ice, cryosol) rolls
	 * {@code meltChance} here, not the low {@code slowMeltChance}, so it melts rapidly in the Nether (owner).
	 */
	private static boolean hotTick(BlockState state, int f, ServerLevel level, BlockPos pos, RandomSource random, Values c) {
		boolean melted = false;
		if (random.nextDouble() < ((f & MELTABLE) == 0 ? c.meltChance() : chance(state, f, c))) {
			meltTo(level, pos, state, meltedState(state, level, (f & MELTABLE) == 0));
			melted = true;
		}
		BlockState now = melted ? level.getBlockState(pos) : state;
		if (isTarget(now)) schedule(level, pos, now.getBlock(), random, c.hotMeltTickInterval());
		return melted;
	}

	/**
	 * Hot places (G11): an ultra-warm dimension for every target but the lava_only ones, a {@link MeltTags#HOT_BIOMES}
	 * biome for the meltable tier (ice, snow, frozen decor). Snow on a keeps_snow block is not melted by the place.
	 */
	private static boolean isHot(BlockState state, int f, ServerLevel level, BlockPos pos, Values c) {
		if (c.hotMeltTickInterval() <= 0 || (f & LAVA_ONLY) != 0) return false;
		boolean hot = level.dimensionType().ultraWarm()
				|| (f & MELTABLE) != 0 && level.getNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2).is(MeltTags.HOT_BIOMES);
		return hot && !(state.is(BlockTags.SNOW) && keepsSnow(level, pos));
	}

	/** The End with endContactOnly: every source melts only the blocks touching it (G11). */
	private static boolean endContact(ServerLevel level, Values c) {
		return c.endContactOnly() && isEnd(level);
	}

	private static boolean isEnd(Level level) {
		return level.dimension() == Level.END;
	}

	/**
	 * A random-ticking source (magma, lava, salt blocks): every target in its reach gets a scheduled melt tick; snow
	 * within magma's instant range melts at once. Fire that is not magma reaches only the meltable tier; magma and lava
	 * reach packed ice and cryosol within their slow ranges; lava_only targets (blue ice, permafrost) only touching
	 * lava. In ultra-warm dimensions lava reaches only the touching blocks (lava seas; the rest melts as a hot place).
	 */
	private static void sourceTick(BlockState state, int f, ServerLevel level, BlockPos pos, RandomSource random) {
		Values c = cfg;
		boolean salt = (f & SALT) != 0;
		boolean fire = (f & FIRE) != 0 && fireActive(state);
		boolean lava = (f & LAVA) != 0 || isLava(state);
		boolean magma = fire && (f & MAGMA) != 0;
		int saltR = salt ? c.saltRange() : 0;
		int fastR = fire ? c.fireRange() : lava ? c.lavaRange() : 0;
		int slowR = magma ? c.slowMagmaRange() : fire ? 0 : lava ? c.slowLavaRange() : 0;
		int touchR = lava && !fire ? 1 : 0;
		int instant = magma ? c.magmaInstantRange() : 0;
		if (lava && !fire && !salt && level.dimensionType().ultraWarm()) {
			fastR = Math.min(fastR, 1);
			slowR = Math.min(slowR, 1);
		}
		if (endContact(level, c)) {
			saltR = Math.min(saltR, 1);
			fastR = Math.min(fastR, 1);
			slowR = Math.min(slowR, 1);
			instant = Math.min(instant, 1);
		}
		int r = Math.max(Math.max(saltR, touchR), Math.max(fastR, slowR));
		if (r < 1) return;
		ChunkReader reader = new ChunkReader(level);
		if (!reader.hasTarget(pos, r)) return;
		int s2 = saltR * saltR, fast2 = fastR * fastR, slow2 = slowR * slowR, touch2 = touchR, max2 = r * r;
		int i2 = instant * instant;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int[] o : OFFSETS) {
			int d2 = o[3];
			if (d2 > max2) break;
			m.set(pos.getX() + o[0], pos.getY() + o[1], pos.getZ() + o[2]);
			BlockState s = reader.get(m);
			if (s == null) continue;
			int tf = flags.getInt(s.getBlock());
			if ((tf & TARGET) == 0) continue;
			boolean slowT = (tf & MELTABLE) == 0;
			int reach2 = !slowT ? fast2 : (tf & LAVA_ONLY) != 0 ? touch2 : slow2;
			boolean saltOk = (tf & SALTABLE) != 0 && d2 <= s2;
			boolean heatOk = d2 <= reach2 && !(s.is(BlockTags.SNOW) && keepsSnow(reader, m));
			if (heatOk && d2 <= i2 && s.is(BlockTags.SNOW)) {
				meltTo(level, m.immutable(), s, Blocks.AIR.defaultBlockState());
				continue;
			}
			if (saltOk || heatOk) {
				if (c.meltTickInterval() > 0) {
					schedule(level, m, s.getBlock(), random, c.meltTickInterval());
				} else if (random.nextDouble() < chance(s, tf, c)) { // scheduling off: one chance roll per random tick
					BlockPos at = m.immutable();
					// the listener first: it may drop a salt layer resting on the target, which must not lose its
					// support (and pop as an item) before the vanish roll
					if (!heatOk) afterMelt(level, pos, state, random);
					if (heldMelt(level, at, s, heatOk ? 1 : SrmHeldSnow.SALT_LAYERS)) continue;
					meltTo(level, at, s, heatOk ? meltedState(s, level, slowT)
							: saltedState(s, level, c.saltSourceLayers(random)));
				}
			}
		}
	}

	/** The found source: kind, its position and state. */
	private static final class Hit {
		int kind = NONE;
		BlockState state;
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		int set(int kind, BlockState state, BlockPos pos) {
			this.kind = kind;
			this.state = state;
			this.pos.set(pos);
			return kind;
		}
	}

	/**
	 * Looks for a source in reach of the target, nearest first. {@code scheduled}: a scheduled tick, which also counts
	 * sources found only by their own tick (magma) and so keeps a magma-found target going. The meltable tier takes
	 * every fire (fireRange) and lava (lavaRange); packed ice and cryosol only magma (slowMagmaRange) and lava
	 * (slowLavaRange); blue ice and permafrost (lava_only) only touching lava. The End: touching sources only.
	 */
	private static int findSource(BlockState state, int f, ServerLevel level, BlockPos pos, boolean scheduled, Hit hit) {
		Values c = cfg;
		boolean slow = (f & MELTABLE) == 0; // in both tags: the faster rule wins
		boolean lavaOnly = slow && (f & LAVA_ONLY) != 0;
		boolean snow = state.is(BlockTags.SNOW);
		boolean heat = !(snow && keepsSnow(level, pos));
		int saltR = (f & SALTABLE) != 0 ? c.saltRange() : 0;
		int fireR = !heat || slow ? 0 : c.fireRange();
		int magmaR = !heat || lavaOnly ? 0 : slow ? c.slowMagmaRange() : c.fireRange();
		int lavaR = !heat ? 0 : lavaOnly ? 1 : slow ? c.slowLavaRange() : c.lavaRange();
		int instant = heat && snow ? c.magmaInstantRange() : 0;
		if (endContact(level, c)) {
			saltR = Math.min(saltR, 1);
			fireR = Math.min(fireR, 1);
			magmaR = Math.min(magmaR, 1);
			lavaR = Math.min(lavaR, 1);
			instant = Math.min(instant, 1);
		}
		if (saltR < 1 && fireR < 1 && magmaR < 1 && lavaR < 1) return NONE;
		int i2 = instant * instant;

		// 1. the 6 neighbors (loaded: they border a ticking chunk at most)
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (Direction d : DIRECTIONS) {
			m.setWithOffset(pos, d);
			BlockState s = level.getBlockState(m);
			int kind = sourceKind(s, saltR >= 1, fireR >= 1, magmaR >= 1, lavaR >= 1, scheduled);
			if (kind == BY_HEAT && i2 >= 1 && isMagma(s)) return hit.set(BY_MAGMA_INSTANT, s, m);
			if (kind != NONE) return hit.set(kind, s, m);
		}

		// 2. the sphere: salt only past 1 (it gives no light), fire and lava only where block light reaches;
		// on a scheduled tick also the dim sources (magma) without the light gate
		int saltScan = saltR >= 2 ? saltR : 0;
		int heatR = Math.max(fireR, Math.max(magmaR, lavaR));
		boolean lit = heatR >= 2 && blockLit(level, pos, m);
		int dimR = scheduled ? Math.max(fireR, magmaR) : 0;
		int r = Math.max(saltScan, Math.max(lit ? heatR : 0, dimR));
		if (r < 2) return NONE;
		int s2 = saltScan * saltScan, f2 = fireR * fireR, m2 = magmaR * magmaR, l2 = lit ? lavaR * lavaR : 0;
		int max2 = r * r;
		ChunkReader reader = new ChunkReader(level);
		for (int[] o : OFFSETS) {
			int d2 = o[3];
			if (d2 == 1) continue; // done above
			if (d2 > max2) break;
			m.set(pos.getX() + o[0], pos.getY() + o[1], pos.getZ() + o[2]);
			BlockState s = reader.get(m);
			if (s == null) continue;
			int sf = flags.getInt(s.getBlock());
			if (d2 <= s2 && (sf & SALT) != 0) return hit.set(BY_SALT, s, m);
			if ((sf & FIRE) != 0 && fireActive(s)) {
				boolean isMagma = (sf & MAGMA) != 0;
				boolean dim = (sf & DRIVEN) != 0;
				if ((dim ? scheduled : lit) && d2 <= (isMagma ? m2 : f2)) {
					if (d2 <= i2 && isMagma) return hit.set(BY_MAGMA_INSTANT, s, m);
					return hit.set(BY_HEAT, s, m);
				}
			}
			if (d2 <= l2 && ((sf & LAVA) != 0 || isLava(s))) return hit.set(BY_HEAT, s, m);
		}
		return NONE;
	}

	private static int sourceKind(BlockState s, boolean salt, boolean fire, boolean magma, boolean lava, boolean scheduled) {
		int f = flags.getInt(s.getBlock());
		if (salt && (f & SALT) != 0) return BY_SALT;
		if ((f & FIRE) != 0 && ((f & MAGMA) != 0 ? magma : fire) && (scheduled || (f & DRIVEN) == 0) && fireActive(s))
			return BY_HEAT;
		if (lava && ((f & LAVA) != 0 || isLava(s))) return BY_HEAT;
		return NONE;
	}

	private static void meltBy(ServerLevel level, BlockPos pos, BlockState state, int f, Hit hit, RandomSource random) {
		if (hit.kind == BY_SALT) {
			afterMelt(level, hit.pos, hit.state, random); // before the melt, see sourceTick
			if (heldMelt(level, pos, state, SrmHeldSnow.SALT_LAYERS)) return;
			meltTo(level, pos, state, saltedState(state, level, cfg.saltSourceLayers(random)));
		} else if (hit.kind == BY_MAGMA_INSTANT) {
			meltTo(level, pos, state, Blocks.AIR.defaultBlockState());
		} else {
			if (heldMelt(level, pos, state, 1)) return;
			meltTo(level, pos, state, meltedState(state, level, (f & MELTABLE) == 0));
		}
	}

	/**
	 * Chance per tick: a snow layer its own (G7.10), packed ice and the rest of the slow tier the low one; sluggish
	 * targets (snow bricks, E1) a fraction of theirs.
	 */
	private static double chance(BlockState state, int f, Values c) {
		double base = state.getBlock() instanceof SnowLayerBlock ? c.snowLayerMeltChance()
				: (f & MELTABLE) == 0 ? c.slowMeltChance() : c.meltChance();
		return (f & SLUGGISH) != 0 ? base * c.sluggishMeltFactor() : base;
	}

	/** A scheduled melt tick at about {@code interval} (75 to 125 percent, so a field does not melt in lockstep). */
	private static void schedule(ServerLevel level, BlockPos pos, Block block, RandomSource random, int interval) {
		if (interval <= 0 || block instanceof FrostedIceBlock) return;
		long now = level.getGameTime();
		long at = ticks(level).arm(pos.asLong(), now, scheduleDelay(interval, random));
		// another tick already pending on the block (vanilla keeps one per position and block): it comes first and
		// re-arms this one (onScheduledTick, EARLY)
		if (level.getBlockTicks().hasScheduledTick(pos, block)) return;
		level.scheduleTick(pos.immutable(), block, (int) Math.max(1, at - now));
	}

	/** Melt ticks scheduled per level (MeltTicks), in memory; dropped with the level. */
	private static final Map<ServerLevel, MeltTicks> TICKS = new WeakHashMap<>();

	private static MeltTicks ticks(ServerLevel level) {
		return TICKS.computeIfAbsent(level, l -> new MeltTicks());
	}

	static int scheduleDelay(int interval, RandomSource random) {
		return Math.max(1, interval * 3 / 4 + random.nextInt(interval / 2 + 1));
	}

	/** A salt source is melting a target: tell the listener (B3), before the target changes. */
	private static void afterMelt(ServerLevel level, BlockPos source, BlockState s, RandomSource random) {
		SaltMeltListener l = saltListener;
		if (l != null && (flags.getInt(s.getBlock()) & SALT) != 0) l.onSaltMelt(level, source.immutable(), s, random);
	}

	/** Snow on this position rests on a keeps_snow block (blue ice, IW permafrost): heat and light leave it (G6 4b). */
	private static boolean keepsSnow(ServerLevel level, BlockPos pos) {
		return (flags.getInt(level.getBlockState(pos.below()).getBlock()) & KEEPS_SNOW) != 0;
	}

	private static boolean keepsSnow(ChunkReader reader, BlockPos pos) {
		BlockState below = reader.get(pos.below());
		return below != null && (flags.getInt(below.getBlock()) & KEEPS_SNOW) != 0;
	}

	private static boolean isMagma(BlockState s) {
		return (flags.getInt(s.getBlock()) & MAGMA) != 0;
	}

	/** Any block of the magma tag within r of pos (palette check of the sections in reach first). */
	private static boolean magmaWithin(ServerLevel level, BlockPos pos, int r) {
		if (r < 1) return false;
		ChunkReader reader = new ChunkReader(level);
		if (!reader.mayHave(pos, r, ChunkReader.MAGMA_PRED)) return false;
		int max2 = Math.min(r, MAX_RANGE) * Math.min(r, MAX_RANGE);
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int[] o : OFFSETS) {
			if (o[3] > max2) break;
			m.set(pos.getX() + o[0], pos.getY() + o[1], pos.getZ() + o[2]);
			BlockState s = reader.get(m);
			if (s != null && isMagma(s)) return true;
		}
		return false;
	}

	private static boolean isLava(BlockState s) {
		FluidState fluid = s.getFluidState();
		return !fluid.isEmpty() && fluid.is(FluidTags.LAVA);
	}

	/** A block with a lit property burns only while lit (campfires, braziers, candelabras). */
	private static boolean fireActive(BlockState s) {
		return !s.hasProperty(BlockStateProperties.LIT) || s.getValue(BlockStateProperties.LIT);
	}

	/** Block light at the target or a neighbor (an opaque target such as a snow block holds none itself). */
	private static boolean blockLit(ServerLevel level, BlockPos pos, BlockPos.MutableBlockPos m) {
		if (level.getBrightness(LightLayer.BLOCK, pos) > 0) return true;
		for (Direction d : DIRECTIONS) {
			m.setWithOffset(pos, d);
			if (level.getBrightness(LightLayer.BLOCK, m) > 0) return true;
		}
		return false;
	}

	/**
	 * Snow! Real Magic's snow-holding fence, wall, gate, slab or stairs: heat takes 1 layer, salt
	 * {@link SrmHeldSnow#SALT_LAYERS} (CS-162), the last ones leave the bare block. False when the block holds no snow.
	 */
	private static boolean heldMelt(ServerLevel level, BlockPos pos, BlockState state, int layers) {
		if (!SrmHeldSnow.isHolder(state)) return false;
		if (!SrmHeldSnow.melt(level, pos, state, layers)) return false;
		level.levelEvent(2001, pos, Block.getId(Blocks.SNOW.defaultBlockState()));
		return true;
	}

	private static void meltTo(ServerLevel level, BlockPos pos, BlockState state, BlockState to) {
		if (to.getBlock() != state.getBlock()) {
			// Snow! Real Magic: a snowy plant, fence, wall, slab or stairs melts to the block it holds
			BlockState held = SnowRealMagic.held(level, pos, state);
			if (held != null) to = held;
		}
		level.setBlockAndUpdate(pos, to);
		level.levelEvent(2001, pos, Block.getId(state)); // the block's break particles and sound
	}

	private static Map<Block, BlockState> steps() {
		List<? extends String> src = AtmosphereConfig.MELTING.slowSteps.get();
		if (src != stepsSource) {
			steps = parseRows(src);
			stepsSource = src;
		}
		return steps;
	}

	private static Map<Block, BlockState> meltProducts() {
		List<? extends String> src = AtmosphereConfig.MELTING.meltProducts.get();
		if (src != productsSource) {
			meltProducts = parseRows(src);
			productsSource = src;
		}
		return meltProducts;
	}

	private static Map<Block, BlockState> saltProducts() {
		List<? extends String> src = AtmosphereConfig.MELTING.saltProducts.get();
		if (src != saltSource) {
			saltProducts = parseRows(src);
			saltSource = src;
		}
		return saltProducts;
	}

	private static Map<Block, BlockState> parseRows(List<? extends String> rows) {
		Map<Block, BlockState> map = new IdentityHashMap<>();
		for (String row : rows) {
			int eq = row.indexOf('=');
			Block from = block(row.substring(0, eq)), to = block(row.substring(eq + 1));
			if (from != null && to != null) map.put(from, to.defaultBlockState());
		}
		return map;
	}

	private static Block block(String id) {
		ResourceLocation rl = ResourceLocation.tryParse(id);
		if (rl == null || !ForgeRegistries.BLOCKS.containsKey(rl)) return null;
		return ForgeRegistries.BLOCKS.getValue(rl);
	}

	private static int[][] buildOffsets() {
		List<int[]> out = new ArrayList<>();
		int r2 = MAX_RANGE * MAX_RANGE;
		for (int dx = -MAX_RANGE; dx <= MAX_RANGE; dx++)
			for (int dy = -MAX_RANGE; dy <= MAX_RANGE; dy++)
				for (int dz = -MAX_RANGE; dz <= MAX_RANGE; dz++) {
					int d2 = dx * dx + dy * dy + dz * dz;
					if (d2 != 0 && d2 <= r2) out.add(new int[]{dx, dy, dz, d2});
				}
		int[][] arr = out.toArray(new int[0][]);
		Arrays.sort(arr, (a, b) -> Integer.compare(a[3], b[3]));
		return arr;
	}

	/** Reads block states only from chunks already loaded, never loading or generating one; caches the last chunk. */
	private static final class ChunkReader {
		static final Predicate<BlockState> MAGMA_PRED = s -> (flags.getInt(s.getBlock()) & MAGMA) != 0;
		private final ServerLevel level;
		private int cx = Integer.MIN_VALUE, cz = Integer.MIN_VALUE;
		private LevelChunk chunk;

		ChunkReader(ServerLevel level) {
			this.level = level;
		}

		BlockState get(BlockPos p) {
			if (level.isOutsideBuildHeight(p)) return null;
			LevelChunk c = chunkAt(p.getX() >> 4, p.getZ() >> 4);
			return c == null ? null : c.getBlockState(p);
		}

		private LevelChunk chunkAt(int x, int z) {
			if (x != cx || z != cz) {
				cx = x;
				cz = z;
				chunk = level.getChunkSource().getChunkNow(x, z);
			}
			return chunk;
		}

		/** Whether any loaded section in the cube of radius r around pos holds a melting target ({@link MeltSection}). */
		boolean hasTarget(BlockPos pos, int r) {
			return any(pos, r, section -> ((MeltSection) section).creativeatmosphere$meltTargets() > 0);
		}

		/** Whether any loaded section in the cube of radius r around pos may hold a matching state (palette check). */
		boolean mayHave(BlockPos pos, int r, Predicate<BlockState> what) {
			return any(pos, r, section -> section.maybeHas(what));
		}

		private boolean any(BlockPos pos, int r, Predicate<LevelChunkSection> what) {
			int minY = Math.max(level.getMinBuildHeight(), pos.getY() - r);
			int maxY = Math.min(level.getMaxBuildHeight() - 1, pos.getY() + r);
			if (minY > maxY) return false;
			for (int x = (pos.getX() - r) >> 4; x <= (pos.getX() + r) >> 4; x++)
				for (int z = (pos.getZ() - r) >> 4; z <= (pos.getZ() + r) >> 4; z++) {
					LevelChunk c = chunkAt(x, z);
					if (c == null) continue;
					for (int i = c.getSectionIndex(minY), top = c.getSectionIndex(maxY); i <= top; i++) {
						LevelChunkSection section = c.getSection(i);
						if (!section.hasOnlyAir() && what.test(section)) return true;
					}
				}
			return false;
		}
	}
}
