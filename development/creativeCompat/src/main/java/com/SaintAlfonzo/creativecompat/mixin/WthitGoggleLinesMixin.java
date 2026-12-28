// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.SaintAlfonzo.creativecompat.compat.GoggleLines;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.gui.hud.ComponentHandler;
import mcp.mobius.waila.gui.hud.Tooltip;

/** WTHIT leaves engineering lines out while the player wears no goggles ({@link GoggleLines}). */
@Mixin(value = ComponentHandler.class, remap = false)
public abstract class WthitGoggleLinesMixin {

	@Redirect(method = "handleBlock", at = @At(value = "INVOKE",
			target = "Lmcp/mobius/waila/api/IBlockComponentProvider;appendBody(Lmcp/mobius/waila/api/ITooltip;Lmcp/mobius/waila/api/IBlockAccessor;Lmcp/mobius/waila/api/IPluginConfig;)V"),
			require = 1, remap = false)
	private static void creativeengineering$goggles(IBlockComponentProvider provider, ITooltip tooltip, IBlockAccessor accessor,
			IPluginConfig config) {
		if (tooltip instanceof Tooltip own && GoggleLines.hidden(own.origin, provider, accessor.getBlock())) return;
		provider.appendBody(tooltip, accessor, config);
	}
}
