// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.stack;

import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.common.block.AbstractFramedDoubleBlock;

/**
 * FramedBlocks knows for every double block which two pieces it is made of. This is the way back: a placed piece, the item in hand
 * and the clicked spot -> the double block they make (plan CF20, CF44). Pieces are known by their old framed id and by the
 * copycat block that took it over, so both fit. Which of several doubles it is, the spot decides: the new piece has to fill it.
 */
public final class Doubles {

	/** A block by id and by the values that give it its shape. */
	public record Piece(String id, Map<String, String> values) {}

	/** One double state, its pieces in FramedBlocks' own form, and what they are today. */
	public record Entry(BlockState state, BlockState first, BlockState second, Piece firstNow, Piece secondNow) {}

	/**
	 * @param placedFirst the placed piece is the double's first one, so its inner block goes to the first slot
	 * @param added       the new piece in FramedBlocks' form
	 */
	public record Match(Entry entry, boolean placedFirst, BlockState added, Piece addedNow) {}

	/** Values that do not change which piece it is. */
	private static final Set<String> LOOSE = Set.of("solid", "glowing", "waterlogged", "yslope", "locked");
	/** How far past the clicked face the new piece may begin: slopes are drawn slanted but clicked as stairs. */
	private static final double[] REACH = {1 / 64D, 1 / 16D, 1 / 8D, 3 / 16D, 1 / 4D};

	private static final FrameConverter.Env NO_ENV = new FrameConverter.Env() {
		@Override
		public String itemOf(CompoundTag state) {
			return null;
		}

		@Override
		public boolean accepts(String target, CompoundTag state) {
			return false;
		}
	};

	private static Doubles instance;

	private final Map<String, List<Match>> byPlaced = new HashMap<>();
	private final Map<BlockState, VoxelShape> shapes = new HashMap<>();
	private final List<Entry> entries = new ArrayList<>();

	private Doubles(Iterable<Block> blocks) {
		for (Block block : blocks) {
			if (!(block instanceof AbstractFramedDoubleBlock) || convert(piece(block.defaultBlockState())) != null) continue;
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				if (!plain(state)) continue;
				Tuple<BlockState, BlockState> pair = AbstractFramedDoubleBlock.getStatePair(state);
				add(new Entry(state, pair.getA(), pair.getB(), now(pair.getA()), now(pair.getB())));
			}
		}
	}

	/** Built at the first use, after FramedBlocks' common setup filled its pair list. */
	public static synchronized Doubles get() {
		if (instance == null) instance = new Doubles(ForgeRegistries.BLOCKS);
		return instance;
	}

	private void add(Entry e) {
		entries.add(e);
		for (Piece p : List.of(piece(e.first()), e.firstNow())) index(p, new Match(e, true, e.second(), e.secondNow()));
		for (Piece p : List.of(piece(e.second()), e.secondNow())) index(p, new Match(e, false, e.first(), e.firstNow()));
	}

	private void index(Piece placed, Match m) {
		List<Match> list = byPlaced.computeIfAbsent(key(placed), k -> new ArrayList<>());
		if (!list.contains(m)) list.add(m);
	}

	public List<Entry> entries() {
		return entries;
	}

	private static boolean plain(BlockState s) {
		return !yes(s, FramedProperties.SOLID) && !yes(s, FramedProperties.GLOWING) && !yes(s, BlockStateProperties.WATERLOGGED) && !yes(s, FramedProperties.Y_SLOPE);
	}

	private static boolean yes(BlockState s, Property<Boolean> p) {
		return s.hasProperty(p) && s.getValue(p);
	}

	/** Block id and shape values of a state; two names of one shape become one. */
	public static Piece piece(BlockState state) {
		Map<String, String> values = new TreeMap<>();
		for (Property<?> p : state.getProperties()) if (!LOOSE.contains(p.getName())) values.put(p.getName(), name(state, p));
		return clean(new Piece(ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString(), values));
	}

	private static <T extends Comparable<T>> String name(BlockState state, Property<T> p) {
		return p.getName(state.getValue(p));
	}

	private static Piece clean(Piece p) {
		if (!p.id().equals("copycats:copycat_vertical_stairs") || !"right".equals(p.values().get("side"))) return p;
		// The right-hand form is the left-hand one a quarter further
		Map<String, String> values = new TreeMap<>(p.values());
		values.put("side", "left");
		values.put("facing", Direction.byName(values.get("facing")).getClockWise().getName());
		return new Piece(p.id(), values);
	}

	private static Piece convert(Piece old) {
		FrameConverter.Result r = FrameConverter.convert(old.id(), old.values(), null, NO_ENV);
		if (!r.converted()) return null;
		Map<String, String> values = new TreeMap<>(r.state());
		LOOSE.forEach(values::remove);
		return clean(new Piece(r.id(), values));
	}

	private static Piece now(BlockState framed) {
		Piece old = piece(framed);
		Piece next = convert(old);
		return next == null ? old : next;
	}

	private static String key(Piece p) {
		return p.id() + p.values();
	}

	/**
	 * @param held whether the block of this id is what the item in hand places
	 * @param spot the clicked spot inside the block, 0 to 1
	 * @param face the clicked side
	 * @param like how well a piece fits the way the player stands; decides only between doubles that fill the spot alike
	 */
	public Match find(BlockState placed, Predicate<String> held, Vec3 spot, Direction face, ToIntFunction<Match> like) {
		List<Match> all = byPlaced.getOrDefault(key(piece(placed)), List.of()).stream()
				.filter(m -> held.test(m.addedNow().id()) || held.test(ForgeRegistries.BLOCKS.getKey(m.added().getBlock()).toString())).toList();
		if (all.isEmpty()) return null;
		for (double reach : REACH) {
			Vec3 at = spot.add(Vec3.atLowerCornerOf(face.getNormal()).scale(reach));
			if (at.x < 0 || at.y < 0 || at.z < 0 || at.x > 1 || at.y > 1 || at.z > 1) return null;
			Match best = all.stream().filter(m -> fills(m.added(), at))
					.max(Comparator.<Match>comparingInt(like).thenComparing(Match::placedFirst)).orElse(null);
			if (best != null) return best;
		}
		return null;
	}

	private boolean fills(BlockState piece, Vec3 at) {
		VoxelShape shape = shapes.computeIfAbsent(piece, s -> s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()));
		for (AABB box : shape.toAabbs()) {
			if (at.x >= box.minX && at.x <= box.maxX && at.y >= box.minY && at.y <= box.maxY && at.z >= box.minZ && at.z <= box.maxZ) return true;
		}
		return false;
	}
}
