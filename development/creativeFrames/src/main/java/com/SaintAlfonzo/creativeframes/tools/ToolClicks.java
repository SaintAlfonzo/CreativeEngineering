// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import com.SaintAlfonzo.creativeframes.FrameExtras;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.loading.FMLEnvironment;
import xfacthd.framedblocks.api.block.FramedBlockEntity;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.client.util.ClientAccess;
import xfacthd.framedblocks.common.item.FramedBlueprintItem;

/**
 * Tool clicks on framed and copycat blocks (plan CF23, CF48). Registered in common setup at priority HIGH: after FTB Chunks'
 * claim check, which has the same priority and registers earlier, and before the blocks and items see the click. Create's own
 * handler for other wrenches, HIGH as well, leaves copycat blocks alone through a mixin.
 */
public final class ToolClicks {

	private ToolClicks() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, ToolClicks::rightClick);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, ToolClicks::leftClick);
		MinecraftForge.EVENT_BUS.addListener(ToolClicks::harvest);
	}

	/** Every framed block drops whatever breaks it (plan CF55); this also gives the look-at tooltip its check mark and a hand the usual speed. */
	private static void harvest(PlayerEvent.HarvestCheck event) {
		Block block = event.getTargetBlock().getBlock();
		if (block instanceof ICopycatBlock || block instanceof CopycatBlock || block instanceof IFramedBlock) event.setCanHarvest(true);
	}

	private static void rightClick(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty() || !player.mayBuild() || player.isSpectator() || !FrameTools.on()) return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		InteractionResult result = null;
		if (stack.getItem() instanceof FramedBlueprintItem) result = CopycatBlueprint.use(level, pos, state, player, event.getHand(), event.getHitVec(), stack);
		else if (state.getBlock() instanceof IFramedBlock block) result = framed(level, pos, state, block, player, event.getHand(), event.getHitVec(), stack);
		else if (state.getBlock() instanceof ICopycatBlock) result = copycat(level, pos, state, player, event.getHand(), event.getHitVec(), stack);
		if (result == null) return;
		event.setCanceled(true);
		event.setCancellationResult(result);
	}

	/** FramedBlocks does the work itself once its tool tests know the new tools; only what it would get wrong is handled here. */
	private static InteractionResult framed(Level level, BlockPos pos, BlockState state, IFramedBlock block, Player player, InteractionHand hand,
			BlockHitResult hit, ItemStack stack) {
		if (FrameTools.engineersHammer(stack)) {
			// It is in the wrench tag, so the block would turn. Nothing to take out: nothing happens.
			InteractionResult result = level.getBlockEntity(pos) instanceof FramedBlockEntity be ? be.handleInteraction(player, hand, hit) : InteractionResult.PASS;
			return result == InteractionResult.PASS ? InteractionResult.FAIL : result;
		}
		if (FrameTools.engineersScrewdriver(stack)) {
			InteractionResult result = level.getBlockEntity(pos) instanceof FramedBlockEntity be ? be.handleInteraction(player, hand, hit) : InteractionResult.PASS;
			return result == InteractionResult.PASS ? null : result;
		}
		if (FrameTools.wrench(stack) && !player.isShiftKeyDown()) {
			BlockState next = block.rotate(state, hit, Rotation.CLOCKWISE_90);
			if (next != state && !next.canSurvive(level, pos)) return InteractionResult.FAIL;
		}
		return null;
	}

	private static InteractionResult copycat(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, BlockHitResult hit, ItemStack stack) {
		if (!(level.getBlockEntity(pos) instanceof ICopycatBlockEntity copycat)) return null;
		BlockEntity be = (BlockEntity) copycat;
		boolean client = level.isClientSide;
		InteractionResult done = InteractionResult.sidedSuccess(client);
		UseOnContext ctx = new UseOnContext(player, hand, hit);
		if (FrameTools.hammer(stack)) {
			String slot = CopycatSlots.hit(state, level, pos, hit, copycat);
			if (slot == null || !CopycatSlots.get(copycat, slot).filled()) return InteractionResult.FAIL;
			// Copycats' own way of giving the inner block back; Creative Frames' wrench never gets there
			if (!client) ((IWrenchable) state.getBlock()).onWrenched(state, ctx);
			return done;
		}
		if (FrameTools.wrench(stack)) {
			if (player.isShiftKeyDown()) {
				// The Create wrench picks the block up by itself
				return AllItems.WRENCH.isIn(stack) ? null : ((IWrenchable) state.getBlock()).onSneakWrenched(state, ctx);
			}
			return client || CopycatRotation.rotate(level, pos, state, ctx) ? done : InteractionResult.FAIL;
		}
		if (FrameTools.screwdriver(stack)) {
			String slot = CopycatSlots.hit(state, level, pos, hit, copycat);
			if (slot == null || !CopycatSlots.get(copycat, slot).filled()) return null;
			if (client) return done;
			boolean turned = copycat instanceof IMultiStateCopycatBlockEntity multi && !slot.equals(CopycatSlots.ONE) ? multi.cycleMaterial(slot) : copycat.cycleMaterial();
			if (!turned) return InteractionResult.FAIL;
			level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.75F, 0.95F);
			return done;
		}
		if (stack.is(Utils.FRAMED_KEY.get())) {
			if (!FrameTools.lockable(state.getBlock())) return null;
			if (!client) {
				boolean lock = !FrameExtras.get(be, FrameConverter.LOCKED);
				FrameExtras.set(be, FrameConverter.LOCKED, lock);
				player.displayClientMessage(Component.translatable(IFramedBlock.LOCK_MESSAGE, lock ? IFramedBlock.STATE_LOCKED : IFramedBlock.STATE_UNLOCKED), true);
			}
			return done;
		}
		if (stack.is(Utils.FRAMED_REINFORCEMENT.get()) && !FrameExtras.get(be, FrameConverter.REINFORCED)) {
			if (!client && FrameExtras.set(be, FrameConverter.REINFORCED, true) && !player.isCreative()) stack.shrink(1);
			return done;
		}
		if (stack.is(Tags.Items.DUSTS_GLOWSTONE) && !FrameExtras.get(be, FrameConverter.GLOWING)) {
			if (!client && FrameExtras.set(be, FrameConverter.GLOWING, true) && !player.isCreative()) stack.shrink(1);
			return done;
		}
		if (FrameExtras.get(be, FrameConverter.REINFORCED) && FrameTools.takesReinforcement(stack)) {
			if (!client && FrameExtras.set(be, FrameConverter.REINFORCED, false)) {
				stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
				player.getInventory().placeItemBackInInventory(new ItemStack(Utils.FRAMED_REINFORCEMENT.get()));
			}
			return done;
		}
		return null;
	}

	/**
	 * FramedBlocks turns the texture of a sloped side in a static interface method no mixin can reach, so the Create wrench does it here,
	 * on both sides as there. All other left clicks go through FramedBlocks' own handler.
	 */
	private static void leftClick(PlayerInteractEvent.LeftClickBlock event) {
		Player player = event.getEntity();
		if (!AllItems.WRENCH.isIn(player.getMainHandItem()) || !player.mayBuild() || !FrameTools.on()) return;
		Level level = event.getLevel();
		BlockState state = level.getBlockState(event.getPos());
		Block block = state.getBlock();
		if (!(block instanceof IFramedBlock) || !state.hasProperty(FramedProperties.Y_SLOPE)) return;
		level.setBlockAndUpdate(event.getPos(), state.cycle(FramedProperties.Y_SLOPE));
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.CONSUME);
		if (FMLEnvironment.dist.isClient() && level.isClientSide) ClientAccess.resetDestroyDelay();
	}
}
