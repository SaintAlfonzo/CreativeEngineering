// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.cauldron;

import java.util.Map;

import com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock.Content;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * What a held item does on a copper cauldron, as on vanilla's: a full bucket replaces the content, an empty one takes three
 * levels, a bottle one; dyed leather, banners and shulker boxes wash for one level of water. The items that wash are
 * the ones vanilla's water cauldron has with its own three washing interactions.
 */
final class CopperCauldronInteractions {
	static final Map<Item, CauldronInteraction> MAP = CauldronInteraction.newInteractionMap();

	static {
		MAP.put(Items.WATER_BUCKET, pour(Content.WATER, SoundEvents.BUCKET_EMPTY));
		MAP.put(Items.LAVA_BUCKET, pour(Content.LAVA, SoundEvents.BUCKET_EMPTY_LAVA));
		MAP.put(Items.POWDER_SNOW_BUCKET, pour(Content.POWDER_SNOW, SoundEvents.BUCKET_EMPTY_POWDER_SNOW));
		MAP.put(Items.BUCKET, CopperCauldronInteractions::scoop);
		MAP.put(Items.GLASS_BOTTLE, CopperCauldronInteractions::bottle);
		MAP.put(Items.POTION, CopperCauldronInteractions::waterBottle);
	}

	private CopperCauldronInteractions() {
	}

	private static CauldronInteraction pour(Content content, SoundEvent sound) {
		return (state, level, pos, player, hand, stack) -> {
			if (!level.isClientSide) {
				swap(player, hand, stack, new ItemStack(Items.BUCKET));
				player.awardStat(Stats.FILL_CAULDRON);
				change(level, pos, CopperCauldronBlock.with(state, content, CopperCauldronBlock.FULL), sound, GameEvent.FLUID_PLACE);
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		};
	}

	private static InteractionResult scoop(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
		if (state.getValue(CopperCauldronBlock.LEVEL) < CopperCauldronBlock.FULL) return InteractionResult.PASS;
		if (!level.isClientSide) {
			Content content = state.getValue(CopperCauldronBlock.CONTENT);
			Item bucket = switch (content) {
				case WATER -> Items.WATER_BUCKET;
				case LAVA -> Items.LAVA_BUCKET;
				case POWDER_SNOW -> Items.POWDER_SNOW_BUCKET;
			};
			SoundEvent sound = switch (content) {
				case WATER -> SoundEvents.BUCKET_FILL;
				case LAVA -> SoundEvents.BUCKET_FILL_LAVA;
				case POWDER_SNOW -> SoundEvents.BUCKET_FILL_POWDER_SNOW;
			};
			swap(player, hand, stack, new ItemStack(bucket));
			player.awardStat(Stats.USE_CAULDRON);
			change(level, pos, CopperCauldronBlock.with(state, content, 0), sound, GameEvent.FLUID_PICKUP);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private static InteractionResult bottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
		if (!CopperCauldronBlock.holds(state, Content.WATER)) return InteractionResult.PASS;
		if (!level.isClientSide) {
			swap(player, hand, stack, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER));
			player.awardStat(Stats.USE_CAULDRON);
			change(level, pos, oneLess(state), SoundEvents.BOTTLE_FILL, GameEvent.FLUID_PICKUP);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private static InteractionResult waterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
		if (PotionUtils.getPotion(stack) != Potions.WATER || !CopperCauldronBlock.takes(state, Content.WATER)) return InteractionResult.PASS;
		if (!level.isClientSide) {
			swap(player, hand, stack, new ItemStack(Items.GLASS_BOTTLE));
			player.awardStat(Stats.USE_CAULDRON);
			change(level, pos, CopperCauldronBlock.with(state, Content.WATER, state.getValue(CopperCauldronBlock.LEVEL) + 1),
					SoundEvents.BOTTLE_EMPTY, GameEvent.FLUID_PLACE);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/** Not in the map: vanilla's one is filled after this block is made, and other mods add to it. */
	static InteractionResult wash(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
		if (!CopperCauldronBlock.holds(state, Content.WATER)) return InteractionResult.PASS;
		CauldronInteraction vanilla = CauldronInteraction.WATER.get(stack.getItem());
		if (vanilla == CauldronInteraction.DYED_ITEM) {
			DyeableLeatherItem item = (DyeableLeatherItem) stack.getItem();
			if (!item.hasCustomColor(stack)) return InteractionResult.PASS;
			if (!level.isClientSide) {
				item.clearColor(stack);
				player.awardStat(Stats.CLEAN_ARMOR);
			}
		} else if (vanilla == CauldronInteraction.BANNER) {
			if (BannerBlockEntity.getPatternCount(stack) <= 0) return InteractionResult.PASS;
			if (!level.isClientSide) {
				ItemStack clean = stack.copy();
				clean.setCount(1);
				BannerBlockEntity.removeLastPattern(clean);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, clean, false));
				player.awardStat(Stats.CLEAN_BANNER);
			}
		} else if (vanilla == CauldronInteraction.SHULKER_BOX) {
			if (stack.is(Blocks.SHULKER_BOX.asItem())) return InteractionResult.PASS;
			if (!level.isClientSide) {
				ItemStack clean = new ItemStack(Blocks.SHULKER_BOX);
				if (stack.getTag() != null) clean.setTag(stack.getTag().copy());
				player.setItemInHand(hand, clean);
				player.awardStat(Stats.CLEAN_SHULKER_BOX);
			}
		} else {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide) CopperCauldronBlock.step(state, level, pos, Content.WATER, -1);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private static BlockState oneLess(BlockState state) {
		return CopperCauldronBlock.with(state, state.getValue(CopperCauldronBlock.CONTENT), state.getValue(CopperCauldronBlock.LEVEL) - 1);
	}

	private static void swap(Player player, InteractionHand hand, ItemStack used, ItemStack result) {
		Item item = used.getItem();
		player.setItemInHand(hand, ItemUtils.createFilledResult(used, player, result));
		player.awardStat(Stats.ITEM_USED.get(item));
	}

	private static void change(Level level, BlockPos pos, BlockState next, SoundEvent sound, GameEvent event) {
		level.setBlockAndUpdate(pos, next);
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(null, event, pos);
	}
}
