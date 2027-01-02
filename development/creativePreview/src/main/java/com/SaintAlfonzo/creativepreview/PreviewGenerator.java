// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.feature.DiskFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

/** The pack's terrain with the land, ranges, biomes, lakes and rivers of one world file, and nothing outside its outline. */
public final class PreviewGenerator extends NoiseBasedChunkGenerator {
	public static final Codec<PreviewGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(
			RegistryOps.retrieveRegistry(Registry.STRUCTURE_SET_REGISTRY).forGetter(g -> g.structureSets),
			RegistryOps.retrieveRegistry(Registry.NOISE_REGISTRY).forGetter(g -> g.noises),
			RegistryOps.retrieveRegistry(Registry.BIOME_REGISTRY).forGetter(g -> g.biomes),
			NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(g -> g.plain),
			Codec.STRING.fieldOf("world").forGetter(g -> g.world.name)).apply(i, i.stable(PreviewGenerator::make)));
	/** The ground of the chunk whose grass and sand are being laid on this thread ({@code SurfaceContextMixin}). */
	public static final ThreadLocal<short[]> TOPS = new ThreadLocal<>();

	public final PreviewWorld world;
	private final Registry<NormalNoise.NoiseParameters> noises;
	private final Registry<Biome> biomes;
	private final Holder<NoiseGeneratorSettings> plain;
	private final Map<Long, Shaper.Columns> columns = new ConcurrentHashMap<>();
	private static final Set<String> POND = Set.of("terralith:highlands/lake", "terralith:mountains/misty/tuff_lake", "terralith:mountains/misty/v_lake", "terralith:taiga/birch/pond");
	private volatile Set<PlacedFeature> wanted;

	private PreviewGenerator(Registry<StructureSet> sets, Registry<NormalNoise.NoiseParameters> noises, Registry<Biome> biomes,
							 Holder<NoiseGeneratorSettings> plain, Holder<NoiseGeneratorSettings> changed, PreviewWorld world) {
		super(sets, noises, PreviewBiomes.of(world, biomes), changed);
		this.world = world;
		this.noises = noises;
		this.biomes = biomes;
		this.plain = plain;
	}

	private static PreviewGenerator make(Registry<StructureSet> sets, Registry<NormalNoise.NoiseParameters> noises, Registry<Biome> biomes,
										 Holder<NoiseGeneratorSettings> plain, String name) {
		PreviewWorld w = PreviewWorlds.get(name);
		if (w == null) throw new IllegalStateException("This save needs the world file creativepreview/" + name + ".zip in the game folder");
		Fields f = new Fields(w);
		NoiseGeneratorSettings s = plain.value();
		NoiseGeneratorSettings t = new NoiseGeneratorSettings(new NoiseSettings(-64, PreviewWorlds.HEIGHT, s.noiseSettings().noiseSizeHorizontal(), s.noiseSettings().noiseSizeVertical()), s.defaultBlock(), s.defaultFluid(), s.noiseRouter().mapAll(f), s.surfaceRule(),
				s.spawnTarget(), s.seaLevel(), true, s.aquifersEnabled(), false, s.useLegacyRandomSource());
		if (f.found.size() != 5) throw new IllegalStateException("Creative Preview found only these formulas to replace: " + f.found + "; is Tectonic's data pack on?");
		return new PreviewGenerator(sets, noises, biomes, plain, Holder.direct(t), w);
	}

	@Override
	protected @NotNull Codec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	/** Trees, plants, rocks, ice and the sand and clay of river beds; no ores, dungeons, geodes, springs or lava lakes. */
	public boolean wants(PlacedFeature feature) {
		Set<PlacedFeature> w = wanted;
		if (w == null) {
			w = Collections.newSetFromMap(new IdentityHashMap<>());
			for (Holder<Biome> b : biomeSource.possibleBiomes()) {
				List<HolderSet<PlacedFeature>> steps = b.value().getGenerationSettings().features();
				for (int i = 0; i < steps.size(); i++) {
					GenerationStep.Decoration step = i < GenerationStep.Decoration.values().length ? GenerationStep.Decoration.values()[i] : GenerationStep.Decoration.VEGETAL_DECORATION;
					boolean all = switch (step) {
						case RAW_GENERATION, LOCAL_MODIFICATIONS, SURFACE_STRUCTURES, VEGETAL_DECORATION, TOP_LAYER_MODIFICATION -> true;
						default -> false;
					};
					for (Holder<PlacedFeature> h : steps.get(i))
						if (!pond(h) && (all || h.value().feature().value().feature() instanceof DiskFeature)) w.add(h.value());
				}
			}
			wanted = w;
		}
		return w.contains(feature);
	}

	/** Trees with low leaves, boulders, icicles and ponds stay away from rivers and lakes (RIV-123, RIV-124, RIV-132). */
	public boolean keepsOff(ConfiguredFeature<?, ?> f, RandomSource random, BlockPos pos) {
		boolean tree = f.config() instanceof TreeConfiguration, rock = f.feature() == Feature.FOREST_ROCK, icicles = f.feature().getClass().getSimpleName().startsWith("Icicle");
		if (!tree && !rock && !icicles || !inside(new ChunkPos(pos))) return false;
		double d = world.water(pos.getX() + .5, pos.getZ() + .5);
		if (rock) return d < 7;
		if (icicles) return d < 9 && pos.getY() > 62;
		if (d >= 10 || Palette.has(world.biomes[world.biome(pos.getX(), pos.getZ())], "mangrove")) return false;
		if (d < 2) return true;
		TreeConfiguration t = (TreeConfiguration) f.config();
		RandomSource own = RandomSource.create(pos.asLong());
		int high = t.trunkPlacer.getTreeHeight(own);
		return high - t.foliagePlacer.foliageHeight(own, high, t) < 5;
	}

	/** Terralith's own ponds, except in land that is built around them. */
	private boolean pond(Holder<PlacedFeature> h) {
		return h.unwrapKey().map(k -> k.location().toString()).filter(POND::contains).isPresent();
	}

	private boolean inside(ChunkPos p) {
		return world.inside(p.x, p.z);
	}

	private Shaper.Columns of(ChunkAccess chunk) {
		return columns.computeIfAbsent(chunk.getPos().toLong(), k -> Shaper.columns(world, chunk));
	}

	@Override
	public @NotNull CompletableFuture<ChunkAccess> fillFromNoise(@NotNull Executor executor, @NotNull Blender blender, @NotNull RandomState random, @NotNull StructureManager structures, @NotNull ChunkAccess chunk) {
		if (!inside(chunk.getPos())) return CompletableFuture.completedFuture(chunk);
		return super.fillFromNoise(executor, blender, random, structures, chunk).thenApplyAsync(c -> {
			Shaper.shape(c, of(c));
			return c;
		}, net.minecraft.Util.backgroundExecutor());
	}

	@Override
	public void buildSurface(@NotNull WorldGenRegion region, @NotNull StructureManager structures, @NotNull RandomState random, @NotNull ChunkAccess chunk) {
		if (!inside(chunk.getPos())) return;
		TOPS.set(Shaper.tops(of(chunk)));
		try {
			super.buildSurface(region, structures, random, chunk);
		} finally {
			TOPS.remove();
		}
		Palette.lay(world, chunk, of(chunk));
	}

	@Override
	public void applyCarvers(@NotNull WorldGenRegion region, long seed, @NotNull RandomState random, @NotNull BiomeManager biomeManager, @NotNull StructureManager structures, @NotNull ChunkAccess chunk, GenerationStep.@NotNull Carving step) {
		if (!inside(chunk.getPos())) return;
		super.applyCarvers(region, seed, random, biomeManager, structures, chunk, step);
		Shaper.mend(chunk, of(chunk));
	}

	@Override
	public void applyBiomeDecoration(@NotNull WorldGenLevel level, @NotNull ChunkAccess chunk, @NotNull StructureManager structures) {
		Shaper.Columns c = columns.remove(chunk.getPos().toLong());
		if (!inside(chunk.getPos())) return;
		super.applyBiomeDecoration(level, chunk, structures);
		Growth.grow(level, world, chunk.getPos(), c == null ? Shaper.columns(world, chunk) : c);
	}

	@Override
	public void spawnOriginalMobs(@NotNull WorldGenRegion region) {
	}

	@Override
	public @NotNull Stream<Holder<StructureSet>> possibleStructureSets() {
		return Stream.empty();
	}

	@Override
	public void createStructures(@NotNull RegistryAccess access, @NotNull RandomState random, @NotNull StructureManager structures, @NotNull ChunkAccess chunk, @NotNull StructureTemplateManager templates, long seed) {
	}

	@Override
	public void createReferences(@NotNull WorldGenLevel level, @NotNull StructureManager structures, @NotNull ChunkAccess chunk) {
	}

	@Override
	public @Nullable Pair<BlockPos, Holder<Structure>> findNearestMapStructure(@NotNull ServerLevel level, @NotNull HolderSet<Structure> wanted, @NotNull BlockPos pos, int radius, boolean skip) {
		return null;
	}
}
