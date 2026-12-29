// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

/**
 * WTHIT: a "Heat" line on heat and cold source blocks (plan_cold_sweat.md 2.11; row temperature #15): the block's own
 * heat value as level and number ("Heat: Hot (83)"), soul flames as "Endothermic". Unlit sources show nothing, and
 * without a Thermometer no block does ({@link TempClientConfig#wthitReads}). Client only; reads the local copy of
 * [temperature.sources] (common config). The keg's own line is Brewin' and Chewin's.
 */
public final class WthitBlockHeat implements IWailaClientPlugin, IBlockComponentProvider {

	private static final ResourceLocation LINE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "block_heat");

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Block.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		if (!WorldTemperature.enabled() || !TempClientConfig.wthitReads()) return;
		HeatParams h = BlockHeat.heat();
		double t = BlockHeat.sourceTemp(accessor.getBlockState(), h);
		if (Double.isNaN(t)) return;
		TempParams p = WorldTemperature.params();
		TempScale.Level at = TempScale.levelOf(t, p);
		Component level = Component.translatable("creativeatmosphere.temperature.level." + at.id())
				.withStyle(s -> s.withColor(TempColors.rgb(at)));
		Component value = BlockHeat.soul(accessor.getBlockState())
				? Component.translatable("creativeatmosphere.wthit.block_heat.soul", level)
				: Component.translatable("creativeatmosphere.wthit.block_heat.value", level, Math.round(t));
		tooltip.setLine(LINE, Component.translatable("creativeatmosphere.wthit.block_heat", value));
	}
}
