// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.drift;

import com.SaintAlfonzo.creativeworldgen.worldgen.drift.DriftMath.Kind;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/**
 * Snow drifts (plan_cold_sweat.md 6.6). The chunk's surface biome at its center picks the group (6.6.1): open snow
 * rolls a snowfield, snowy forests a small patch and a shallow buried ball, mountains a buried ball and a mound with a
 * pocket, the ice marsh a buried ball; each shape at its own one-in-N-chunks rate (6.6.2, config), so a chunk may get
 * two, and drifts may merge (CS-98 with CS-112).
 * <ul>
 * <li><b>Spot</b>: {@code attempts} centers in the middle half of the chunk (so the largest shape stays inside the
 * 3x3 chunks a feature may write); each is scored by the share of the shape's columns at a usable height, traps also by
 * how much of the ring just outside the rim stands at least as high as the center (enclosed sides). The best spot over
 * {@code minFit} wins (SD-7). Spots touching any structure piece other than a ruin are skipped (WD-H2), and deep traps
 * (balls, mounds) never come within {@code spawnSafeRadius} of the world spawn (WD-H4).</li>
 * <li><b>Columns</b> ({@link DriftMath#column}): flat shapes rise at most 1 block and replace whole ground blocks for
 * the rest (6.6.3); traps keep the spot's level (hollows filled, mounds raised 1 or 2 blocks) and dig the depth out.
 * No surface stands more than 1 block over its own ground but a mound's (CS-112). The top of each column varies by
 * 1 or 2 layers (CS-98).
 * Ground turns into snow only in {@code #creativeworldgen:snow_drift/ground}, only under columns that see the sky
 * (SD-6), never beside a fluid or an opening. No snow wall is taller than a block ({@link DriftMath#smooth}).</li>
 * <li><b>Cells</b>: {@code minecraft:snow} layers, 8 to a full cell (SN-1); with {@code debugGlass} every full cell is
 * glass. Logs, leaves and solid blocks stop a column (WD-H3); a small plant at the bottom of an undug column on its own
 * ground becomes a Snow! Real Magic snowy plant holding at most 3 layers (CS-99), others are snowed over. The block under the snow becomes cryosol, or
 * permafrost under more than 16 layers (WD-H6), where it is soil.</li>
 * <li><b>Corpse</b> ({@code biomes #21}): one in {@code corpseOneIn} deep traps gets a frozen corpse at the bottom of
 * its deepest middle column ({@link FrozenCorpse}).</li>
 * </ul>
 * Worldgen only: placed snow is not storm snow, so Creative Atmosphere's storm melt never takes it back.
 */
public class SnowDriftFeature extends Feature<NoneFeatureConfiguration> {

	public SnowDriftFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	/** The shapes of 6.6.2: width in blocks, center pile in layers, spots (snowfields), mound height in blocks. */
	enum Shape {
		SNOWFIELD(Kind.FLAT, 16, 32, 8, 16, 24, 0, 0), // centers 8 to 16 layers (CS-128, was 4 to 16)
		FOREST_PATCH(Kind.FLAT, 4, 8, 4, 16, 0, 0, 0),
		FOREST_BALL(Kind.TRAP, 6, 9, 32, 48, 0, 0, 0),
		MOUNTAIN_BALL(Kind.TRAP, 6, 10, 40, 64, 0, 0, 0),
		MOUND(Kind.TRAP, 5, 8, 32, 56, 0, 1, 2);

		final Kind kind;
		final int minWidth, maxWidth, minLayers, maxLayers, spotLayers, minRise, maxRise;

		Shape(Kind kind, int minWidth, int maxWidth, int minLayers, int maxLayers, int spotLayers, int minRise, int maxRise) {
			this.kind = kind;
			this.minWidth = minWidth;
			this.maxWidth = maxWidth;
			this.minLayers = minLayers;
			this.maxLayers = maxLayers;
			this.spotLayers = spotLayers;
			this.minRise = minRise;
			this.maxRise = maxRise;
		}

		boolean deepTrap() {
			return kind == Kind.TRAP;
		}
	}

	/** The rolled plan of one drift: size, depth, rim wobble and (snowfields) the deep spots. */
	static final class Plan {
		Shape shape;
		double radius, aspect, angle, phase1, phase2;
		int centerLayers, rise;
		double[] noise = new double[6];
		double[][] spots = new double[0][];

		double dn(int dx, int dz) {
			return DriftMath.dn(dx, dz, radius, aspect, angle, phase1, phase2);
		}

		/** The column's wanted pile before the ground is considered. */
		int layers(int dx, int dz) {
			double d = dn(dx, dz);
			if (d >= 1.0) return 0;
			if (shape.kind == Kind.TRAP) return DriftMath.layers(centerLayers, DriftMath.bowl(d));
			double base = centerLayers;
			if (shape == Shape.SNOWFIELD) {
				// 8 to 16 across the field (two slow waves, CS-128), deep spots up to spotLayers
				double w = 0.5 + 0.25 * Math.sin(dx * noise[0] + noise[1]) + 0.25 * Math.sin(dz * noise[2] + noise[3]);
				base = shape.minLayers + (shape.maxLayers - shape.minLayers) * w;
				for (double[] s : spots) {
					double ex = dx - s[0], ez = dz - s[1];
					double g = Math.exp(-(ex * ex + ez * ez) / (2.0 * s[2] * s[2]));
					base = Math.max(base, base + (shape.spotLayers - base) * g);
				}
			} else {
				base += 2.0 * Math.sin(dx * noise[0] + noise[1]) * Math.sin(dz * noise[2] + noise[3]);
			}
			return DriftMath.layers(base, DriftMath.flatFalloff(d));
		}
	}

	/** The ground of one column, read before anything is written. */
	static final class Column {
		int ground = Integer.MIN_VALUE; // y of the ground block
		boolean usable, skyOpen;
		int diggable;
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		SnowDrifts.Cfg cfg = SnowDrifts.Cfg.get();
		if (!cfg.enabled()) return false;
		WorldGenLevel level = ctx.level();
		RandomSource r = ctx.random();
		int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
		int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x0 + 8, z0 + 8);
		Holder<Biome> biome = level.getBiome(new BlockPos(x0 + 8, top, z0 + 8));
		// every shape of the group rolls on its own: a second drift in the chunk is not canceled and may merge with
		// the first (CS-98 with CS-112, no per-chunk cap)
		boolean any = false;
		for (Shape shape : roll(biome, cfg, r)) {
			if (shape.deepTrap() && nearSpawn(level, x0 + 8, z0 + 8, cfg.spawnSafe())) continue;
			any |= placeOne(level, r, cfg, shape, x0, z0);
		}
		return any;
	}

	boolean placeOne(WorldGenLevel level, RandomSource r, SnowDrifts.Cfg cfg, Shape shape, int x0, int z0) {
		Plan plan = plan(shape, r);
		// the wobbled rim reaches 1.2 radii at most; 20 keeps every write inside the 3x3 chunks (centers 4..11 in the chunk)
		int reach = Math.min(20, (int) Math.ceil(plan.radius * 1.25) + 1);
		int w = 2 * reach + 1;

		int bestX = 0, bestZ = 0;
		double bestFit = -1;
		for (int a = 0; a < cfg.attempts(); a++) {
			int cx = x0 + 4 + r.nextInt(8), cz = z0 + 4 + r.nextInt(8);
			Column center = scan(level, cx, cz, 0);
			if (!center.usable) continue;
			double fit = fit(level, plan, cx, cz, center.ground, reach);
			if (fit <= bestFit) continue;
			if (blockedByStructure(level, cx, cz, reach, center.ground)) continue;
			bestFit = fit;
			bestX = cx;
			bestZ = cz;
		}
		if (bestFit < cfg.minFit()) return false;

		Column[] bestCols = new Column[w * w];
		Column center = scan(level, bestX, bestZ, 0);
		int maxDig = shape.kind == Kind.TRAP ? DriftMath.ceilDiv(plan.centerLayers, DriftMath.LPB) : 2;
		for (int dz = -reach; dz <= reach; dz++) {
			for (int dx = -reach; dx <= reach; dx++) {
				bestCols[(dz + reach) * w + dx + reach] = scan(level, bestX + dx, bestZ + dz, plan.dn(dx, dz) < 1.0 ? maxDig : 0);
			}
		}
		return build(level, r, cfg, plan, bestX, bestZ, center.ground, reach, bestCols);
	}

	/** The shapes rolled for a chunk of this biome: each of the group's shapes at its own one-in-N rate. */
	static java.util.List<Shape> roll(Holder<Biome> biome, SnowDrifts.Cfg cfg, RandomSource r) {
		java.util.List<Shape> out = new java.util.ArrayList<>(2);
		if (biome.is(SnowDrifts.OPEN)) {
			if (r.nextInt(cfg.snowfield()) == 0) out.add(Shape.SNOWFIELD);
		} else if (biome.is(SnowDrifts.FOREST)) {
			if (r.nextInt(cfg.forestPatch()) == 0) out.add(Shape.FOREST_PATCH);
			if (r.nextInt(cfg.forestBall()) == 0) out.add(Shape.FOREST_BALL);
		} else if (biome.is(SnowDrifts.MOUNTAIN)) {
			if (r.nextInt(cfg.mountainBall()) == 0) out.add(Shape.MOUNTAIN_BALL);
			if (r.nextInt(cfg.mound()) == 0) out.add(Shape.MOUND);
		} else if (biome.is(SnowDrifts.MARSH)) {
			if (r.nextInt(cfg.mountainBall()) == 0) out.add(Shape.MOUNTAIN_BALL);
		}
		return out;
	}

	static Plan plan(Shape shape, RandomSource r) {
		Plan p = new Plan();
		p.shape = shape;
		int width = shape.minWidth + r.nextInt(shape.maxWidth - shape.minWidth + 1);
		p.radius = width / 2.0;
		p.aspect = shape == Shape.SNOWFIELD ? 0.65 + 0.35 * r.nextDouble() : 0.85 + 0.15 * r.nextDouble();
		p.angle = r.nextDouble() * Math.PI;
		p.phase1 = r.nextDouble() * Math.PI * 2.0;
		p.phase2 = r.nextDouble() * Math.PI * 2.0;
		p.centerLayers = shape.minLayers + r.nextInt(shape.maxLayers - shape.minLayers + 1);
		p.rise = shape.maxRise > 0 ? shape.minRise + r.nextInt(shape.maxRise - shape.minRise + 1) : 0;
		for (int i = 0; i < p.noise.length; i++) {
			p.noise[i] = i % 2 == 0 ? 0.12 + 0.18 * r.nextDouble() : r.nextDouble() * Math.PI * 2.0;
		}
		if (shape == Shape.SNOWFIELD) {
			int n = 1 + r.nextInt(2);
			p.spots = new double[n][];
			for (int i = 0; i < n; i++) {
				double a = r.nextDouble() * Math.PI * 2.0, d = r.nextDouble() * p.radius * 0.4;
				p.spots[i] = new double[] {Math.cos(a) * d, Math.sin(a) * d, 1.5 + r.nextDouble() * 1.5};
			}
		}
		return p;
	}

	/** True within {@code radius} blocks of the world spawn. */
	static boolean nearSpawn(WorldGenLevel level, int x, int z, int radius) {
		if (radius <= 0) return false;
		long dx = x - level.getLevelData().getXSpawn(), dz = z - level.getLevelData().getZSpawn();
		return dx * dx + dz * dz < (long) radius * radius;
	}

	// ---- reading the ground ----

	static boolean isPlant(BlockState s) {
		if (!s.getFluidState().isEmpty()) return false;
		return s.is(Blocks.SNOW) || s.getBlock() instanceof BushBlock || s.getMaterial().isReplaceable();
	}

	static boolean isTree(BlockState s) {
		return s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS);
	}

	/**
	 * The column's ground: the first block down from the surface that is not air, a plant, snow layers, leaves or a log.
	 * Unusable over a fluid, with a fluid beside the block above it, or with a log right on the ground (a trunk).
	 * {@code maxDig} > 0 counts the ground blocks that may turn into snow: in the ground tag, solid under, solid (or the
	 * same column's snow) at the sides, no fluid in them or beside them.
	 */
	static Column scan(WorldGenLevel level, int x, int z, int maxDig) {
		Column c = new Column();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
		int min = level.getMinBuildHeight();
		boolean open = true;
		BlockState above = Blocks.AIR.defaultBlockState();
		for (; y > min; y--) {
			BlockState s = level.getBlockState(m.set(x, y, z));
			if (s.isAir()) {
				above = s;
				continue;
			}
			if (isTree(s)) {
				open = false;
				above = s;
				continue;
			}
			if (isPlant(s)) {
				above = s;
				continue;
			}
			if (!s.getFluidState().isEmpty()) return c;
			break;
		}
		if (y <= min) return c;
		c.ground = y;
		c.skyOpen = open;
		// nor where water or lava stands beside the snow's first layer
		c.usable = !above.is(BlockTags.LOGS) && !fluidBeside(level, m, x, y + 1, z);
		if (!c.usable || !open || maxDig <= 0) return c;
		int dug = 0;
		for (int yy = y; dug < maxDig && yy > min + 1; yy--) {
			BlockState s = level.getBlockState(m.set(x, yy, z));
			if (!s.is(SnowDrifts.GROUND) || !s.getFluidState().isEmpty()) break;
			BlockState under = level.getBlockState(m.set(x, yy - 1, z));
			if (under.isAir() || !under.getFluidState().isEmpty()) break;
			if (yy < y ? !closedSides(level, m, x, yy, z) : fluidBeside(level, m, x, yy, z)) break;
			dug++;
		}
		c.diggable = dug;
		return c;
	}

	/**
	 * Water or lava beside the surface block: on a lake shore the snow dug into that block was washed out by the lake
	 * wherever the water does not freeze over (biomes #23, scratch row SQ-BS-29: 1706 62 1448).
	 */
	static boolean fluidBeside(WorldGenLevel level, BlockPos.MutableBlockPos m, int x, int y, int z) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (!level.getFluidState(m.set(x + d.getStepX(), y, z + d.getStepZ())).isEmpty()) return true;
		}
		return false;
	}

	/** No air, plant or fluid beside a ground block below the surface (the snow would show a face or touch water). */
	static boolean closedSides(WorldGenLevel level, BlockPos.MutableBlockPos m, int x, int y, int z) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockState s = level.getBlockState(m.set(x + d.getStepX(), y, z + d.getStepZ()));
			if (s.isAir() || !s.getFluidState().isEmpty() || isPlant(s)) return false;
		}
		return true;
	}

	/** Share of the shape's columns (every second one) at a usable height; traps mix in the enclosed share of the rim. */
	static double fit(WorldGenLevel level, Plan plan, int cx, int cz, int hc, int reach) {
		int good = 0, total = 0, ringHigh = 0, ring = 0;
		for (int dz = -reach; dz <= reach; dz += 2) {
			for (int dx = -reach; dx <= reach; dx += 2) {
				double d = plan.dn(dx, dz);
				if (d < 1.0) {
					total++;
					Column c = scan(level, cx + dx, cz + dz, 0);
					if (!c.usable) continue;
					int dy = c.ground - hc;
					if (plan.shape.kind == Kind.FLAT ? Math.abs(dy) <= 2 : dy >= -1 && dy <= 3) good++;
				} else if (plan.shape.kind == Kind.TRAP && d < 1.35) {
					ring++;
					Column c = scan(level, cx + dx, cz + dz, 0);
					if (c.usable && c.ground >= hc) ringHigh++;
				}
			}
		}
		if (total == 0) return 0.0;
		double share = (double) good / total;
		if (plan.shape.kind == Kind.FLAT || ring == 0) return share;
		return 0.6 * share + 0.4 * ((double) ringHigh / ring);
	}

	/** True when a piece of a structure other than a ruin comes within 2 blocks of the drift's box (WD-H2). */
	static boolean blockedByStructure(WorldGenLevel level, int cx, int cz, int reach, int y) {
		BoundingBox box = new BoundingBox(cx - reach - 2, y - 12, cz - reach - 2, cx + reach + 2, y + 6, cz + reach + 2);
		Registry<Structure> registry = level.registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY);
		for (int chx = box.minX() >> 4; chx <= box.maxX() >> 4; chx++) {
			for (int chz = box.minZ() >> 4; chz <= box.maxZ() >> 4; chz++) {
				ChunkAccess c = level.getChunk(chx, chz, ChunkStatus.STRUCTURE_REFERENCES, false);
				if (c == null) continue;
				for (Map.Entry<Structure, LongSet> ref : c.getAllReferences().entrySet()) {
					if (ref.getValue().isEmpty() || isRuin(registry, ref.getKey())) continue;
					for (long startChunk : ref.getValue()) {
						ChunkAccess sc = level.getChunk(ChunkPos.getX(startChunk), ChunkPos.getZ(startChunk), ChunkStatus.STRUCTURE_STARTS, false);
						StructureStart start = sc == null ? null : sc.getStartForStructure(ref.getKey());
						if (start == null || !start.isValid() || !start.getBoundingBox().intersects(box)) continue;
						for (StructurePiece piece : start.getPieces()) {
							if (piece.getBoundingBox().intersects(box)) return true;
						}
					}
				}
			}
		}
		return false;
	}

	/** For the sand dunes ({@code worldgen/dune}): a structure piece other than a ruin within {@code reach} blocks. */
	public static boolean nearStructure(WorldGenLevel level, int cx, int cz, int reach, int y) {
		return blockedByStructure(level, cx, cz, reach, y);
	}

	static boolean isRuin(Registry<Structure> registry, Structure structure) {
		return registry.getResourceKey(structure).flatMap(registry::getHolder).map(h -> h.is(SnowDrifts.RUINS)).orElse(false);
	}

	// ---- writing ----

	boolean build(WorldGenLevel level, RandomSource r, SnowDrifts.Cfg cfg, Plan plan, int cx, int cz, int hc, int reach, Column[] cols) {
		int w = 2 * reach + 1;
		int[] floor = new int[w * w], surface = new int[w * w], capTop = new int[w * w], jitter = new int[w * w], base = new int[w * w];
		boolean[] inside = new boolean[w * w];
		boolean srm = ModList.get().isLoaded("snowrealmagic");
		int targetTop = (hc + 1) * DriftMath.LPB;
		BlockPos.MutableBlockPos cap = new BlockPos.MutableBlockPos();
		int maxFill = plan.shape == Shape.MOUND ? plan.rise * DriftMath.LPB : DriftMath.LPB;
		for (int dz = -reach; dz <= reach; dz++) {
			for (int dx = -reach; dx <= reach; dx++) {
				int i = (dz + reach) * w + dx + reach;
				Column c = cols[i];
				int groundTop = c.ground == Integer.MIN_VALUE ? Integer.MIN_VALUE / 2 : (c.ground + 1) * DriftMath.LPB;
				floor[i] = surface[i] = base[i] = groundTop;
				int layers = plan.layers(dx, dz);
				if (layers <= 0 || !c.usable) continue;
				int target = targetTop;
				if (plan.shape == Shape.MOUND) {
					double d = plan.dn(dx, dz);
					target += (int) Math.round(plan.rise * DriftMath.LPB * Math.max(0.0, 1.0 - d * d));
				}
				int[] col = DriftMath.column(plan.shape.kind, groundTop, target, maxFill, layers, c.skyOpen ? c.diggable : 0);
				floor[i] = col[0];
				// at most a 1-block rise over the column's own ground (CS-112); a mound keeps its 1 or 2 blocks
				capTop[i] = groundTop + DriftMath.LPB + (plan.shape == Shape.MOUND ? plan.rise * DriftMath.LPB : 0);
				// an undug column holding a small plant keeps fewer than 4 layers (CS-99)
				if (srm && col[0] >= groundTop) {
					BlockState first = level.getBlockState(cap.set(cx + dx, c.ground + 1, cz + dz));
					if (isPlant(first) && !first.is(Blocks.SNOW) && !(first.getBlock() instanceof DoublePlantBlock) && SrmCells.canHold(first)) {
						capTop[i] = Math.min(capTop[i], groundTop + DriftMath.PLANT_MAX);
					}
				}
				// a log, leaves or a solid block above the ground stops the column (the writer below): smooth against
				// the height the column really gets, so its neighbors stay within a block of it (biomes #23)
				for (int y = c.ground + 1; y * DriftMath.LPB < Math.min(col[1], capTop[i]); y++) {
					BlockState s = level.getBlockState(cap.set(cx + dx, y, cz + dz));
					if (!s.isAir() && !isPlant(s)) {
						capTop[i] = Math.min(capTop[i], y * DriftMath.LPB);
						break;
					}
				}
				surface[i] = Math.min(col[1], capTop[i]);
				// near the rim and on top the layer counts vary like snow biome snow (CS-98): 1 either way, 2 on piles
				// of a block or more
				jitter[i] = r.nextInt(3) - 1 + (layers >= DriftMath.LPB ? r.nextInt(3) - 1 : 0);
				inside[i] = true;
			}
		}
		DriftMath.vary(surface, floor, capTop, inside, jitter);
		// the snow already on each column (a neighbor chunk's drift, or the snow layer of a neighbor chunk decorated
		// first): the scan read the ground under it and the writer never lowers it, so the smoothing has to see it
		// (biomes #23: r1212L CWG-13 walls of 9 and 10 layers)
		int[] snow = new int[w * w];
		for (int dz = -reach; dz <= reach; dz++) {
			for (int dx = -reach; dx <= reach; dx++) {
				int i = (dz + reach) * w + dx + reach;
				snow[i] = snowTop(level, cap, cx + dx, cols[i].ground, cz + dz);
				if (!inside[i] && snow[i] != Integer.MIN_VALUE) surface[i] = Math.max(surface[i], snow[i]);
			}
		}
		// until no column changes (a cap can pass back along a row; 4 passes left walls, run r1206cs5 CWG-13)
		DriftMath.settle(surface, snow, base, inside, w, w * w);
		// a dug column above a natural step would show its dug cells as a snow wall (biomes #23, r1213b1 CWG-13)
		DriftMath.keepFaces(floor, surface, base, inside, w);

		BlockState glass = Blocks.GLASS.defaultBlockState();
		BlockState full = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 8);
		BlockState cryosol = block("immersive_weathering:cryosol");
		BlockState permafrost = block("immersive_weathering:permafrost");
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int placed = 0, deepest = -1, deepestPile = 0;
		for (int dz = -reach; dz <= reach; dz++) {
			for (int dx = -reach; dx <= reach; dx++) {
				int i = (dz + reach) * w + dx + reach;
				if (!inside[i] || surface[i] <= floor[i]) continue;
				int x = cx + dx, z = cz + dz;
				int ground = cols[i].ground;
				int groundTop = (ground + 1) * DriftMath.LPB;
				int fy = Math.floorDiv(floor[i], DriftMath.LPB);
				int top = surface[i];
				if (top < groundTop) continue; // lowered under its own ground by the wall cap: leave the column
				boolean dug = floor[i] < groundTop;
				int written = floor[i];
				for (int y = fy; y * DriftMath.LPB < top; y++) {
					int cell = Math.min(DriftMath.LPB, top - y * DriftMath.LPB);
					m.set(x, y, z);
					BlockState old = level.getBlockState(m);
					if (old.is(Blocks.SNOW) && old.getValue(SnowLayerBlock.LAYERS) >= cell) {
						// a neighbor chunk's drift got here first: never lower its snow (a lowered cell left walls)
						written = y * DriftMath.LPB + old.getValue(SnowLayerBlock.LAYERS);
						continue;
					}
					if (y > ground) {
						if (!old.isAir() && !isPlant(old)) break; // a log, leaves or a solid block stops the column
						if (isPlant(old) && !old.is(Blocks.SNOW)) {
							if (y == ground + 1 && !dug && srm && SrmCells.hold(level, m, old, Math.min(cell, DriftMath.PLANT_MAX))) {
								// the plant's cell ends the column (CS-99: fewer than 4 layers)
								written = y * DriftMath.LPB + Math.min(cell, DriftMath.PLANT_MAX);
								break;
							}
							clearOtherHalf(level, m, old);
						}
					}
					BlockState put = cell == DriftMath.LPB ? (cfg.debugGlass() ? glass : full) : Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, cell);
					level.setBlock(m, put, 2);
					written = y * DriftMath.LPB + cell;
				}
				int pile = written - floor[i];
				if (pile <= 0) continue;
				placed++;
				// the support: cryosol, or permafrost under more than 16 layers, where it is soil
				m.set(x, fy - 1, z);
				BlockState support = level.getBlockState(m);
				BlockState frozen = DriftMath.permafrost(pile) ? permafrost : cryosol;
				// Immersive Weathering's own frozen soil counts as soil too (biomes #23, CWG-13): its natural permafrost lies
				// a block or two under cold ground, so a dug pile ended on it whatever its depth (r1212L: 319 shallow piles)
				if (frozen != null && !support.is(frozen.getBlock()) && (support.is(SnowDrifts.SOIL)
						|| (cryosol != null && support.is(cryosol.getBlock())) || (permafrost != null && support.is(permafrost.getBlock())))) {
					level.setBlock(m, frozen, 2);
				}
				if (plan.dn(dx, dz) < 0.4 && pile > deepestPile) {
					deepestPile = pile;
					deepest = i;
				}
			}
		}
		if (placed == 0) return false;
		if (plan.shape.deepTrap() && deepest >= 0 && deepestPile >= 2 * DriftMath.LPB && cfg.corpseOneIn() > 0
				&& r.nextInt(cfg.corpseOneIn()) == 0 && ModList.get().isLoaded("corpse")) {
			int dx = deepest % w - reach, dz = deepest / w - reach;
			FrozenCorpse.spawn(level, r, cfg, new BlockPos(cx + dx, Math.floorDiv(floor[deepest], DriftMath.LPB), cz + dz));
		}
		return true;
	}

	/** The top (absolute layers) of the snow layers standing on the ground block at {@code ground}, or MIN_VALUE. */
	static int snowTop(WorldGenLevel level, BlockPos.MutableBlockPos m, int x, int ground, int z) {
		if (ground == Integer.MIN_VALUE) return Integer.MIN_VALUE;
		int top = Integer.MIN_VALUE;
		for (int y = ground + 1; y < level.getMaxBuildHeight(); y++) {
			BlockState s = level.getBlockState(m.set(x, y, z));
			if (!s.is(Blocks.SNOW)) break;
			int layers = s.getValue(SnowLayerBlock.LAYERS);
			top = y * DriftMath.LPB + layers;
			if (layers < DriftMath.LPB) break;
		}
		return top;
	}

	/** Removes the other half of a tall plant that a drift cell replaces. */
	static void clearOtherHalf(WorldGenLevel level, BlockPos pos, BlockState s) {
		if (!(s.getBlock() instanceof DoublePlantBlock) || !s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) return;
		BlockPos other = s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
		if (level.getBlockState(other).is(s.getBlock())) level.setBlock(other, Blocks.AIR.defaultBlockState(), 2);
	}

	static BlockState block(String id) {
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return b == null || b == Blocks.AIR ? null : b.defaultBlockState();
	}
}
