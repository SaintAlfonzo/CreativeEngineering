// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.client;

import com.SaintAlfonzo.creativeoxidation.OxidationConfig;
import com.SaintAlfonzo.creativeoxidation.OxidationItemData;
import com.SaintAlfonzo.creativeoxidation.OxidationItemData.StoredState;
import com.SaintAlfonzo.creativeoxidation.OxidationStage;
import com.ordana.immersive_weathering.blocks.rustable.Rustable;
import cy.jdkdigital.everythingcopper.common.item.ICopperItem;
import cy.jdkdigital.everythingcopper.util.WeatheringUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.ModList;

/**
 * "Oxidizes" on every copper item that still ages and "Rusts" on iron that does (R57, tooltips #28). Nothing on waxed,
 * fully oxidized or fully rusted ones. Copper: the target blocks ([oxidation] on), vanilla copper and what other mods
 * added to its aging list, Everything Copper's blocks and gear. Iron: Immersive Weathering's rusting blocks.
 */
final class OxidationTooltip {
	private static final boolean RUST = ModList.get().isLoaded("immersive_weathering");
	private static final boolean EVERYTHING_COPPER = ModList.get().isLoaded("everythingcopper");

	private OxidationTooltip() {
	}

	static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty()) return;
		String key = oxidizes(stack) ? "creativeoxidation.tooltip.oxidizes" : rusts(stack) ? "creativeoxidation.tooltip.rusts" : null;
		if (key != null) event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
	}

	private static boolean oxidizes(ItemStack stack) {
		if (OxidationItemData.isTargetItem(stack)) {
			if (!OxidationConfig.enabled() || OxidationConfig.speedFactor() <= 0) return false;
			StoredState state = OxidationItemData.read(stack).orElse(new StoredState(OxidationStage.UNAFFECTED, false));
			return !state.waxed() && state.stage() != OxidationStage.OXIDIZED;
		}
		if (EVERYTHING_COPPER && Copper.gearAges(stack)) return true;
		if (!(stack.getItem() instanceof BlockItem item)) return false;
		Block block = item.getBlock();
		return WeatheringCopper.getNext(block).isPresent()
				|| block instanceof WeatheringCopper copper && copper.getAge() != WeatheringCopper.WeatherState.OXIDIZED
				|| EVERYTHING_COPPER && Copper.blockAges(block);
	}

	private static boolean rusts(ItemStack stack) {
		return RUST && stack.getItem() instanceof BlockItem item && Iron.ages(item.getBlock());
	}

	/** Everything Copper's types, loaded only with the mod. */
	private static final class Copper {
		static boolean gearAges(ItemStack stack) {
			return stack.getItem() instanceof ICopperItem && ICopperItem.canAge(stack);
		}

		static boolean blockAges(Block block) {
			return WeatheringUtils.NEXT_BY_BLOCK != null && WeatheringUtils.NEXT_BY_BLOCK.get().containsKey(block);
		}
	}

	/** Immersive Weathering's types, loaded only with the mod. */
	private static final class Iron {
		static boolean ages(Block block) {
			return Rustable.getIncreasedRustBlock(block).isPresent();
		}
	}
}
