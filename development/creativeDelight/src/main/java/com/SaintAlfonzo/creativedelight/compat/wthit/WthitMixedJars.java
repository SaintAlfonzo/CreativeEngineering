// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.wthit;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import java.util.LinkedHashMap;
import java.util.Map;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * WTHIT: the jars in a block of mixed mason jars, a line per kind. The block entity is the Vintage Delight member's
 * (looked up by name) and always knows its jars on the client.
 */
public final class WthitMixedJars implements IWailaClientPlugin, IBlockComponentProvider {
	@Override
	public void register(IClientRegistrar registrar) {
		try {
			registrar.body(this, Class.forName("net.ribs.vintagedelight.block.entity.MixedMasonJarBlockEntity"));
		} catch (ClassNotFoundException e) {
			CreativeDelight.LOGGER.warn("[wthit] mixed mason jars: {}", e.toString());
		}
	}

	@Override
	public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
		BlockEntity be = accessor.getBlockEntity();
		if (be == null) return;
		Map<String, Integer> kinds = new LinkedHashMap<>();
		for (Tag jar : be.saveWithoutMetadata().getList("Jars", Tag.TAG_COMPOUND)) {
			ItemStack stack = ItemStack.of((CompoundTag) jar);
			if (!stack.isEmpty()) kinds.merge(stack.getHoverName().getString(), 1, Integer::sum);
		}
		kinds.forEach((name, count) -> tooltip.addLine(Component.literal(count > 1 ? count + " " + name : name)));
	}
}
