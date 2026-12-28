// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.schematic;

import com.SaintAlfonzo.creativeframes.FrameExtras;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.simibubi.create.compat.framedblocks.FramedBlocksInSchematics;
import com.simibubi.create.content.schematics.requirement.ISpecialBlockEntityItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.foundation.utility.NBTProcessors;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.blockentity.FramedFlowerPotBlockEntity;
import xfacthd.framedblocks.common.blockentity.FramedItemFrameBlockEntity;

/**
 * What Create's Schematicannon prints and asks for on framed and copycat blocks (plan CF18). Create itself knows the inner blocks of
 * FramedBlocks' own ids and of copycats. Added here: the look of special blocks (sign text, plant, framed item, target color,
 * collapsed corners), the inner blocks of the upper door parts, which Create prints only by the lower one, and glow, walk-through and
 * reinforcement of copycat blocks.
 */
public final class FrameSchematics {

	/** The upper parts of a door inside the data of its lowest one. */
	private static final String PARTS = "creativeframes_parts";
	private static final List<String> LOOK = List.of("overlay_color", "offsets", "face", "rotation", "text0", "text1", "text2", "text3", "color", "glowingText");
	private static final String[] TEXTS = {"text0", "text1", "text2", "text3"};

	private FrameSchematics() {}

	/** Create drops the whole data of a block that can hold commands; a framed sign keeps it without the texts that have a click action. */
	public static void register() {
		NBTProcessors.addProcessor(FBContent.blockEntityTypeFramedSign.get(), tag -> {
			for (String text : TEXTS) if (NBTProcessors.textComponentHasClickEvent(tag.getString(text))) tag.remove(text);
			return tag;
		});
	}

	/** Create asks for the namespace framedblocks; every block of the kind counts, this mod's and the tall doors too. */
	public static boolean framed(Object entry) {
		return entry instanceof IFramedBlock;
	}

	/** Adds the look of the special framed blocks to what Create keeps. */
	public static void keepLook(CompoundTag kept, BlockEntity be) {
		CompoundTag all = be.saveWithoutMetadata();
		for (String key : LOOK) if (all.contains(key)) kept.put(key, all.get(key).copy());
		if (be instanceof FramedFlowerPotBlockEntity pot && pot.hasFlowerBlock()) kept.put("flower", all.get("flower").copy());
		ItemStack shown = shown(be);
		if (!shown.isEmpty()) kept.put("item", shown.save(new CompoundTag()));
	}

	/** Items the special framed blocks cost on top of what Create asks for. */
	public static ItemRequirement lookCost(BlockEntity be) {
		List<ItemRequirement.StackRequirement> out = new ArrayList<>();
		if (be instanceof FramedFlowerPotBlockEntity pot && pot.hasFlowerBlock()) out.add(one(new ItemStack(pot.getFlowerBlock())));
		ItemStack shown = shown(be);
		if (!shown.isEmpty()) out.add(new ItemRequirement.StrictNbtStackRequirement(shown, ItemUseType.CONSUME));
		return all(out);
	}

	/** The item in a framed item frame; none when it carries data a schematic must not give away (a filled map, a full bag). */
	private static ItemStack shown(BlockEntity be) {
		if (!(be instanceof FramedItemFrameBlockEntity frame) || !frame.hasItem()) return ItemStack.EMPTY;
		ItemStack item = frame.getItem().copy(), safe = NBTProcessors.withUnsafeNBTDiscarded(item);
		return Objects.equals(item.getTag(), safe.getTag()) ? safe : ItemStack.EMPTY;
	}

	/** Called on all data Create prepares: adds the values of a copycat block and the upper parts of a door. */
	public static CompoundTag extend(CompoundTag data, BlockState state, BlockEntity be) {
		CompoundTag out = data;
		if (be instanceof ICopycatBlockEntity && be.getPersistentData().contains(FrameConverter.EXTRA)) {
			if (out == null) out = new CompoundTag();
			CompoundTag forge = new CompoundTag();
			forge.put(FrameConverter.EXTRA, be.getPersistentData().getCompound(FrameConverter.EXTRA).copy());
			out.put("ForgeData", forge);
		}
		ListTag parts = new ListTag();
		for (BlockEntity upper : upperParts(state, be)) {
			CompoundTag part = new CompoundTag();
			part.put("state", NbtUtils.writeBlockState(upper.getBlockState()));
			CompoundTag inner = BlockHelper.prepareBlockEntityData(upper.getBlockState(), upper);
			if (inner != null) part.put("data", inner);
			parts.add(part);
		}
		if (parts.isEmpty()) return out;
		if (out == null) out = new CompoundTag();
		out.put(PARTS, parts);
		return out;
	}

	/** After Create placed a block: fills the upper parts its lowest part brought along. */
	public static void placeParts(Level level, BlockState state, BlockPos pos, CompoundTag data) {
		if (data == null) return;
		// Onto a copycat that stands there already Create hands over the inner block only
		BlockEntity own = level.getBlockEntity(pos);
		if (own instanceof ICopycatBlockEntity) {
			CompoundTag extra = data.getCompound("ForgeData").getCompound(FrameConverter.EXTRA);
			for (String key : List.of(FrameConverter.REINFORCED, FrameConverter.GLOWING, FrameConverter.INTANGIBLE)) if (extra.getBoolean(key)) FrameExtras.set(own, key, true);
		}
		if (!data.contains(PARTS)) return;
		ListTag parts = data.getList(PARTS, Tag.TAG_COMPOUND);
		for (int i = 0; i < parts.size(); i++) {
			BlockPos at = pos.above(i + 1);
			if (level.getBlockState(at).getBlock() != state.getBlock()) return;
			CompoundTag part = parts.getCompound(i);
			BlockState upper = NbtUtils.readBlockState(part.getCompound("state"));
			if (upper.getBlock() != state.getBlock()) return;
			if (upper.hasProperty(BlockStateProperties.WATERLOGGED)) upper = upper.setValue(BlockStateProperties.WATERLOGGED, false);
			if (upper.hasProperty(BlockStateProperties.POWERED)) upper = upper.setValue(BlockStateProperties.POWERED, false);
			level.setBlock(at, upper, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			BlockEntity be = level.getBlockEntity(at);
			if (be == null || !part.contains("data")) continue;
			CompoundTag tag = part.getCompound("data").copy();
			tag.putInt("x", at.getX());
			tag.putInt("y", at.getY());
			tag.putInt("z", at.getZ());
			be.load(tag);
			be.setChanged();
			level.sendBlockUpdated(at, upper, upper, Block.UPDATE_CLIENTS);
		}
	}

	/** What Create's list lacks for this block: values of a copycat block, inner blocks of the upper door parts. */
	public static ItemRequirement cost(ItemRequirement own, BlockState state, BlockEntity be) {
		ItemRequirement out = own;
		if (state.getBlock() instanceof ICopycatBlock && state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
			// Copycats+ prints the upper half on its own, but the lower one paid for the door
			out = be instanceof ISpecialBlockEntityItemRequirement special ? special.getRequiredItems(state) : ItemRequirement.NONE;
		}
		out = out.union(extras(be));
		for (BlockEntity upper : upperParts(state, be)) {
			if (upper instanceof ISpecialBlockEntityItemRequirement special) out = out.union(special.getRequiredItems(upper.getBlockState()));
			else if (framed(upper.getBlockState().getBlock())) out = out.union(FramedBlocksInSchematics.getRequiredItems(upper.getBlockState(), upper));
			out = out.union(extras(upper));
		}
		return out;
	}

	private static ItemRequirement extras(BlockEntity be) {
		if (!(be instanceof ICopycatBlockEntity)) return ItemRequirement.NONE;
		List<ItemRequirement.StackRequirement> out = new ArrayList<>();
		if (FrameExtras.get(be, FrameConverter.INTANGIBLE)) out.add(one(new ItemStack(Items.PHANTOM_MEMBRANE)));
		if (FrameExtras.get(be, FrameConverter.GLOWING)) out.add(one(new ItemStack(Items.GLOWSTONE_DUST)));
		if (FrameExtras.get(be, FrameConverter.REINFORCED)) out.add(one(new ItemStack(FBContent.itemFramedReinforcement.get())));
		return all(out);
	}

	private static ItemRequirement.StackRequirement one(ItemStack stack) {
		return new ItemRequirement.StackRequirement(stack, ItemUseType.CONSUME);
	}

	private static ItemRequirement all(List<ItemRequirement.StackRequirement> list) {
		return list.isEmpty() ? ItemRequirement.NONE : new ItemRequirement(list);
	}

	private static List<BlockEntity> upperParts(BlockState state, BlockEntity be) {
		int parts = be == null || be.getLevel() == null ? 0 : partsAbove(state);
		List<BlockEntity> out = new ArrayList<>();
		for (int i = 1; i <= parts; i++) {
			BlockEntity upper = be.getLevel().getBlockEntity(be.getBlockPos().above(i));
			if (upper == null || upper.getBlockState().getBlock() != state.getBlock()) break;
			out.add(upper);
		}
		return out;
	}

	/** How many more parts stand on this lowest part of a framed door; 0 for anything else, copycat doors too: Copycats+ prints their halves apart. */
	public static int partsAbove(BlockState state) {
		if (!framed(state.getBlock())) return 0;
		if (state.getBlock() instanceof DoorBlock) return state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? 1 : 0;
		return "lower".equals(third(state)) ? 2 : 0;
	}

	/** A tall framed door is printed by its lowest part only: Create would ask for a door per part. */
	public static boolean printedByLowest(BlockState state) {
		String third = framed(state.getBlock()) ? third(state) : null;
		return third != null && !third.equals("lower");
	}

	/** Dramatic Doors' part of a tall door, by name since that mod is optional; null for any other block. */
	private static String third(BlockState state) {
		return state.getValues().entrySet().stream().filter(e -> e.getKey().getName().equals("third") && e.getValue() instanceof StringRepresentable)
				.map(e -> ((StringRepresentable) e.getValue()).getSerializedName()).findFirst().orElse(null);
	}

	/** A tall door replaces two more blocks, which Create does not look at: whether its mode lets both go. */
	public static boolean roomAbove(Level level, BlockPos pos, BlockState state, int replaceMode, boolean replaceBlockEntities) {
		if (third(state) == null || !framed(state.getBlock())) return true;
		for (int i = 1; i <= partsAbove(state); i++) {
			BlockPos at = pos.above(i);
			BlockState there = level.getBlockState(at);
			if (there.getBlock() == state.getBlock()) continue;
			if (there.hasBlockEntity() && !replaceBlockEntities || there.getDestroySpeed(level, at) == -1) return false;
			if (replaceMode < 2 && !there.isAir() && there.isRedstoneConductor(level, at)) return false;
		}
		return true;
	}
}
