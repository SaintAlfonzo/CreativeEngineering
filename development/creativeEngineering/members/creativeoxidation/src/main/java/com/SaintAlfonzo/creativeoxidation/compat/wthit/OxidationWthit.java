// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.compat.wthit;

import com.SaintAlfonzo.creativeoxidation.CreativeOxidation;
import com.SaintAlfonzo.creativeoxidation.OxidationItemData.StoredState;
import com.SaintAlfonzo.creativeoxidation.OxidationProperties;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import mcp.mobius.waila.api.component.PairComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * WTHIT plugin (R14): "Oxidation: Waxed Weathered" on a staged or waxed target block, no line on a plain one. Client
 * only: the stage and wax are block state properties. Loaded by WTHIT only (waila_plugins.json).
 */
public final class OxidationWthit implements IWailaClientPlugin, IBlockComponentProvider {
	private static final ResourceLocation LINE = new ResourceLocation(CreativeOxidation.MOD_ID, "stage");

	@Override
	public void register(IClientRegistrar registrar) {
		registrar.body(this, Block.class);
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		BlockState state = accessor.getBlockState();
		if (!OxidationProperties.isOxidizable(state)) return;
		String key = lineKey(new StoredState(state.getValue(OxidationProperties.STAGE), state.getValue(OxidationProperties.WAXED)));
		if (key != null) {
			tooltip.setLine(LINE, new PairComponent(Component.translatable("creativeoxidation.wthit.label"), Component.translatable(key)));
		}
	}

	/** Lang key of the shown state ("Waxed Weathered"), or null for a plain block (no line). */
	public static String lineKey(StoredState state) {
		if (state.isPlain()) return null;
		return "creativeoxidation.wthit.state." + (state.waxed() ? "waxed." : "") + state.stage().getSerializedName();
	}
}
