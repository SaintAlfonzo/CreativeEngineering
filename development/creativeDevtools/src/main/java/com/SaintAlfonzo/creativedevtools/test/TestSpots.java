package com.SaintAlfonzo.creativedevtools.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Probe verbs of {@code /cdevtest} that choose or judge a place, so a row needs no fixed coordinates: spot (the window
 * of an area with the most of a block standing free, in a biome) and metaparts (the parts of Creative Worldgen's meta
 * structures against a biome tag they must keep out of).
 */
final class TestSpots {

	/** Creative Worldgen's last piece of every meta start: which piece ranges came from which structure. */
	private static final String META_INDEX = "creativeworldgen:meta_index";
	private static final int MAX_AREA = 256;

	private TestSpots() {
	}

	static void register() {
		TestCommand.add("spot", TestSpots::spot);
		TestCommand.add("metaparts", TestSpots::metaparts, "load");
	}

	static Predicate<Holder<Biome>> biomeMatcher(String spec) {
		if (spec == null) return b -> true;
		if (spec.startsWith("#")) {
			TagKey<Biome> tag = TagKey.create(Registry.BIOME_REGISTRY, TestCtx.id(spec.substring(1)));
			return b -> b.is(tag);
		}
		ResourceKey<Biome> key = ResourceKey.create(Registry.BIOME_REGISTRY, TestCtx.id(spec));
		return b -> b.is(key);
	}

	static String biomeId(Holder<Biome> b) {
		return b.unwrapKey().map(k -> k.location().toString()).orElse("?");
	}

	/**
	 * spot X1 Z1 X2 Z2 BLOCK|#TAG [win=16x16] [step=16] [y=A..B] [span=N] [air=1] [biome=ID|#TAG]: slides a win-sized
	 * window over the area (loaded chunks; a window touching an unloaded column is left out) and prints the one with the
	 * most matches inside one band of {@code span} layers (default: the whole y range). A match is a block with
	 * {@code air} air blocks above it, not standing on leaves, in the biome. Prints {@code x z x2 z2} (the window),
	 * {@code y} (the band's bottom), {@code n}, {@code at} (one match of that band, its x,y,z), {@code windows}, {@code skipped_columns};
	 * without any match {@code n=0} and no place.
	 */
	private static void spot(TestCtx c) {
		int ax = c.args.integer("x1"), az = c.args.integer("z1"), bx = c.args.integer("x2"), bz = c.args.integer("z2");
		String spec = c.args.word("block");
		c.args.end();
		c.args.checkOpts("dim", "win", "step", "y", "span", "air", "biome");
		ServerLevel level = c.level();
		int x0 = Math.min(ax, bx), z0 = Math.min(az, bz), w = Math.abs(ax - bx) + 1, d = Math.abs(az - bz) + 1;
		if (w > MAX_AREA || d > MAX_AREA) throw new TestArgs.Bad("area over " + MAX_AREA + " x " + MAX_AREA + ": " + w + " x " + d);
		String[] win = c.args.opt("win", "16x16").split("x");
		if (win.length != 2 || !win[0].matches("\\d{1,3}") || !win[1].matches("\\d{1,3}")) throw new TestArgs.Bad("win needs WxD");
		int ww = Integer.parseInt(win[0]), wd = Integer.parseInt(win[1]);
		if (ww < 1 || wd < 1 || ww > w || wd > d) throw new TestArgs.Bad("win larger than the area, or empty");
		int step = c.args.optInt("step", 16, 1, MAX_AREA), air = c.args.optInt("air", 1, 0, 16);
		int lo = level.getMinBuildHeight(), hi = level.getMaxBuildHeight() - 1;
		if (c.args.has("y")) {
			int[] r = GroundJudge.range("y", c.args.opt("y", ""));
			lo = Math.max(lo, r[0]);
			hi = Math.min(hi, r[1]);
			if (lo > hi) throw new TestArgs.Bad("y outside the level");
		}
		int layers = hi - lo + 1, span = c.args.optInt("span", layers, 1, 4096);
		Predicate<BlockState> match = TestWorld.blockMatcher(spec);
		Predicate<Holder<Biome>> biome = biomeMatcher(c.args.opt("biome", null));

		// the matches' y per column (null: unloaded)
		int[][] cols = new int[w * d][];
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int skipped = 0;
		for (int dx = 0; dx < w; dx++) {
			for (int dz = 0; dz < d; dz++) {
				int x = x0 + dx, z = z0 + dz;
				if (!level.hasChunk(x >> 4, z >> 4)) {
					skipped++;
					continue;
				}
				List<Integer> ys = new ArrayList<>();
				int top = Math.min(hi, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
				for (int y = lo; y <= top; y++) {
					if (!match.test(level.getBlockState(m.set(x, y, z)))) continue;
					boolean free = true;
					for (int k = 1; k <= air && free; k++) free = level.getBlockState(m.set(x, y + k, z)).isAir();
					if (!free || level.getBlockState(m.set(x, y - 1, z)).is(BlockTags.LEAVES)) continue;
					if (biome.test(level.getBiome(m.set(x, y, z)))) ys.add(y);
				}
				cols[dx * d + dz] = ys.stream().mapToInt(Integer::intValue).toArray();
			}
		}
		int best = 0, bestX = 0, bestZ = 0, bestY = 0, windows = 0;
		for (int wx = 0; wx + ww <= w; wx += step) {
			window:
			for (int wz = 0; wz + wd <= d; wz += step) {
				int[] per = new int[layers];
				for (int dx = wx; dx < wx + ww; dx++) {
					for (int dz = wz; dz < wz + wd; dz++) {
						int[] ys = cols[dx * d + dz];
						if (ys == null) continue window;
						for (int y : ys) per[y - lo]++;
					}
				}
				windows++;
				int[] band = GroundJudge.bestBand(per, span);
				if (band[1] <= best) continue;
				best = band[1];
				bestX = x0 + wx;
				bestZ = z0 + wz;
				bestY = lo + band[0];
			}
		}
		TestLine l = c.line().kv("block", spec);
		if (best > 0) {
			String at = "-";
			for (int dx = bestX - x0; dx < bestX - x0 + ww && at.equals("-"); dx++) {
				for (int dz = bestZ - z0; dz < bestZ - z0 + wd && at.equals("-"); dz++) {
					for (int y : cols[dx * d + dz]) if (y >= bestY && y < bestY + span) at = (x0 + dx) + "," + y + "," + (z0 + dz);
				}
			}
			l.kv("x", bestX).kv("z", bestZ).kv("x2", bestX + ww - 1).kv("z2", bestZ + wd - 1).kv("y", bestY).kv("at", at);
		}
		c.emit(l.kv("n", best).kv("windows", windows).kv("skipped_columns", skipped));
	}

	// ---- meta structures

	/** One part of a meta start: its structure's id and its pieces' box. */
	private record Part(String id, BoundingBox box) {
	}

	/** The parts of a meta start (read from its index piece's own save tag), empty for any other start. */
	private static List<Part> parts(ServerLevel level, StructureStart st) {
		List<Part> out = new ArrayList<>();
		List<StructurePiece> pieces = st.getPieces();
		if (pieces.isEmpty()) return out;
		StructurePiece last = pieces.get(pieces.size() - 1);
		if (!META_INDEX.equals(String.valueOf(Registry.STRUCTURE_PIECE.getKey(last.getType())))) return out;
		CompoundTag tag = last.createTag(StructurePieceSerializationContext.fromLevel(level));
		for (Tag t : tag.getList("parts", Tag.TAG_COMPOUND)) {
			CompoundTag p = (CompoundTag) t;
			int from = p.getInt("from"), to = p.getInt("to");
			if (from < 0 || to < from || to >= pieces.size()) continue;
			out.add(new Part(p.getString("structure"), StructurePiece.createBoundingBox(pieces.subList(from, to + 1).stream())));
		}
		return out;
	}

	/** The distinct structures of a meta start, "-" for any other start. */
	static String partIds(ServerLevel level, StructureStart st) {
		Set<String> ids = new LinkedHashSet<>();
		for (Part p : parts(level, st)) ids.add(p.id());
		return ids.isEmpty() ? "-" : String.join(",", ids);
	}

	/**
	 * metaparts X Z RCHUNKS [load] [avoid=TAG] [exempt=TAG]: every part of every meta start in the square against
	 * {@code avoid} (creativeworldgen:coast_river), at the points avoidCoasts tests (the box's corners and center, at the
	 * surface; the generator's biomes, so nothing but the starts is loaded). Per part: {@code hits} (points of 5 in the
	 * tag), {@code near} (the tag within 96 blocks of the center) and {@code exempt} (the meta is in the structure tag, creativeworldgen:meta/coast_ok).
	 * {@code load} generates the starts of chunks that have none yet (starts only, no terrain; RCHUNKS up to 16).
	 */
	private static void metaparts(TestCtx c) {
		int bx = c.args.integer("x"), bz = c.args.integer("z"), r = c.args.integer("rChunks");
		c.args.end();
		c.args.checkOpts("dim", "load", "avoid", "exempt");
		if (r < 0 || r > 16) throw new TestArgs.Bad("rChunks out of range 0..16: " + r);
		boolean load = c.args.flag("load");
		ServerLevel level = c.level();
		Registry<Structure> sreg = level.registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY);
		TagKey<Biome> avoid = TagKey.create(Registry.BIOME_REGISTRY, TestCtx.id(c.args.opt("avoid", "creativeworldgen:coast_river")));
		TagKey<Structure> exemptTag = TagKey.create(Registry.STRUCTURE_REGISTRY, TestCtx.id(c.args.opt("exempt", "creativeworldgen:meta/coast_ok")));
		int metas = 0, shown = 0, bad = 0, skipped = 0;
		for (int cx = (bx >> 4) - r; cx <= (bx >> 4) + r; cx++) {
			for (int cz = (bz >> 4) - r; cz <= (bz >> 4) + r; cz++) {
				ChunkAccess chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.STRUCTURE_STARTS, load);
				if (chunk == null) {
					skipped++;
					continue;
				}
				for (Map.Entry<Structure, StructureStart> e : chunk.getAllStarts().entrySet()) {
					if (!e.getValue().isValid()) continue;
					List<Part> parts = parts(level, e.getValue());
					if (parts.isEmpty()) continue;
					metas++;
					boolean exempt = sreg.getResourceKey(e.getKey()).flatMap(sreg::getHolder).map(h -> h.is(exemptTag)).orElse(false);
					for (Part p : parts) {
						BoundingBox b = p.box();
						int mx = (b.minX() + b.maxX()) / 2, mz = (b.minZ() + b.maxZ()) / 2;
						int y = level.getChunkSource().getGenerator().getBaseHeight(mx, mz, Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
						int[][] at = {{b.minX(), b.minZ()}, {b.minX(), b.maxZ()}, {b.maxX(), b.minZ()}, {b.maxX(), b.maxZ()}, {mx, mz}};
						int hits = 0;
						for (int[] xz : at) if (biome(level, xz[0], y, xz[1]).is(avoid)) hits++;
						boolean near = false;
						for (int dx = -96; dx <= 96 && !near; dx += 16) {
							for (int dz = -96; dz <= 96 && !near; dz += 16) near = biome(level, mx + dx, y, mz + dz).is(avoid);
						}
						c.emit(c.line().kv("meta", sreg.getKey(e.getKey())).kv("chunk", cx + "," + cz).kv("part", p.id())
								.kv("pos", mx + "," + y + "," + mz).kv("biome", biomeId(biome(level, mx, y, mz)))
								.kv("exempt", exempt).kv("near", near).kv("hits", hits));
						shown++;
						if (hits > 0 && !exempt) bad++;
					}
				}
			}
		}
		c.emit(c.line().kv("metas", metas).kv("parts", shown).kv("bad", bad).kv("skipped_chunks", skipped));
	}

	/** The generator's biome at a block position, as MetaStructure asks for it (no chunk needed). */
	private static Holder<Biome> biome(ServerLevel level, int x, int y, int z) {
		return level.getUncachedNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
	}
}
