// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import com.SaintAlfonzo.creativeframes.FrameExtras;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.simibubi.create.content.kinetics.simpleRelays.AbstractSimpleShaftBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.common.item.FramedBlueprintItem;

/**
 * The Framed Blueprint on copycat blocks (plan CF48, premises L8). It uses FramedBlocks' own item tag, so clearing the blueprint and
 * its tooltip keep working; the copy itself lies in {@code camo_data.creativeframes}. A copy costs what breaking the original
 * gives: one item per piece, the inner blocks, and the glowstone dust and reinforcement. A shape made of parts keeps the exact
 * place of its parts, as each inner block belongs to one; every other shape turns the way it is placed.
 */
final class CopycatBlueprint {

	private static final String DATA = "blueprint_data";
	private static final String BLOCK = "framed_block";
	private static final String CAMO = "camo_data";
	/** Properties a copy keeps although the block is placed anew: how many layers, which style. */
	private static final Set<String> KEPT = Set.of("layers", "style", "rails", "steps");

	/** One block of the copy: a door has two. */
	private record Half(List<CopycatSlots.Slot> slots, boolean glowing, boolean reinforced) {}

	private CopycatBlueprint() {}

	/** Null: not about a copycat block, FramedBlocks goes on. */
	static InteractionResult use(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, BlockHitResult hit, ItemStack stack) {
		if (player.isShiftKeyDown()) {
			if (!(state.getBlock() instanceof ICopycatBlock) || !(level.getBlockEntity(pos) instanceof ICopycatBlockEntity)) return null;
			return level.isClientSide || write((ServerLevel) level, pos, state, player, stack) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.FAIL;
		}
		CompoundTag data = stack.getTagElement(DATA);
		if (data == null || !data.getCompound(CAMO).contains(FrameConverter.EXTRA)) return null;
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(data.getString(BLOCK)));
		if (!(block instanceof ICopycatBlock)) return InteractionResult.FAIL;
		if (level.isClientSide) return InteractionResult.SUCCESS;
		return paste((ServerLevel) level, block, data.getCompound(CAMO).getCompound(FrameConverter.EXTRA), player, hand, hit)
				? InteractionResult.CONSUME : InteractionResult.FAIL;
	}

	/** The items the bare block drops: one stack of its own item, as many as it has pieces. */
	private static ItemStack pieces(ServerLevel level, BlockPos pos, BlockState state) {
		ItemStack out = ItemStack.EMPTY;
		for (ItemStack drop : Block.getDrops(state, level, pos, null)) {
			if (!(drop.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof ICopycatBlock)) continue;
			if (out.isEmpty()) out = drop.copy();
			else if (ItemStack.isSameItemSameTags(out, drop)) out.grow(drop.getCount());
		}
		return out;
	}

	private static boolean exact(Block block) {
		return block instanceof IMultiStateCopycatBlock && !(block instanceof AbstractSimpleShaftBlock);
	}

	private static boolean write(ServerLevel level, BlockPos pos, BlockState state, Player player, ItemStack stack) {
		if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
			pos = pos.below();
			state = level.getBlockState(pos);
		}
		if (!(state.getBlock() instanceof ICopycatBlock) || !(level.getBlockEntity(pos) instanceof ICopycatBlockEntity be)) return false;
		ItemStack item = pieces(level, pos, state);
		if (item.isEmpty()) return false;
		Block placed = ((BlockItem) item.getItem()).getBlock();
		CompoundTag copy = new CompoundTag();
		copy.put("lower", save(state, be));
		if (state.getBlock() instanceof DoorBlock && level.getBlockEntity(pos.above()) instanceof ICopycatBlockEntity upper
				&& level.getBlockState(pos.above()).is(state.getBlock())) copy.put("upper", save(level.getBlockState(pos.above()), upper));
		// A glass pipe is placed as a pipe: another block, so no state to keep
		if (placed == state.getBlock()) copy.put("state", NbtUtils.writeBlockState(state));
		CompoundTag camo = new CompoundTag();
		camo.putBoolean(FrameConverter.GLOWING, FrameExtras.get((BlockEntity) be, FrameConverter.GLOWING));
		camo.putBoolean(FrameConverter.REINFORCED, FrameExtras.get((BlockEntity) be, FrameConverter.REINFORCED));
		camo.put(FrameConverter.EXTRA, copy);
		CompoundTag data = stack.getOrCreateTagElement(DATA);
		data.putString(BLOCK, ForgeRegistries.BLOCKS.getKey(placed).toString());
		data.put(CAMO, camo);
		data.remove("camo_data_two");
		return true;
	}

	private static CompoundTag save(BlockState state, ICopycatBlockEntity be) {
		CompoundTag out = new CompoundTag();
		ListTag slots = new ListTag();
		for (CopycatSlots.Slot slot : CopycatSlots.all(state, be)) {
			if (!slot.filled()) continue;
			CompoundTag tag = new CompoundTag();
			tag.putString("slot", slot.name());
			tag.put("material", NbtUtils.writeBlockState(slot.material()));
			if (!slot.item().isEmpty()) tag.put("item", slot.item().save(new CompoundTag()));
			tag.putBoolean("connected", slot.connected());
			slots.add(tag);
		}
		out.put("slots", slots);
		out.putBoolean(FrameConverter.GLOWING, FrameExtras.get((BlockEntity) be, FrameConverter.GLOWING));
		out.putBoolean(FrameConverter.REINFORCED, FrameExtras.get((BlockEntity) be, FrameConverter.REINFORCED));
		return out;
	}

	/**
	 * Reads one block of the copy. Every inner block is paid for once per block, by an item the block accepts; what fails that test is left
	 * out, as the block would lose it at the next load.
	 */
	private static Half read(CompoundTag tag, Block block, ServerLevel level, BlockPos pos) {
		List<CopycatSlots.Slot> slots = new ArrayList<>();
		List<Block> paid = new ArrayList<>();
		for (Tag t : tag.getList("slots", Tag.TAG_COMPOUND)) {
			CompoundTag s = (CompoundTag) t;
			BlockState material = NbtUtils.readBlockState(s.getCompound("material"));
			ItemStack item = s.contains("item") ? ItemStack.of(s.getCompound("item")) : ItemStack.EMPTY;
			if (item.isEmpty()) item = new ItemStack(material.getBlock());
			if (item.isEmpty()) continue;
			item.setCount(1);
			BlockState accepted = ((ICopycatBlock) block).getAcceptedBlockState(level, pos, item, null);
			if (accepted == null || !accepted.is(material.getBlock())) continue;
			boolean first = !paid.contains(material.getBlock());
			if (first) paid.add(material.getBlock());
			slots.add(new CopycatSlots.Slot(s.getString("slot"), material, first || s.contains("item") ? item : ItemStack.EMPTY, s.getBoolean("connected")));
		}
		return new Half(slots, tag.getBoolean(FrameConverter.GLOWING), tag.getBoolean(FrameConverter.REINFORCED));
	}

	private static boolean paste(ServerLevel level, Block block, CompoundTag copy, Player player, InteractionHand hand, BlockHitResult hit) {
		// The place next to the click unless the clicked block gives way: never into a copycat block that would take another piece
		BlockPlaceContext spot = new BlockPlaceContext(new UseOnContext(player, hand, hit));
		BlockPos pos = spot.getClickedPos();
		BlockState there = level.getBlockState(pos);
		if (there.getBlock() instanceof ICopycatBlock || !there.canBeReplaced(spot) || !player.mayUseItemAt(pos, hit.getDirection(), player.getItemInHand(hand))) return false;

		BlockState kept = copy.contains("state") ? NbtUtils.readBlockState(copy.getCompound("state")) : block.defaultBlockState();
		if (!kept.is(block)) return false;
		ItemStack cost = pieces(level, pos, kept);
		if (cost.isEmpty() || ((BlockItem) cost.getItem()).getBlock() != block) return false;
		if (exact(block) && !level.isUnobstructed(kept, pos, CollisionContext.of(player))) return false;
		Half lower = read(copy.getCompound("lower"), block, level, pos);
		Half upper = copy.contains("upper") ? read(copy.getCompound("upper"), block, level, pos.above()) : null;

		boolean free = player.isCreative();
		List<ItemStack> needs = new ArrayList<>();
		add(needs, cost);
		for (Half half : upper == null ? List.of(lower) : List.of(lower, upper)) {
			half.slots().forEach(s -> add(needs, s.item()));
			if (half.glowing()) add(needs, new ItemStack(Items.GLOWSTONE_DUST));
			if (half.reinforced()) add(needs, new ItemStack(Utils.FRAMED_REINFORCEMENT.get()));
		}
		if (!free) {
			List<ItemStack> missing = needs.stream().filter(n -> count(player.getInventory(), n) < n.getCount()).toList();
			if (!missing.isEmpty()) {
				player.sendSystemMessage(Component.translatable(FramedBlueprintItem.MISSING_MATERIALS)
						.append(missing.stream().map(s -> "\n  - " + s.getCount() + " " + s.getHoverName().getString()).collect(Collectors.joining()))
						.withStyle(ChatFormatting.GRAY));
				return false;
			}
		}

		// Placed by its own item, so support, claims and other mods have their say; only then anything is paid
		ItemStack placer = cost.copy();
		placer.setCount(1);
		BlockHitResult at = new BlockHitResult(hit.getLocation(), hit.getDirection(), pos, hit.isInside());
		InteractionResult result = placer.useOn(new UseOnContext(level, player, hand, placer, at));
		BlockState now = level.getBlockState(pos);
		if (!result.consumesAction() || !now.is(block)) return false;
		giveBack(level, pos, player, free);
		if (upper != null) giveBack(level, pos.above(), player, free);
		BlockState end = exact(block) ? kept : now;
		if (!exact(block)) for (Property<?> p : kept.getProperties()) if (KEPT.contains(p.getName())) end = with(end, kept, p);
		if (end.hasProperty(BlockStateProperties.WATERLOGGED) && now.hasProperty(BlockStateProperties.WATERLOGGED))
			end = end.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
		if (end != now) level.setBlock(pos, end, Block.UPDATE_ALL);
		if (!free) needs.forEach(n -> take(player.getInventory(), n));
		fill(level, pos, lower);
		if (upper != null) fill(level, pos.above(), upper);
		return true;
	}

	private static <T extends Comparable<T>> BlockState with(BlockState to, BlockState from, Property<T> p) {
		return to.hasProperty(p) ? to.setValue(p, from.getValue(p)) : to;
	}

	/** Copycats fill themselves from the other hand when placed. That block goes back before the copy is written. */
	private static void giveBack(ServerLevel level, BlockPos pos, Player player, boolean free) {
		if (!(level.getBlockEntity(pos) instanceof ICopycatBlockEntity be)) return;
		for (CopycatSlots.Slot slot : CopycatSlots.takeAll(be)) if (!free && !slot.item().isEmpty()) player.getInventory().placeItemBackInInventory(slot.item());
	}

	private static void fill(ServerLevel level, BlockPos pos, Half half) {
		if (!(level.getBlockEntity(pos) instanceof ICopycatBlockEntity be)) return;
		List<String> names = CopycatSlots.names(level.getBlockState(pos), be);
		for (CopycatSlots.Slot slot : half.slots()) {
			if (names.contains(slot.name())) CopycatSlots.put(be, slot);
			else Block.popResource(level, pos, slot.item());
		}
		CopycatSlots.sync(be);
		if (half.glowing()) FrameExtras.set((BlockEntity) be, FrameConverter.GLOWING, true);
		if (half.reinforced()) FrameExtras.set((BlockEntity) be, FrameConverter.REINFORCED, true);
	}

	private static void add(List<ItemStack> needs, ItemStack stack) {
		if (stack.isEmpty()) return;
		for (ItemStack need : needs) {
			if (!ItemStack.isSameItemSameTags(need, stack)) continue;
			need.grow(stack.getCount());
			return;
		}
		needs.add(stack.copy());
	}

	private static int count(Inventory inv, ItemStack like) {
		int n = 0;
		for (int i = 0; i < inv.getContainerSize(); i++) if (ItemStack.isSameItemSameTags(inv.getItem(i), like)) n += inv.getItem(i).getCount();
		return n;
	}

	private static void take(Inventory inv, ItemStack need) {
		int left = need.getCount();
		for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
			if (!ItemStack.isSameItemSameTags(inv.getItem(i), need)) continue;
			left -= inv.removeItem(i, left).getCount();
		}
		inv.setChanged();
	}
}
