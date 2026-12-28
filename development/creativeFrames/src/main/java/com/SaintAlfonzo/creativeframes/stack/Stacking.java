// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.stack;

import com.SaintAlfonzo.creativeframes.FramesConfig;
import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.content.copycat.slope.CopycatSlopeBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.foundation.placement.PlacementOffset;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.common.data.PropertyHolder;
import xfacthd.framedblocks.common.util.FramedUtils;

/**
 * Placing a second piece into the free part of a block makes the double block (plan CF20), and a rail on a copycat slope makes the rail
 * slope, as FramedBlocks does on its own slope. The same click goes on with a row of blocks ({@link Lines}). Sneaking places next to the block instead, as with every block.
 */
public final class Stacking {

	/** What a click makes: the whole block, which slot the new piece takes, the piece whose sound plays, and the piece as the preview draws it. */
	public record Target(BlockState state, boolean second, BlockState added, BlockState ghost) {}

	private Stacking() {}

	/** Registered in common setup, so it runs after FTB Chunks' claim check (same priority). */
	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, Stacking::rightClick);
	}

	private static void rightClick(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack stack = event.getItemStack();
		Target target = target(level, player, event.getHand(), stack, event.getHitVec());
		if (target == null) {
			PlacementOffset next = Lines.next(level, player, stack, event.getHitVec());
			if (next == null) return;
			event.setCanceled(true);
			boolean fill = event.getHand() == InteractionHand.MAIN_HAND && stack.getTagElement("BlockEntityTag") == null;
			InteractionResult result = next.placeInWorld(level, (BlockItem) stack.getItem(), player, event.getHand(), event.getHitVec());
			// FramedBlocks fills a new block from the other hand only when it sees the held stack itself; Create hands it a copy
			if (fill && !level.isClientSide && result.consumesAction() && level.getBlockState(next.getBlockPos()).getBlock() instanceof IFramedBlock framed)
				framed.tryApplyCamoImmediately(level, next.getBlockPos(), player, player.getMainHandItem());
			event.setCancellationResult(result);
			return;
		}
		event.setCanceled(true);
		BlockState old = level.getBlockState(pos);
		CarryOver.Held held = CarryOver.held(level, pos, old);
		if (held == null) {
			if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.creativeframes.stack_refused"), true);
			event.setCancellationResult(InteractionResult.FAIL);
			return;
		}
		boolean ok = player.mayUseItemAt(pos, event.getFace(), stack) && target.state().canSurvive(level, pos)
				&& level.isUnobstructed(target.state(), pos, CollisionContext.of(player));
		if (ok && !level.isClientSide)
			ok = CarryOver.replace(level, pos, player, stack, event.getFace(), held, target.state(), target.second(), target.added().getSoundType());
		event.setCancellationResult(ok ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.FAIL);
	}

	/** The block this click would make, or null. Also asked by the placement outline. */
	public static Target target(Level level, Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
		if (stack.isEmpty() || !FramesConfig.STACKING.get() || player.isSecondaryUseActive() || player.isSpectator() || !player.mayBuild()) return null;
		BlockPos pos = hit.getBlockPos();
		BlockState placed = level.getBlockState(pos);
		if (!(placed.getBlock() instanceof ICopycatBlock) && !(placed.getBlock() instanceof IFramedBlock)) return null;
		Target rail = rail(placed, stack, hit.getDirection());
		if (rail != null) return rail;
		if (!(stack.getItem() instanceof BlockItem item) || stack.getTagElement("BlockEntityTag") != null
				|| !(item.getBlock() instanceof ICopycatBlock) && !(item.getBlock() instanceof IFramedBlock)) return null;
		Vec3 spot = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
		Map<String, String> wish = wish(level, player, hand, stack, item, hit);
		Doubles.Match m = Doubles.get().find(placed, id -> places(item, id), spot, hit.getDirection(), match -> likeness(match, wish));
		if (m == null) return null;
		BlockState next = m.entry().state();
		if (next.hasProperty(BlockStateProperties.WATERLOGGED) && placed.hasProperty(BlockStateProperties.WATERLOGGED))
			next = next.setValue(BlockStateProperties.WATERLOGGED, placed.getValue(BlockStateProperties.WATERLOGGED));
		if (next.hasProperty(FramedProperties.Y_SLOPE))
			next = next.setValue(FramedProperties.Y_SLOPE, (placed.hasProperty(FramedProperties.Y_SLOPE) ? placed : next.getBlock().defaultBlockState()).getValue(FramedProperties.Y_SLOPE));
		return new Target(next, !m.placedFirst(), m.added(), m.added());
	}

	private static boolean places(BlockItem item, String id) {
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return block != null && block != Blocks.AIR && block.asItem() == item;
	}

	/** The values the item would place with from where the player stands: they choose between turns of one double. */
	private static Map<String, String> wish(Level level, Player player, InteractionHand hand, ItemStack stack, BlockItem item, BlockHitResult hit) {
		try {
			BlockState state = item.getBlock().getStateForPlacement(new BlockPlaceContext(new UseOnContext(level, player, hand, stack, hit)));
			return state == null ? Map.of() : Doubles.piece(state).values();
		} catch (RuntimeException e) {
			return Map.of();   // a block that looks at its place more closely than needed here
		}
	}

	private static int likeness(Doubles.Match m, Map<String, String> wish) {
		int n = 0;
		for (Map.Entry<String, String> e : wish.entrySet()) if (e.getValue().equals(m.addedNow().values().get(e.getKey()))) n += e.getKey().equals("facing") ? 4 : 1;
		return n;
	}

	/** FramedBlocks' own rule for rails on its slope: on the slanted side of an upright slope. */
	private static Target rail(BlockState placed, ItemStack stack, Direction face) {
		if (!CCBlocks.COPYCAT_SLOPE.has(placed) || !FramedUtils.isRailItem(stack.getItem())) return null;
		Direction facing = placed.getValue(CopycatSlopeBlock.FACING);
		if (placed.getValue(CopycatSlopeBlock.HALF) != Half.BOTTOM || face != Direction.UP && face != facing.getOpposite()) return null;
		BlockState next = FramedUtils.getRailSlopeBlock(stack.getItem()).defaultBlockState()
				.setValue(PropertyHolder.ASCENDING_RAIL_SHAPE, FramedUtils.getAscendingRailShapeFromDirection(facing))
				.setValue(BlockStateProperties.WATERLOGGED, placed.getValue(BlockStateProperties.WATERLOGGED));
		BlockState ghost = stack.getItem() instanceof BlockItem item && item.getBlock() instanceof BaseRailBlock block
				? block.defaultBlockState().setValue(block.getShapeProperty(), next.getValue(PropertyHolder.ASCENDING_RAIL_SHAPE)) : null;
		return new Target(next, false, Blocks.RAIL.defaultBlockState(), ghost);
	}
}
