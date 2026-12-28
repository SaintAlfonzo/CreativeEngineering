// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import com.SaintAlfonzo.creativeframes.CreativeFrames;
import com.SaintAlfonzo.creativeframes.FrameExtras;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.ITransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.kinetics.simpleRelays.AbstractSimpleShaftBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * The wrench turns a copycat block by 90 degrees around the clicked side, or around another axis when that changes nothing
 * (plan CF23). The inner blocks turn along. A turn that would need another block or item, change the number of parts, or leave
 * the block without support is refused, so nothing can pop off. Shafts, cogwheels and pipes keep Create's own wrench use.
 */
public final class CopycatRotation {

	private CopycatRotation() {}

	/** The axes to try for a click on this side. */
	static List<Direction.Axis> axes(Direction face) {
		List<Direction.Axis> out = new ArrayList<>(List.of(face.getAxis()));
		for (Direction.Axis axis : List.of(Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z)) if (!out.contains(axis)) out.add(axis);
		return out;
	}

	private static StructureTransform quarter(Direction.Axis axis) {
		return new StructureTransform(BlockPos.ZERO, axis, Rotation.CLOCKWISE_90, Mirror.NONE);
	}

	/** The state turned around the axis, or null when it stays the same or would become something else. */
	public static BlockState turned(BlockState state, Direction.Axis axis) {
		if (!(state.getBlock() instanceof ITransformableBlock block)) return null;
		BlockState next = block.transform(state, quarter(axis));
		if (next == null || next == state || !next.is(state.getBlock()) || layers(next) != layers(state)) return null;
		if (state.getBlock() instanceof IMultiStateCopycatBlock multi
				&& CopycatSlots.parts(state, multi).size() != CopycatSlots.parts(next, multi).size()) return null;
		return next;
	}

	/** All layer counts together: each layer was paid for with an item. */
	private static int layers(BlockState state) {
		int sum = 0;
		for (Property<?> p : state.getProperties()) if (p instanceof IntegerProperty count) sum += state.getValue(count);
		return sum;
	}

	/** Server side. False: nothing to turn. */
	static boolean rotate(Level level, BlockPos pos, BlockState state, UseOnContext ctx) {
		Block block = state.getBlock();
		if (!(level.getBlockEntity(pos) instanceof ICopycatBlockEntity be)) return false;
		if (block instanceof AbstractSimpleShaftBlock || block instanceof FluidPipeBlock || block instanceof GlassFluidPipeBlock)
			return createsOwn(level, pos, state, be, ctx);
		if (block instanceof DoorBlock) return door(level, pos, state);
		if (FrameTools.connects(block) && !FrameExtras.get((BlockEntity) be, FrameConverter.LOCKED)) return false;
		for (Direction.Axis axis : axes(ctx.getClickedFace())) {
			BlockState next = turned(state, axis);
			if (next == null || !next.canSurvive(level, pos)) continue;
			BlockState shaped = Block.updateFromNeighbourShapes(next, level, pos);
			if (!shaped.is(block)) continue;
			if (!place(level, pos, state, shaped, be, axis)) return false;
			sound(level, pos);
			return true;
		}
		return false;
	}

	private static boolean place(Level level, BlockPos pos, BlockState old, BlockState next, ICopycatBlockEntity be, Direction.Axis axis) {
		List<CopycatSlots.Slot> before = CopycatSlots.all(old, be);
		level.setBlock(pos, next, Block.UPDATE_ALL);
		be.transform(quarter(axis));
		if (level.getBlockEntity(pos) == be && same(before, CopycatSlots.all(next, be))) {
			CopycatSlots.sync(be);
			return true;
		}
		CreativeFrames.LOGGER.warn("[creativeframes] turning {} at {} would have mixed up its inner blocks, put back", old, pos);
		if (level.getBlockEntity(pos) instanceof ICopycatBlockEntity now) CopycatSlots.takeAll(now);
		level.setBlock(pos, old, Block.UPDATE_ALL);
		if (level.getBlockEntity(pos) instanceof ICopycatBlockEntity now) {
			before.forEach(s -> CopycatSlots.put(now, s));
			CopycatSlots.sync(now);
		}
		return false;
	}

	/** The same inner blocks and items, wherever they are now. */
	private static boolean same(List<CopycatSlots.Slot> a, List<CopycatSlots.Slot> b) {
		return key(a).equals(key(b));
	}

	private static List<String> key(List<CopycatSlots.Slot> slots) {
		return slots.stream().map(s -> s.material().getBlock() + "|" + s.item().getItem() + "|" + s.item().getCount() + "|" + s.item().getTag()).sorted().toList();
	}

	/** Both halves in one go: a half that turns alone is turned back by the other one. */
	private static boolean door(Level level, BlockPos pos, BlockState state) {
		BlockPos other = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
		BlockState partner = level.getBlockState(other);
		if (!partner.is(state.getBlock()) || partner.getValue(DoorBlock.HALF) == state.getValue(DoorBlock.HALF)) return false;
		int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
		level.setBlock(pos, state.setValue(DoorBlock.FACING, state.getValue(DoorBlock.FACING).getClockWise()), flags);
		level.setBlock(other, partner.setValue(DoorBlock.FACING, state.getValue(DoorBlock.FACING).getClockWise()), flags);
		for (BlockPos p : List.of(pos, other)) {
			if (level.getBlockEntity(p) instanceof ICopycatBlockEntity be) {
				be.transform(quarter(Direction.Axis.Y));
				CopycatSlots.sync(be);
			}
			level.updateNeighborsAt(p, state.getBlock());
		}
		sound(level, pos);
		return true;
	}

	/**
	 * Create's wrench use of a shaft, cogwheel or pipe (turn, bracket off, glass window). Copycats+ runs it only on an empty block and
	 * takes the inner block out before, so the inner block is set aside for the call and put back after it.
	 */
	private static boolean createsOwn(Level level, BlockPos pos, BlockState state, ICopycatBlockEntity be, UseOnContext ctx) {
		if (!(state.getBlock() instanceof IWrenchable block)) return false;
		CompoundTag extra = ((BlockEntity) be).getPersistentData().getCompound(FrameConverter.EXTRA).copy();
		List<CopycatSlots.Slot> held = CopycatSlots.takeAll(be);
		InteractionResult result = InteractionResult.PASS;
		try {
			result = block.onWrenched(state, ctx);
		} finally {
			if (level.getBlockEntity(pos) instanceof ICopycatBlockEntity now) {
				held.forEach(s -> CopycatSlots.put(now, s));
				if (!extra.isEmpty()) ((BlockEntity) now).getPersistentData().put(FrameConverter.EXTRA, extra);
				CopycatSlots.sync(now);
			} else {
				held.forEach(s -> Block.popResource(level, pos, s.item()));
			}
		}
		return result.consumesAction();
	}

	private static void sound(Level level, BlockPos pos) {
		AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos, 1, level.random.nextFloat() + 0.5F);
	}
}
