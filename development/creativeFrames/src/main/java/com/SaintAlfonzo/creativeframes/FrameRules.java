// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.SaintAlfonzo.creativeframes.tools.CopycatSlots;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.IPlantable;
import xfacthd.framedblocks.api.FramedBlocksAPI;
import xfacthd.framedblocks.api.util.Utils;

/**
 * What a copycat block does like a FramedBlocks block (plan CF48, CF55, CF56): it burns like its inner block, an empty one like
 * framed wood; reinforced it does not burn and resists like obsidian; glowing it gives light 15.
 */
public final class FrameRules {

	private FrameRules() {}

	public static boolean glowing(BlockGetter level, BlockPos pos) {
		return FrameExtras.get(level.getBlockEntity(pos), FrameConverter.GLOWING);
	}

	public static boolean reinforced(BlockGetter level, BlockPos pos) {
		return FrameExtras.get(level.getBlockEntity(pos), FrameConverter.REINFORCED);
	}

	public static float resistance(BlockGetter level, BlockPos pos, float own) {
		return reinforced(level, pos) ? Math.max(own, Blocks.OBSIDIAN.getExplosionResistance()) : own;
	}

	public static boolean withstands(BlockGetter level, BlockPos pos, Entity entity) {
		return reinforced(level, pos) && !Blocks.OBSIDIAN.defaultBlockState().canEntityDestroy(level, pos, entity);
	}

	/** Whether every inner block lets this entity destroy it. */
	public static boolean innerDestroyable(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
		return slots(state, level, pos).stream().noneMatch(s -> s.filled() && !s.material().canEntityDestroy(level, pos, entity));
	}

	public static boolean flammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		if (fireproof(level, pos)) return false;
		List<CopycatSlots.Slot> slots = slots(state, level, pos);
		return slots.isEmpty() || slots.stream().anyMatch(s -> !s.filled() || s.material().isFlammable(level, pos, face));
	}

	public static int flammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		return fire(state, level, pos, 20, m -> m.getFlammability(level, pos, face));
	}

	public static int fireSpread(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		return fire(state, level, pos, 5, m -> m.getFireSpreadSpeed(level, pos, face));
	}

	/** As on framed blocks: a plant stands on a full side when the inner block there is one of the soils in FramedBlocks' tag. */
	public static boolean sustains(BlockState state, BlockGetter level, BlockPos pos, Direction side, IPlantable plant) {
		if (!state.isFaceSturdy(level, pos, side, SupportType.FULL)) return false;
		List<CopycatSlots.Slot> slots = slots(state, level, pos);
		if (state.getBlock() instanceof IMultiStateCopycatBlock block && slots.size() > 1) {
			ToIntFunction<CopycatSlots.Slot> out = s -> {   // how far to that side the part lies
				Vec3i at = block.getVectorFromProperty(state, s.name());
				return at.getX() * side.getStepX() + at.getY() * side.getStepY() + at.getZ() * side.getStepZ();
			};
			int last = slots.stream().mapToInt(out).max().getAsInt();
			slots = slots.stream().filter(s -> out.applyAsInt(s) == last).toList();
		}
		return !slots.isEmpty() && slots.stream().allMatch(s -> s.material().is(Utils.CAMO_SUSTAIN_PLANT) && s.material().canSustainPlant(level, pos, side, plant));
	}

	/** The highest value of the parts; an empty part counts as framed wood. */
	private static int fire(BlockState state, BlockGetter level, BlockPos pos, int wood, ToIntFunction<BlockState> value) {
		if (fireproof(level, pos)) return 0;
		return slots(state, level, pos).stream().mapToInt(s -> s.filled() ? value.applyAsInt(s.material()) : wood).max().orElse(wood);
	}

	private static boolean fireproof(BlockGetter level, BlockPos pos) {
		return FramedBlocksAPI.getInstance().areBlocksFireproof() || reinforced(level, pos);
	}

	private static List<CopycatSlots.Slot> slots(BlockState state, BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(pos) instanceof ICopycatBlockEntity be ? CopycatSlots.all(state, be) : List.of();
	}
}
