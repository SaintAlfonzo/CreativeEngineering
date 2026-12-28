// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fml.ModList;

/**
 * Dye and soap on a placed block (feature_writeup/dyeing.md 3), in place of the two color changes Supplementaries makes
 * (mixins {@code SupplementariesDyeBlocksMixin}, {@code SupplementariesSoapUndyedMixin}): what a block becomes is
 * {@link ColorFamilies}, who may do it {@link BlockOwners}, the change itself {@link BlockSwap}. The client only answers
 * whether something would happen; the server makes the change and uses up one item, and only when a block changed.
 */
public final class WorldDye {

	private WorldDye() {}

	/** A click with a dye. */
	public static InteractionResult dye(Level level, Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		DyeColor color = DyeColor.getColor(stack);
		Block to = color == null ? null : ColorFamilies.dyed(state.getBlock(), color);
		if (to != null && change(level, player, hand, stack, pos, state, to, SoundEvents.DYE_USE)) {
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		// Tinted Campfires answers the same click after this one: it drops the food and takes a dye of the same color too
		boolean fire = state.getBlock() instanceof CampfireBlock && ModList.get().isLoaded("tintedcampfires");
		return fire ? InteractionResult.FAIL : InteractionResult.PASS;
	}

	/**
	 * One use of the held item turns the block at {@code pos} into {@code to}. False, and nothing used, when the player
	 * may not or the block cannot; on the client true when it looks possible.
	 */
	public static boolean change(Level level, Player player, InteractionHand hand, ItemStack stack, BlockPos pos, BlockState state,
			Block to, SoundEvent sound) {
		if (!BlockOwners.mayEdit(level, player, hand, pos, state)) return false;
		if (level.isClientSide) return BlockSwap.fits(level, pos, state, to);
		if (!BlockSwap.swap(level, pos, state, to)) return false;
		if (player instanceof ServerPlayer server) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(server, pos, stack);
		if (stack.isDamageableItem()) stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
		else if (!player.getAbilities().instabuild) stack.shrink(1);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		level.playSound(null, pos, sound, SoundSource.PLAYERS, 1.0F, 1.0F);
		return true;
	}

	/** Soap's color step: the dye off the block at {@code pos}. The caller uses the soap up. */
	public static boolean wash(Level level, BlockPos pos, BlockState state) {
		Block to = ColorFamilies.washed(state.getBlock());
		if (to == null) return false;
		String key = BlocksColorAPI.getKey(state.getBlock());
		if (key != null && CommonConfigs.Functional.SOAP_DYE_CLEAN_BLACKLIST.get().contains(key)) return false;
		return level.isClientSide ? BlockSwap.fits(level, pos, state, to) : BlockSwap.swap(level, pos, state, to);
	}

	/** Soap's last step, before wax and patina: colors kept in a block entity, then moss, rust, dirt and sand. */
	public static boolean clean(Level level, BlockPos pos, BlockState state) {
		if (state.is(ColorFamilies.NO_SOAP_WASH)) return false;
		if (SoapAdapters.wash(level, pos, state)) return true;
		Block to = UncleanBlocks.soaped(state.getBlock());
		return to != null && (level.isClientSide ? BlockSwap.fits(level, pos, state, to) : BlockSwap.swap(level, pos, state, to));
	}
}
