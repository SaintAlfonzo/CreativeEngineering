// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.client.TempGauge;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * WTHIT: the wall Thermometer's reading (row temperature #150, CA-Q13): level and number of the surroundings where the
 * player stands, the same number as the gauge beside the hotbar and in its unit and mode.
 */
public final class WthitThermometer implements IWailaClientPlugin, IBlockComponentProvider {

	private static final ResourceLocation LINE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "thermometer");

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, ThermometerBlock.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		if (!WorldTemperature.enabled() || !TempClientState.known) return;
		TempScale.Level at = TempClientState.worldLevel();
		Component level = Component.translatable("creativeatmosphere.temperature.level." + at.id())
				.withStyle(s -> s.withColor(TempColors.rgb(at)));
		tooltip.setLine(LINE, Component.translatable("creativeatmosphere.wthit.thermometer",
				Component.translatable("creativeatmosphere.wthit.block_heat.value", level, TempGauge.number())));
	}
}
