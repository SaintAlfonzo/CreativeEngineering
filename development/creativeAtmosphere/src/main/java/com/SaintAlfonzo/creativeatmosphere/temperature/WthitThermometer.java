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

/**
 * WTHIT: the wall Thermometer's reading (rows temperature #150, #168; CA-38): level and number of the temperature where
 * it hangs ({@link ThermometerBlockEntity}), in the hotbar gauge's unit and mode.
 */
public final class WthitThermometer implements IWailaClientPlugin, IBlockComponentProvider {

	private static final ResourceLocation LINE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "thermometer");

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, ThermometerBlock.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof ThermometerBlockEntity be)) return;
		Component value = ThermometerLabel.value(be.temp());
		if (value != null) tooltip.setLine(LINE, Component.translatable("creativeatmosphere.wthit.thermometer", value));
	}
}
