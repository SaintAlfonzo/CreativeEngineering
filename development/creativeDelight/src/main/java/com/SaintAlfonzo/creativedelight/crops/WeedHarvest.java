// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Weeds (Immersive Weathering's {@code immersive_weathering:weeds}) are never replanted: any harvest of a weed, at any age
 * and from any source, removes it and drops its loot (owner, 2026-12-05, SF-D2; crops #61; crops.md CR-16, CR-108).
 * <ul>
 * <li>Right-click with an empty main hand or a hoe: the weed is broken with drops, at any age ({@link #onRightClickBlock};
 * Quark's own right-click harvest skips weeds through {@code #quark:simple_harvest_blacklisted}).</li>
 * <li>Create's harvester takes weeds at any age and leaves air ({@code mixin/create/HarvesterWeedsMixin}).</li>
 * <li>Any other harvester that replants (sets a grown weed back to age 0: farmer villagers, mods) has the replant
 * removed ({@link #afterPlace}, from {@code mixin/minecraft/WeedsNoReplantMixin} on {@code BlockBehaviour.onPlace}).</li>
 * </ul>
 * Breaking a weed already removes it.
 */
public final class WeedHarvest {

	private static final ResourceLocation WEEDS_ID = new ResourceLocation("immersive_weathering", "weeds");
	private static Block weedsCache;

	private WeedHarvest() {}

	/** The weeds block, or null without Immersive Weathering. */
	public static Block weeds() {
		Block weeds = weedsCache;
		if (weeds == null) {
			weeds = ForgeRegistries.BLOCKS.getValue(WEEDS_ID);
			if (weeds == null || weeds == Blocks.AIR) weeds = Blocks.AIR;
			weedsCache = weeds;
		}
		return weeds == Blocks.AIR ? null : weeds;
	}

	public static boolean isWeeds(BlockState state) {
		Block weeds = weeds();
		return weeds != null && state.is(weeds);
	}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() != InteractionHand.MAIN_HAND) return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		if (!isWeeds(state)) return;
		Player player = event.getEntity();
		ItemStack held = event.getItemStack();
		if (!held.isEmpty() && !held.canPerformAction(ToolActions.HOE_DIG)) return;
		if (!level.isClientSide) {
			Block.dropResources(state, level, pos, null, player, held);
			level.destroyBlock(pos, false, player);
		}
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
	}

	/**
	 * A weed set back to age 0 from a higher age is a replant after a harvest: the weed goes instead (the harvest has
	 * already dropped its loot). Growth only raises the age, so nothing else lowers it.
	 */
	public static void afterPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		if (isMoving || level.isClientSide || !isWeeds(state) || !isWeeds(oldState)) return;
		if (!(state.getBlock() instanceof CropBlock crop)) return;
		if (state.getValue(crop.getAgeProperty()) == 0 && oldState.getValue(crop.getAgeProperty()) > 0) {
			level.removeBlock(pos, false);
		}
	}
}
