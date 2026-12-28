// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.stack;

import com.SaintAlfonzo.creativeframes.table.FrameTable;
import com.copycatsplus.copycats.CCBlocks;
import com.simibubi.create.foundation.placement.IPlacementHelper;
import com.simibubi.create.foundation.placement.PlacementHelpers;
import com.simibubi.create.foundation.placement.PlacementOffset;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.common.block.AbstractFramedDoubleBlock;
import xfacthd.framedblocks.common.data.PropertyHolder;

/**
 * Create's placement help (outline and arrow, the click that goes on with a row) for the framed shapes the block table marks with
 * {@code line}, and for the copycat stairs. The row runs along the axis on which the shape does not change.
 */
public final class Lines implements IPlacementHelper {

	/** Values the next block of the row does not take over. */
	private static final Set<String> OWN = Set.of("solid", "glowing", "waterlogged", "locked");
	private static final Map<BlockState, Set<Axis>> AXES = new ConcurrentHashMap<>();
	private static Lines instance;

	private final Set<Block> blocks = new HashSet<>();

	private Lines() {
		for (FrameTable.Row row : FrameTable.get().rows()) {
			if (!row.line()) continue;
			List<String> ids = new ArrayList<>(row.also());
			ids.addAll(row.siblings());
			ids.add(row.block());
			ids.stream().map(ResourceLocation::new).filter(ForgeRegistries.BLOCKS::containsKey).map(ForgeRegistries.BLOCKS::getValue).forEach(blocks::add);
		}
		blocks.add(CCBlocks.COPYCAT_STAIRS.get());
		blocks.add(CCBlocks.COPYCAT_VERTICAL_STAIRS.get());
	}

	public static void register() {
		instance = new Lines();
		PlacementHelpers.register(instance);
	}

	/** Where this click puts the next block of the row, or null when it is an ordinary click. */
	static PlacementOffset next(Level level, Player player, ItemStack stack, BlockHitResult hit) {
		if (instance == null || player.isSecondaryUseActive() || player.isSpectator() || !player.mayBuild()) return null;
		BlockState placed = level.getBlockState(hit.getBlockPos());
		if (!instance.matchesItem(stack) || !instance.matchesState(placed)) return null;
		PlacementOffset offset = instance.getOffset(player, level, placed, hit.getBlockPos(), hit, stack);
		return offset.isSuccessful() ? offset : null;
	}

	@Override
	public Predicate<ItemStack> getItemPredicate() {
		return stack -> stack.getItem() instanceof BlockItem item && blocks.contains(item.getBlock()) && stack.getTagElement("BlockEntityTag") == null;
	}

	@Override
	public Predicate<BlockState> getStatePredicate() {
		return state -> blocks.contains(state.getBlock());
	}

	@Override
	public PlacementOffset getOffset(Player player, Level level, BlockState state, BlockPos pos, BlockHitResult hit, ItemStack held) {
		if (state.getBlock().asItem() != held.getItem()) return PlacementOffset.fail();
		return IPlacementHelper.super.getOffset(player, level, state, pos, hit, held);
	}

	@Override
	public PlacementOffset getOffset(Player player, Level level, BlockState state, BlockPos pos, BlockHitResult hit) {
		Set<Axis> axes = axes(state);
		int range = AllConfigs.server().equipment.placementAssistRange.get();
		for (Direction dir : IPlacementHelper.orderedByDistance(pos, hit.getLocation(), d -> axes.contains(d.getAxis()))) {
			BlockPos next = pos.relative(dir);
			int length = 0;
			while (length < range && goesOn(state, level.getBlockState(next), dir.getAxis())) {
				next = next.relative(dir);
				length++;
			}
			if (length >= range || level.isOutsideBuildHeight(next) || !level.getBlockState(next).getMaterial().isReplaceable()) continue;
			BlockState made = copy(state, level, next);
			if (!made.canSurvive(level, next) || !level.isUnobstructed(made, next, CollisionContext.of(player))) continue;
			return PlacementOffset.success(next, s -> made);
		}
		return PlacementOffset.fail();
	}

	private static boolean goesOn(BlockState first, BlockState other, Axis axis) {
		return other.getBlock() == first.getBlock() && axes(other).contains(axis);
	}

	private static BlockState copy(BlockState placed, Level level, BlockPos pos) {
		BlockState made = placed.getBlock().defaultBlockState();
		for (Property<?> p : placed.getProperties()) if (!OWN.contains(p.getName())) made = with(made, placed, p);
		// Bars, lattices and stairs look at their neighbors
		boolean joins = made.hasProperty(BlockStateProperties.NORTH) || made.hasProperty(FramedProperties.X_AXIS) || made.hasProperty(BlockStateProperties.STAIRS_SHAPE);
		if (!joins) return made;
		BlockState joined = Block.updateFromNeighbourShapes(made, level, pos);
		return joined.isAir() ? made : joined;
	}

	private static <T extends Comparable<T>> BlockState with(BlockState made, BlockState from, Property<T> p) {
		return made.setValue(p, from.getValue(p));
	}

	/** The axes a row of this block runs along; empty for a shape without one. */
	public static Set<Axis> axes(BlockState state) {
		Set<Axis> known = AXES.get(state);
		if (known == null) AXES.put(state, known = findAxes(state));   // not computeIfAbsent: a double block asks for its pieces inside
		return known;
	}

	private static Set<Axis> findAxes(BlockState s) {
		Set<Axis> out = EnumSet.noneOf(Axis.class);
		if (s.hasProperty(BlockStateProperties.NORTH) && s.hasProperty(BlockStateProperties.EAST)) {
			out.add(Axis.Y);
			if (s.getValue(BlockStateProperties.NORTH) || s.getValue(BlockStateProperties.SOUTH)) out.add(Axis.Z);
			if (s.getValue(BlockStateProperties.EAST) || s.getValue(BlockStateProperties.WEST)) out.add(Axis.X);
			return out;
		}
		if (s.hasProperty(FramedProperties.X_AXIS)) {
			if (s.getValue(FramedProperties.X_AXIS)) out.add(Axis.X);
			if (s.getValue(FramedProperties.Y_AXIS)) out.add(Axis.Y);
			if (s.getValue(FramedProperties.Z_AXIS)) out.add(Axis.Z);
			return out;
		}
		if (s.hasProperty(BlockStateProperties.AXIS)) return EnumSet.of(s.getValue(BlockStateProperties.AXIS));
		if (s.hasProperty(BlockStateProperties.FACING) && s.hasProperty(PropertyHolder.ORIENTATION)) {   // sloped prisms: across the ridge
			Set<Axis> rest = EnumSet.allOf(Axis.class);
			rest.remove(s.getValue(BlockStateProperties.FACING).getAxis());
			rest.remove(s.getValue(PropertyHolder.ORIENTATION).getAxis());
			return rest;
		}
		if (s.getBlock() instanceof AbstractFramedDoubleBlock) {
			var pair = AbstractFramedDoubleBlock.getStatePair(s);
			out.addAll(axes(pair.getA()));
			out.retainAll(axes(pair.getB()));
			return out;
		}
		Set<Axis> even = even(s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()));
		// A slab or panel with a half slope that runs the other way: to both sides
		if (even.isEmpty() && s.hasProperty(FramedProperties.FACING_HOR)) return EnumSet.of(s.getValue(FramedProperties.FACING_HOR).getClockWise().getAxis());
		if (even.size() < 3) return even;
		return s.hasProperty(BlockStateProperties.FACING) ? EnumSet.of(s.getValue(BlockStateProperties.FACING).getAxis()) : out;   // a half pillar
	}

	/** Axes on which every slice of the shape is the same: those it fills from side to side, else all. */
	private static Set<Axis> even(VoxelShape shape) {
		Set<Axis> full = EnumSet.noneOf(Axis.class), all = EnumSet.noneOf(Axis.class);
		if (shape.isEmpty()) return all;
		List<AABB> boxes = shape.toAabbs();
		for (Axis a : Axis.values()) {
			double min = shape.min(a), max = shape.max(a);
			if (!boxes.stream().allMatch(b -> Math.abs(b.min(a) - min) < 1e-4 && Math.abs(b.max(a) - max) < 1e-4)) continue;
			all.add(a);
			if (max - min > 0.999) full.add(a);
		}
		return full.isEmpty() ? all : full;
	}
}
