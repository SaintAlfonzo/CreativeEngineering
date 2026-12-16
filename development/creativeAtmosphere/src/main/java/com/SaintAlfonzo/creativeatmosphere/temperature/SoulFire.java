// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * Soul flames (plan_cold_sweat.md 2.11, 3.9 CSD-2; rows temperature #16, #36). As sources they pull the surroundings
 * within reach toward warm from both sides ({@link BlockHeat}, value "soul"). Soul fire burns backwards: it never sets
 * anything on fire (never keeps a player burning, CS-70); a player in it takes heat damage as from a warm block
 * (HOT_FLOOR, row temperature #73; fire's damage at half its rate, CS-140), shows a soul fire overlay (client/SoulFireOverlay), and cools {@code soulCoolPerSecond} a second, never
 * below warm ({@link HeatRules#soulCool}). Items that place a soul flame get an "Endothermic" tooltip.
 */
public final class SoulFire {

	private SoulFire() {}

	/** BaseFireBlock#entityInside (SoulFireColdMixin): true cancels vanilla's burning. */
	public static boolean entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (!state.is(Blocks.SOUL_FIRE)) return false;
		try {
			if (!AtmosphereConfig.TEMPERATURE.heat.soulFire.get()) return false;
		} catch (IllegalStateException notLoaded) {
			return false;
		}
		entity.clearFire();
		if (level.isClientSide) return true;
		// heat damage, a warm block (CS-70, row temperature #73): fire resistance and Heat Immunity stop it; fire's
		// damage (1, vanilla fire block) at half its rate, once a second (CS-140)
		if (!entity.fireImmune() && entity.tickCount % 20 == 0) entity.hurt(DamageSource.HOT_FLOOR, 1.0F);
		if (entity instanceof Player player && WorldTemperature.enabled() && entity.tickCount % 20 == 0) {
			double body = BodyTemperature.get(player);
			double next = HeatRules.soulCool(body, AtmosphereConfig.TEMPERATURE.heat.soulCoolPerSecond(), BlockHeat.heat());
			if (next != body) BodyTemperature.set(player, next);
		}
		return true;
	}

	/** "Endothermic" on items that place a soul flame (client). */
	public static void onTooltip(ItemTooltipEvent event) {
		if (!(event.getItemStack().getItem() instanceof BlockItem bi)) return;
		try {
			if (!BlockHeat.soul(bi.getBlock().defaultBlockState())) return;
		} catch (RuntimeException notReady) {
			return;
		}
		List<Component> lines = event.getToolTip();
		lines.add(Math.min(1, lines.size()), Component.translatable("tooltip.creativeatmosphere.endothermic")
				.withStyle(ChatFormatting.AQUA));
	}
}
