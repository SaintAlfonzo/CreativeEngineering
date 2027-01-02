// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import com.SaintAlfonzo.creativeloot.CreativeLoot;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** How to use an unread map, and where much treasure lies for one to buried treasure (STP-229), in the tooltip color for that (green, tooltips.md role {@code hint}). */
@Mod.EventBusSubscriber(modid = CreativeLoot.MOD_ID, value = Dist.CLIENT)
public final class UnreadMapTooltip {

	private UnreadMapTooltip() {}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		if (!UnreadMap.isUnread(event.getItemStack())) return;
		event.getToolTip().add(Component.translatable("tooltip.creativeloot.unread_map").withStyle(ChatFormatting.GREEN));
		if (UnreadMap.isTreasure(event.getItemStack().getTagElement(UnreadMap.TAG)))
			event.getToolTip().add(Component.translatable("tooltip.creativeloot.warm_treasure").withStyle(ChatFormatting.GREEN));
	}
}
