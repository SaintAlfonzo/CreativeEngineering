package com.SaintAlfonzo.creativeworldgen.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Sky Structures' floating islands placed above the ground and the sea, one per hit (TODO structures/terrain #5).
 *
 * Sky Structures 1.0.0 is not a structure mod: its 9 islands (grass_island, the oak / spruce / birch / acacia / jungle /
 * dark oak / bees variants and the blacksmith island) are features added to every biome at raw_generation
 * (forge:add_features, forge:any). Each feature, per chunk, rolls 150 in 1,000,000 (blacksmith 130), then places its
 * template 1 or 2 times, each at a random spot of the chunk at OCEAN_FLOOR_WG + 16..79. Two faults:
 * <ul>
 *   <li>OCEAN_FLOOR_WG is the seabed: over an ocean (floor y 30 to 45) the island lands at y 46 to 124, often under the
 *       sea surface (y 63), and floods.</li>
 *   <li>The second placement in the same chunk puts a second copy within 16 blocks of the first: two islands stacked
 *       or overlapping.</li>
 * </ul>
 * mixin/ConfiguredFeatureSkyIslandsMixin answers ConfiguredFeature#place for any feature registered under
 * {@code sky_structures} with {@link #place}: a thirteenth of the roll, the same dimension check (Overworld only), template,
 * mirror, rotation and processor as the mod, but one island per hit, none over the mountain peaks (biome tag
 * {@code creativeworldgen:land/peaks}, biome_fits.json), and at y {@link #MIN_Y} to {@link #MAX_Y} ({@link #height};
 * structures/sky #3 and #4). The ground and any water under its footprint (center and corners) only push it higher.
 *
 * BIOME AND RATE (sky-structures #1, plan_scratchpad_1214.md R31): the nine rolls together come to 98 in 1,000,000 chunks,
 * about one island per 100 x 100 chunks (443, one per 47 x 47, at a third of the mod's rolls), and the island that
 * stands is the one of the biome below it ({@link #variant}): the tree of its tag {@code creativeworldgen:sky_island/<wood>}
 * (tools/gen_sky_island_biomes.py, table feature_writeup/sky_islands_by_biome.csv), the bees only over oaks, the plain grass
 * island over every biome without a tag. The blacksmith's stays what it is. The grouped structure does the same
 * ({@link SkyIslandStructure}).
 *
 * {@code /place feature sky_structures:<island>} skips the 150-in-a-million roll (the level is not a WorldGenRegion
 * there), so one command places one island. Islands placed are counted per template and by base (sea or land) and
 * logged at server stop ({@code [sky-islands] placed N: ...}).
 */
public final class SkyIslands {

	private static final Logger LOG = LogManager.getLogger("creativeworldgen/sky-islands");

	public static final String NAMESPACE = "sky_structures";
	/** Where an island's lowest block goes. */
	static final int MIN_Y = 150;
	static final int MAX_Y = 230;
	/** Free blocks kept between an island and the ground or water below it. */
	static final int MIN_GAP = 16;
	/** {@link #height}: no room under the build limit. */
	static final int NO_ROOM = Integer.MIN_VALUE;

	/** Rolls per million the mod makes, divided by this. */
	static final int RARER = 13;

	/** The mountain peak biomes: no floating structure there (the island structure's fit leaves them out too). */
	private static final TagKey<Biome> PEAKS = TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation("creativeworldgen", "land/peaks"));

	/** Wood -> its template; the biome tag has the wood's name. */
	static final Map<String, String> WOODS = Map.of("oak", "grass_island_oak", "birch", "grass_island_birch", "spruce", "grass_island_spruce",
			"dark_oak", "grass_island_darkoak", "acacia", "grass_island_acacia", "jungle", "grass_island_jungle");
	private static final Map<String, TagKey<Biome>> TAGS = WOODS.keySet().stream().collect(java.util.stream.Collectors.toMap(w -> w,
			w -> TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation("creativeworldgen", "sky_island/" + w))));

	/** The template that belongs over {@code biome} when the mod rolled {@code rolled}. */
	static ResourceLocation variant(ResourceLocation rolled, Holder<Biome> biome) {
		if (rolled.getPath().equals("sky_grass_blacksmith")) return rolled;
		for (Map.Entry<String, TagKey<Biome>> e : TAGS.entrySet()) {
			if (!biome.is(e.getValue())) continue;
			if (e.getKey().equals("oak") && rolled.getPath().equals("grass_island_bees")) return rolled;
			return new ResourceLocation(NAMESPACE, WOODS.get(e.getKey()));
		}
		return new ResourceLocation(NAMESPACE, "grass_island");
	}

	record Island(ResourceLocation template, int chance) {}

	/** Feature -> its island, or empty for every other feature. Features are registry singletons (identity keys). */
	private static final Map<Feature<?>, Optional<Island>> ISLANDS = new ConcurrentHashMap<>();

	/** "template over sea|land" -> islands placed since the server started. */
	private static final Map<String, LongAdder> PLACED = new ConcurrentHashMap<>();

	private SkyIslands() {}

	static Optional<Island> island(Feature<?> feature) {
		Optional<Island> known = ISLANDS.get(feature);
		if (known != null) return known;
		return ISLANDS.computeIfAbsent(feature, f -> {
			ResourceLocation key = ForgeRegistries.FEATURES.getKey(f);
			if (key == null || !NAMESPACE.equals(key.getNamespace())) return Optional.empty();
			// The blacksmith island's feature and template names differ; the others share the name.
			boolean smith = key.getPath().equals("grass_island_blacksmith");
			return Optional.of(new Island(new ResourceLocation(NAMESPACE, smith ? "sky_grass_blacksmith" : key.getPath()), (smith ? 130 : 150) / RARER));
		});
	}

	/** ConfiguredFeature#place for a Sky Structures feature: whether an island was placed; null for any other feature. */
	public static Boolean place(Feature<?> feature, WorldGenLevel level, RandomSource random, BlockPos origin) {
		Optional<Island> found = island(feature);
		if (found.isEmpty()) return null;
		Island island = found.get();
		ServerLevel server = level.getLevel();
		if (server.dimension() != Level.OVERWORLD) return false;
		if (level instanceof WorldGenRegion && random.nextInt(1_000_000) + 1 > island.chance()) return false;
		int x = origin.getX() + random.nextInt(16);
		int z = origin.getZ() + random.nextInt(16);
		// /place feature keeps the island it names and works anywhere, so each can still be looked at
		ResourceLocation id = island.template();
		if (level instanceof WorldGenRegion) {
			Holder<Biome> below = level.getBiome(new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z));
			if (below.is(PEAKS)) return false;
			id = variant(id, below);
		}
		StructureTemplate template = server.getStructureManager().getOrCreate(id);
		StructurePlaceSettings settings = new StructurePlaceSettings()
				.setMirror(Mirror.values()[random.nextInt(2)])
				.setRotation(Rotation.values()[random.nextInt(3)])
				.setRandom(random)
				.addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
				.setIgnoreEntities(false);
		BoundingBox box = template.getBoundingBox(settings, new BlockPos(x, 0, z));
		// WORLD_SURFACE_WG counts water, so the base is the sea surface over water and the ground on land.
		int base = server.getSeaLevel();
		boolean overWater = false;
		int[][] points = { { (box.minX() + box.maxX()) / 2, (box.minZ() + box.maxZ()) / 2 }, { box.minX(), box.minZ() },
				{ box.minX(), box.maxZ() }, { box.maxX(), box.minZ() }, { box.maxX(), box.maxZ() } };
		for (int[] p : points) {
			int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, p[0], p[1]);
			if (surface > level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, p[0], p[1])) overWater = true;
			base = Math.max(base, surface);
		}
		int y = height(MIN_Y + random.nextInt(MAX_Y - MIN_Y + 1), base, box.getYSpan(), level.getMaxBuildHeight());
		if (y == NO_ROOM) return false;
		BlockPos pos = new BlockPos(x, y, z);
		boolean placed = template.placeInWorld(level, pos, pos, settings, random, 2);
		if (placed) PLACED.computeIfAbsent(id.getPath() + (overWater ? " over water" : " over land"), k -> new LongAdder()).increment();
		if (placed) LOG.debug("[sky-islands] {} at {} {} {} (base y {})", id, x, y, z, base);
		return placed;
	}

	/**
	 * The height of an island's lowest block: {@code wanted}, or {@link #MIN_GAP} above {@code base} (the highest ground
	 * or water below it) where that is higher; {@link #NO_ROOM} when it would reach the build limit there.
	 */
	static int height(int wanted, int base, int span, int buildLimit) {
		int y = Math.max(wanted, base + MIN_GAP);
		return y + span >= buildLimit ? NO_ROOM : y;
	}

	@SubscribeEvent
	public static void onServerStopping(ServerStoppingEvent event) {
		Map<String, Long> counts = new TreeMap<>();
		PLACED.forEach((k, v) -> counts.put(k, v.sum()));
		PLACED.clear();
		long total = counts.values().stream().mapToLong(Long::longValue).sum();
		LOG.info("[sky-islands] placed {}: {}", total, counts);
	}
}
