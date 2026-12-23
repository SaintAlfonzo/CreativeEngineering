package com.SaintAlfonzo.creativedevtools.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The {@code cavespot} verb of {@code /cdevtest}: a camera spot in real cave air with a free line of sight to what the
 * shot is about (scratch row CQ-FTW-01, whose camera stood inside deepslate at the block {@code /locate biome} names).
 */
final class TestCave {

	private static final double EYE = 1.62;
	/** Longest sight line, in blocks. */
	private static final int VIEW = 24;
	/** Targets and spots kept for the sight lines, spread evenly over what the scan found. */
	private static final int MAX_TARGETS = 300, MAX_SPOTS = 250;
	private static final double[] DISTANCES = {6, 9, 12};
	private static final double[] RISES = {0, 2, -2};

	private TestCave() {
	}

	static void register() {
		TestCommand.add("cavespot", TestCave::cavespot);
	}

	private record Spot(BlockPos feet, BlockPos target) {
		Vec3 eye() {
			return new Vec3(feet.getX() + 0.5, feet.getY() + EYE, feet.getZ() + 0.5);
		}
	}

	private record Scored(Spot spot, int seen, double open) {
		double score() {
			return Math.min(seen, 20) + open;
		}
	}

	/**
	 * cavespot X Y Z [r=40] [sees=flowing] [biome=ID] [dim=]: the best camera spot within r blocks (loaded chunks only).
	 * sees is a comma list of block ids, #tags and "flowing" (water that is not a source); the first entry that gives a
	 * spot is used. A spot is a 3x3x3 box of air at least 4 blocks under the surface, 6 to 12 blocks from an exposed
	 * target block it has a free sight line to; the one with the most targets in view and the longest free view wins.
	 * Prints feet, yaw and pitch for {@code tp}, or an error when there is none.
	 */
	private static void cavespot(TestCtx c) {
		ServerLevel level = c.level();
		BlockPos at = c.pos("pos");
		c.args.end();
		c.args.checkOpts("dim", "r", "sees", "biome");
		int r = c.args.optInt("r", 40, 8, 64);
		String biomeId = c.args.opt("biome", null);
		ResourceKey<Biome> biome = biomeId == null ? null : ResourceKey.create(Registry.BIOME_REGISTRY, TestCtx.id(biomeId));
		TestCtx.loaded(level, at);

		StringBuilder tried = new StringBuilder();
		for (String sees : GroundJudge.list(c.args.opt("sees", "flowing"))) {
			int[] skipped = new int[1];
			List<BlockPos> targets = thin(targets(level, at, r, matcher(sees), biome, skipped), MAX_TARGETS);
			List<Spot> spots = thin(spots(level, targets), MAX_SPOTS);
			Scored best = null;
			for (Spot s : spots) {
				Scored sc = score(level, s, targets);
				if (best == null || sc.score() > best.score()) best = sc;
			}
			if (best == null) {
				tried.append(tried.length() == 0 ? "" : ", ").append(sees).append(" (").append(targets.size()).append(" targets, ")
						.append(skipped[0]).append(" unloaded columns)");
				continue;
			}
			BlockPos f = best.spot().feet(), t = best.spot().target();
			float[] look = look(best.spot().eye(), Vec3.atCenterOf(t));
			c.emit(c.line().kv("sees", sees).kv("feet", f.getX() + "," + f.getY() + "," + f.getZ())
					.kv("yaw", Math.round(look[0])).kv("pitch", Math.round(look[1]))
					.kv("target", t.getX() + "," + t.getY() + "," + t.getZ())
					.kv("target_block", TestWorld.blockId(level.getBlockState(t))).kv("seen", best.seen())
					.kv("open", Math.round(best.open())).kv("spots", spots.size()).kv("targets", targets.size())
					.kv("surface", level.getHeight(Heightmap.Types.MOTION_BLOCKING, f.getX(), f.getZ()))
					.kv("biome", level.getBiome(f).unwrapKey().map(k -> k.location().toString()).orElse("?"))
					.kv("skipped_columns", skipped[0]));
			return;
		}
		throw new TestArgs.Bad("no cave spot within " + r + ": " + tried);
	}

	private static Predicate<BlockState> matcher(String sees) {
		if (sees.equals("flowing")) return st -> st.getFluidState().is(FluidTags.WATER) && !st.getFluidState().isSource();
		return TestWorld.blockMatcher(sees);
	}

	/** Matching blocks underground with air on a side or below, in the biome when one is given. */
	private static List<BlockPos> targets(ServerLevel level, BlockPos at, int r, Predicate<BlockState> match,
			ResourceKey<Biome> biome, int[] skipped) {
		List<BlockPos> out = new ArrayList<>();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int y1 = Math.max(level.getMinBuildHeight() + 1, at.getY() - r), y2 = Math.min(level.getMaxBuildHeight() - 2, at.getY() + r);
		for (int x = at.getX() - r; x <= at.getX() + r; x++) {
			for (int z = at.getZ() - r; z <= at.getZ() + r; z++) {
				if (!level.hasChunk(x >> 4, z >> 4)) {
					skipped[0]++;
					continue;
				}
				int top = Math.min(y2, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 4);
				for (int y = y1; y <= top; y++) {
					if (!match.test(level.getBlockState(m.set(x, y, z)))) continue;
					BlockPos p = m.immutable();
					if (exposed(level, p) && (biome == null || level.getBiome(p).is(biome))) out.add(p);
				}
			}
		}
		return out;
	}

	private static boolean exposed(ServerLevel level, BlockPos p) {
		for (Direction d : Direction.values()) {
			if (d == Direction.UP) continue;
			BlockPos q = p.relative(d);
			if (level.hasChunkAt(q) && level.getBlockState(q).isAir()) return true;
		}
		return false;
	}

	/** Open spots around each target with a free sight line to it, each position once. */
	private static List<Spot> spots(ServerLevel level, List<BlockPos> targets) {
		List<Spot> out = new ArrayList<>();
		Set<BlockPos> done = new HashSet<>();
		for (BlockPos t : targets) {
			for (double dist : DISTANCES) {
				for (int k = 0; k < 16; k++) {
					for (double rise : RISES) {
						double a = Math.PI * k / 8;
						BlockPos p = new BlockPos(t.getX() + 0.5 + dist * Math.cos(a), t.getY() + rise, t.getZ() + 0.5 + dist * Math.sin(a));
						if (!done.add(p) || !roomy(level, p)) continue;
						Spot s = new Spot(p, t);
						if (sees(level, s.eye(), t)) out.add(s);
					}
				}
			}
		}
		return out;
	}

	/** 3x3x3 air around the player standing or floating at p, at least 4 under the surface; every chunk a sight line
	 * from there can cross ({@link #VIEW} blocks) is loaded, since a clip through an unloaded one would generate it. */
	private static boolean roomy(ServerLevel level, BlockPos p) {
		if (!level.hasChunkAt(p) || !level.getBlockState(p).isAir()) return false;
		for (int cx = (p.getX() - VIEW - 1) >> 4; cx <= (p.getX() + VIEW + 1) >> 4; cx++) {
			for (int cz = (p.getZ() - VIEW - 1) >> 4; cz <= (p.getZ() + VIEW + 1) >> 4; cz++) {
				if (!level.hasChunk(cx, cz)) return false;
			}
		}
		if (p.getY() + 2 > level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) - 4) return false;
		for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 2, 1))) {
			if (!level.getBlockState(q).isAir()) return false;
		}
		return true;
	}

	private static BlockHitResult clip(ServerLevel level, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, null));
	}

	private static boolean sees(ServerLevel level, Vec3 eye, BlockPos target) {
		BlockHitResult hit = clip(level, eye, Vec3.atCenterOf(target));
		return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(target);
	}

	/** Targets within 24 blocks and 35 degrees of the view with a free line, and the mean free length (to 24) of a 5 x 3 fan of rays. */
	private static Scored score(ServerLevel level, Spot s, List<BlockPos> targets) {
		Vec3 eye = s.eye(), dir = Vec3.atCenterOf(s.target()).subtract(eye).normalize();
		int seen = 0;
		for (BlockPos t : targets) {
			Vec3 d = Vec3.atCenterOf(t).subtract(eye);
			double len = d.length();
			if (len <= VIEW && d.dot(dir) >= 0.82 * len && sees(level, eye, t)) seen++;
		}
		float[] look = look(eye, Vec3.atCenterOf(s.target()));
		double sum = 0;
		for (int i = -2; i <= 2; i++) {
			for (int j = -1; j <= 1; j++) {
				Vec3 to = eye.add(Vec3.directionFromRotation(look[1] + 15 * j, look[0] + 15 * i).scale(VIEW));
				BlockHitResult hit = clip(level, eye, to);
				sum += hit.getType() == HitResult.Type.MISS ? VIEW : hit.getLocation().distanceTo(eye);
			}
		}
		return new Scored(s, seen, sum / 15);
	}

	/** Yaw and pitch, as {@code /tp} takes them, from one point to another. */
	private static float[] look(Vec3 from, Vec3 to) {
		Vec3 d = to.subtract(from);
		float yaw = (float) (Mth.atan2(d.z, d.x) * 180 / Math.PI) - 90;
		float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180 / Math.PI);
		return new float[]{Mth.wrapDegrees(yaw), pitch};
	}

	/** At most n entries, evenly spaced. */
	private static <T> List<T> thin(List<T> all, int n) {
		if (all.size() <= n) return all;
		List<T> out = new ArrayList<>(n);
		for (int k = 0; k < n; k++) out.add(all.get((int) ((long) k * all.size() / n)));
		return out;
	}
}
