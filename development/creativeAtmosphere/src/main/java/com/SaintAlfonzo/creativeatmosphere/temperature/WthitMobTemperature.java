// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.SaintAlfonzo.creativeatmosphere.temperature.client.MobTempInfo;

import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * WTHIT: a mob's temperature level while it is not comfortable (CA-3, row wthit #22), asked from the server by
 * {@link MobTempInfo}. Mobs without a temperature (the immune ones) show nothing; without a Thermometer no
 * mob does ({@link TempClientConfig#wthitReads}).
 */
public final class WthitMobTemperature implements IWailaClientPlugin, IEntityComponentProvider {

	private static final ResourceLocation LINE = new ResourceLocation(CreativeAtmosphere.MOD_ID, "mob_temperature");

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Mob.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
		if (!WorldTemperature.enabled() || !TempClientConfig.wthitReads()) return;
		TempSync.MobInfo info = MobTempInfo.info(accessor.getEntity());
		if (info == null || info.at() == TempScale.Level.COMFORTABLE) return;
		Component level = Component.translatable("creativeatmosphere.temperature.level." + info.at().id())
				.withStyle(s -> s.withColor(TempColors.rgb(info.at())));
		tooltip.setLine(LINE, Component.translatable("creativeatmosphere.wthit.mob_temperature", level));
	}
}
