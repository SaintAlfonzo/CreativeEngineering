// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;
import java.util.regex.Pattern;

import com.SaintAlfonzo.creativecommon.util.Globs;
import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.simibubi.create.content.equipment.goggles.GogglesItem;

import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.plugin.extra.provider.DataProvider;
import mcp.mobius.waila.registry.PluginAware;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

/**
 * WTHIT's engineering lines ask for Create's goggles ([wthit] goggleLines, goggleBars, goggleMods;
 * {@code mixin.WthitGoggleLinesMixin}): whole plugins, and WTHIT's own energy, fluid and progress bars on the blocks of
 * engineering mods. Anything Create takes for goggles counts, helmets and the Curios slot included.
 */
public final class GoggleLines {

	private static List<? extends String> readFrom;
	private static List<Pattern> mods = List.of();

	private GoggleLines() {}

	/** True when this provider writes nothing for the looked-at block now. */
	public static boolean hidden(PluginAware<?> origin, IBlockComponentProvider provider, Block block) {
		if (origin == null || !CompatConfig.SPEC.isLoaded()) return false;
		CompatConfig.Wthit config = CompatConfig.WTHIT;
		String bar = provider instanceof DataProvider<?, ?> ? bar(provider) : null;
		boolean engineering = GoggleRules.needsGoggles(origin.plugin().getPluginId().toString(), bar, Registry.BLOCK.getKey(block).getNamespace(),
				config.goggleLines.get(), config.goggleBars.get(), mods(config.goggleMods.get()));
		if (!engineering) return false;
		Player player = Minecraft.getInstance().player;
		return player != null && !GogglesItem.isWearingGoggles(player);
	}

	private static String bar(IBlockComponentProvider provider) {
		for (var entry : DataProvider.INSTANCES.entrySet()) {
			if (entry.getValue() == provider) return entry.getKey().getPath();
		}
		return null;
	}

	private static List<Pattern> mods(List<? extends String> lines) {
		if (lines != readFrom) {
			mods = lines.stream().map(Globs::glob).toList();
			readFrom = lines;
		}
		return mods;
	}
}
