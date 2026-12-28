// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.delightful.block;

import net.brnbrd.delightful.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * Right-click a placed mini cantaloupe, mini melon or mini pumpkin with a knife: it comes apart into its 4 slices at once,
 * as when broken with the knife (owner, 2026-12-26: no eaten levels). Upstream put down a sliced block of six bites,
 * which gave more than the 4 slices; those already placed still work.
 */
public final class MiniFruitCutting {
	public static final int SLICES = 4;
	private static final TagKey<Item> KNIVES = ItemTags.create(new ResourceLocation("forge", "tools/knives"));

	private MiniFruitCutting() {}

	public static InteractionResult use(Level level, BlockPos pos, Player player, InteractionHand hand, ItemLike slice) {
		ItemStack knife = player.getItemInHand(hand);
		if (!knife.is(KNIVES)) return InteractionResult.PASS;
		if (!level.isClientSide) {
			level.removeBlock(pos, false);
			Util.dropOrGive(new ItemStack(slice, SLICES), level, pos, player);
			level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.PLAYERS, 0.8F, 0.8F);
			knife.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}
}
