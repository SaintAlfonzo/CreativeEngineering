// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import mcp.mobius.waila.api.component.PairComponent;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

/** WTHIT lines of electrified rows and pylons: voltage and circuit of the looked-at block, conductivity and longest row ({@link RowSync}). */
public final class WthitRows implements IWailaClientPlugin, IBlockComponentProvider {

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Block.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		// the looked-at block's own part: an open door splits a row into live and cut sides (R102)
		RowSync.Spot seen = RowSync.at(accessor.getPosition());
		if (seen == null) return;
		Row row = seen.row();
		boolean live = seen.part() == RowRules.Part.LIVE;
		line(tooltip, "electrified", Component.translatable("creativeengineering.wthit.tier." + row.tier()));
		line(tooltip, "voltage", Component.literal(Integer.toString(live ? row.tier() : 0)));
		line(tooltip, "circuit", Component.translatable("creativeengineering.wthit.circuit." + seen.part().name().toLowerCase(java.util.Locale.ROOT)));
		if (row.pylon()) return;
		line(tooltip, "conductivity", Component.literal(Double.toString(ElectrifiedConfig.conductivity(row.metal()))));
		line(tooltip, "max_length", Component.translatable("creativeengineering.wthit.blocks", ElectrifiedConfig.maxLength(row.metal())));
	}

	private static void line(ITooltip tooltip, String key, Component value) {
		tooltip.addLine(new PairComponent(Component.translatable(CreativeEngineering.MODID + ".wthit." + key), value));
	}
}
