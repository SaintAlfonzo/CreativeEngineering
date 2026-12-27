// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.trees;

import com.SaintAlfonzo.creativedelight.CDConfig;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;

/**
 * Fruit trees that keep growing (alcohol/vineryport #28, owner 2026-12-26; feature_writeup/vinery.md): every
 * {@code daysPerBranch} world days a standing tree of a switched-on kind ({@link FruitTrees}) grows one branch of two or
 * three logs with leaves from the end of one of its logs. Wild and planted trees alike, only while the chunk ticks, and
 * one branch at most however long the tree was away.
 * <p>
 * Driven by the random ticks of the tree's own natural leaves ({@code mixin.fruitsdelight.FruitsDelightLeafGrowthMixin},
 * {@code mixin.vinery.VineryLeafGrowthMixin}). A leaf follows its distance to a log and the connected logs of the same
 * block are the tree; its lowest log names it in {@link FruitTreeDays}. Leaves of one 8x8x8 cell search at most once a
 * day, so the usual tick costs one map read.
 * <p>
 * A branch takes air, plants that give way (grass, snow layers) and the tree's own natural leaves, nothing else, keeps
 * away from other logs, and never closes on a living thing. A tree whose lowest log floats does not grow.
 */
public final class FruitTreeGrowth {

	/** Logs one search reads at most; a larger tree grows from the logs it found. */
	private static final int MAX_LOGS = 4096;
	private static final int MAX_SAMPLES = 64;
	private static final int TRIES = 12;
	private static final long DAY = 24000L;
	private static final Direction[] FACES = Direction.values();
	private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

	private FruitTreeGrowth() {}

	static long day(ServerLevel level) {
		return Math.floorDiv(level.getDayTime(), DAY);
	}

	/** One random tick of a leaf, before the leaf's own. */
	public static void onLeafTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		FruitTrees.Tree tree = FruitTrees.of(state.getBlock());
		if (tree == null || state.getValue(LeavesBlock.PERSISTENT) || state.getValue(LeavesBlock.DISTANCE) >= 7) return;
		FruitTreeDays data = FruitTreeDays.of(level);
		long now = level.getDayTime();
		if (!data.due(pos, tree, now)) return;
		data.checkAgainAt(pos, tree, now + DAY);

		BlockPos log = findLog(state, level, pos, tree);
		if (log == null) return;
		Found found = search(level, log, tree);
		if (found == null) return;
		int wait = CDConfig.FRUIT_TREES.daysPerBranch.get();
		long today = day(level);
		long last = data.last(found.base);
		if (last == FruitTreeDays.NONE || last > today) {
			// First seen (or the clock went back): start the wait, spread so an orchard does not grow all on one day
			data.grew(found.base, today - random.nextInt(wait));
			return;
		}
		if (today - last < wait || !rooted(level, found.base)) return;
		int max = CDConfig.FRUIT_TREES.largestSize.get();
		if (max > 0 && found.logs.size() >= max) return;
		int room = max > 0 ? max - found.logs.size() : Integer.MAX_VALUE;
		if (grow(level, found, tree, random, room)) data.grew(found.base, today);
	}

	/** A connected tree: its logs, its lowest log, the logs that carry own leaves, and some of those leaves. */
	private static final class Found {
		final LongOpenHashSet logs = new LongOpenHashSet();
		final List<BlockPos> leafy = new ArrayList<>();
		final List<BlockState> samples = new ArrayList<>();
		BlockPos base;
	}

	private static boolean own(BlockState state, FruitTrees.Tree tree) {
		return state.is(tree.leaves()) && !state.getValue(LeavesBlock.PERSISTENT);
	}

	/** Walks down the leaf distances (1 = next to a log) to the tree's log. */
	@Nullable
	private static BlockPos findLog(BlockState state, ServerLevel level, BlockPos pos, FruitTrees.Tree tree) {
		BlockPos at = pos;
		for (int distance = state.getValue(LeavesBlock.DISTANCE); distance >= 1; distance--) {
			BlockPos next = null;
			for (Direction d : FACES) {
				BlockPos p = at.relative(d);
				if (!level.isLoaded(p)) return null;
				BlockState s = level.getBlockState(p);
				if (distance == 1 ? s.is(tree.log()) : own(s, tree) && s.getValue(LeavesBlock.DISTANCE) == distance - 1) {
					next = p;
					break;
				}
			}
			if (next == null) return null;
			at = next;
		}
		return at;
	}

	/** The connected logs (corners count, as vanilla branches join there), or null when part of them is not loaded. */
	@Nullable
	private static Found search(ServerLevel level, BlockPos start, FruitTrees.Tree tree) {
		Found f = new Found();
		LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
		queue.enqueue(start.asLong());
		f.logs.add(start.asLong());
		f.base = start;
		BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
		while (!queue.isEmpty()) {
			BlockPos p = BlockPos.of(queue.dequeueLong());
			if (p.getY() < f.base.getY() || (p.getY() == f.base.getY() && p.asLong() < f.base.asLong())) f.base = p;
			boolean leafy = false;
			for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dy == 0 && dz == 0) continue;
				q.set(p.getX() + dx, p.getY() + dy, p.getZ() + dz);
				if (!level.isLoaded(q)) return null;
				BlockState s = level.getBlockState(q);
				if (s.is(tree.log())) {
					if (f.logs.size() < MAX_LOGS && f.logs.add(q.asLong())) queue.enqueue(q.asLong());
				} else if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) == 1 && own(s, tree)) {
					leafy = true;
					if (f.samples.size() < MAX_SAMPLES) f.samples.add(s);
				}
			}
			if (leafy) f.leafy.add(p);
		}
		return f;
	}

	private static boolean rooted(ServerLevel level, BlockPos base) {
		BlockPos below = base.below();
		BlockState s = level.getBlockState(below);
		return !s.isAir() && !(s.getBlock() instanceof LeavesBlock) && s.isFaceSturdy(level, below, Direction.UP,
				net.minecraft.world.level.block.SupportType.CENTER);
	}

	/** Tries a few log ends and directions; true when a branch was placed. */
	private static boolean grow(ServerLevel level, Found f, FruitTrees.Tree tree, RandomSource random, int room) {
		if (f.leafy.isEmpty() || f.samples.isEmpty()) return false;
		for (int i = 0; i < TRIES; i++) {
			BlockPos end = f.leafy.get(random.nextInt(f.leafy.size()));
			if (end.equals(f.base) && f.logs.size() > 1) continue;
			Direction out = openEnd(level, f, end, tree, random);
			if (out == null) continue;
			List<BlockPos> logs = new ArrayList<>();
			List<Direction.Axis> axes = new ArrayList<>();
			int length = Math.min(room, 2 + random.nextInt(2));
			Direction side = out == Direction.UP ? SIDES[random.nextInt(4)] : out;
			boolean straight = out == Direction.UP && random.nextInt(4) == 0;
			BlockPos at = end;
			for (int n = 0; n < length; n++) {
				BlockPos next;
				Direction.Axis axis;
				if (straight) {
					next = at.above();
					axis = Direction.Axis.Y;
				} else {
					next = at.relative(side);
					axis = side.getAxis();
					// From the top of a trunk the first log always rises: next to the trunk it would sit under the crown
					if ((n == 0 && out == Direction.UP) || random.nextInt(5) < 2) next = next.above();
					if (random.nextInt(4) == 0) next = next.relative(random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise());
				}
				if (!free(level, next, tree) || touches(level, next, end, f, logs, n == 0)) break;
				logs.add(next);
				axes.add(axis);
				at = next;
			}
			if (logs.size() < Math.min(2, room)) continue;
			place(level, logs, axes, f, tree, random);
			return true;
		}
		return false;
	}

	/** The open side along the log's own axis, or null when this log is not an end. */
	@Nullable
	private static Direction openEnd(ServerLevel level, Found f, BlockPos log, FruitTrees.Tree tree, RandomSource random) {
		int neighbors = 0;
		for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
			if ((dx != 0 || dy != 0 || dz != 0)
					&& f.logs.contains(BlockPos.asLong(log.getX() + dx, log.getY() + dy, log.getZ() + dz)) && ++neighbors > 2) return null;
		}
		BlockState s = level.getBlockState(log);
		Direction.Axis axis = s.hasProperty(RotatedPillarBlock.AXIS) ? s.getValue(RotatedPillarBlock.AXIS) : Direction.Axis.Y;
		if (axis == Direction.Axis.Y) return free(level, log.above(), tree) ? Direction.UP : null;
		Direction a = Direction.get(random.nextBoolean() ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE, axis);
		if (free(level, log.relative(a), tree)) return a;
		return free(level, log.relative(a.getOpposite()), tree) ? a.getOpposite() : null;
	}

	/** Air, a plant or snow layer that gives way, or the tree's own natural leaves. */
	private static boolean free(ServerLevel level, BlockPos pos, FruitTrees.Tree tree) {
		if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) return false;
		BlockState s = level.getBlockState(pos);
		return own(s, tree) || givesWay(s);
	}

	private static boolean givesWay(BlockState s) {
		return s.isAir() || (s.getMaterial().isReplaceable() && s.getFluidState().isEmpty() && !s.is(BlockTags.FIRE) && !s.hasBlockEntity());
	}

	/** A log next to the spot that is not the branch itself or (for its first log) the end's own neighborhood. */
	private static boolean touches(ServerLevel level, BlockPos pos, BlockPos end, Found f, List<BlockPos> branch, boolean first) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
			if (p.equals(pos) || p.equals(end) || branch.contains(p)) continue;
			if (!level.isLoaded(p)) return true;
			if (!level.getBlockState(p).is(BlockTags.LOGS)) continue;
			if (first && f.logs.contains(p.asLong()) && near(p, end)) continue;
			return true;
		}
		return !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty();
	}

	private static boolean near(BlockPos a, BlockPos b) {
		return Math.abs(a.getX() - b.getX()) <= 1 && Math.abs(a.getY() - b.getY()) <= 1 && Math.abs(a.getZ() - b.getZ()) <= 1;
	}

	private static void place(ServerLevel level, List<BlockPos> logs, List<Direction.Axis> axes, Found f,
			FruitTrees.Tree tree, RandomSource random) {
		for (int i = 0; i < logs.size(); i++) {
			BlockState log = tree.log().defaultBlockState();
			if (log.hasProperty(RotatedPillarBlock.AXIS)) log = log.setValue(RotatedPillarBlock.AXIS, axes.get(i));
			level.setBlock(logs.get(i), log, Block.UPDATE_ALL);
		}
		// Leaves next to the new logs, then a looser second layer on those
		for (BlockPos log : logs) {
			for (Direction d : FACES) leaf(level, log.relative(d), f, tree, random, 1);
		}
		for (BlockPos log : logs) {
			for (BlockPos p : BlockPos.betweenClosed(log.offset(-2, -2, -2), log.offset(2, 2, 2))) {
				if (p.distManhattan(log) != 2 || random.nextInt(4) == 0) continue;
				for (Direction d : FACES) {
					BlockState by = level.getBlockState(p.relative(d));
					if (own(by, tree) && by.getValue(LeavesBlock.DISTANCE) == 1) {
						leaf(level, p.immutable(), f, tree, random, 2);
						break;
					}
				}
			}
		}
	}

	/** A leaf like one the tree already has, without its fruit. */
	private static void leaf(ServerLevel level, BlockPos pos, Found f, FruitTrees.Tree tree, RandomSource random, int distance) {
		if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos) || !givesWay(level.getBlockState(pos))) return;
		BlockState s = f.samples.get(random.nextInt(f.samples.size()));
		s = s.setValue(LeavesBlock.PERSISTENT, false).setValue(LeavesBlock.DISTANCE, distance);
		if (s.hasProperty(LeavesBlock.WATERLOGGED)) s = s.setValue(LeavesBlock.WATERLOGGED, false);
		// Fruits Delight: a fruiting leaf starts as a flower; a new peach leaf can flower; a durian's hanging twig is no leaf
		if ("fruits".equals(name(s, "type"))) s = with(s, "type", "flowers");
		s = with(s, "fertile", "true");
		if ("bare".equals(name(s, "leaf"))) s = with(s, "leaf", "leaf");
		s = with(s, "fruit", "none");
		// Vinery: whether the leaf can carry fruit stays, the fruit does not
		s = with(with(s, "has_apples", "false"), "has_cherries", "false");
		s = with(s, "age", "0");
		level.setBlock(pos, s, Block.UPDATE_ALL);
	}

	@Nullable
	private static String name(BlockState state, String property) {
		Property<?> p = state.getBlock().getStateDefinition().getProperty(property);
		return p == null ? null : valueName(state, p);
	}

	private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> p) {
		return p.getName(state.getValue(p));
	}

	private static BlockState with(BlockState state, String property, String value) {
		Property<?> p = state.getBlock().getStateDefinition().getProperty(property);
		return p == null ? state : withValue(state, p, value);
	}

	private static <T extends Comparable<T>> BlockState withValue(BlockState state, Property<T> p, String value) {
		return p.getValue(value).map(v -> state.setValue(p, v)).orElse(state);
	}
}
