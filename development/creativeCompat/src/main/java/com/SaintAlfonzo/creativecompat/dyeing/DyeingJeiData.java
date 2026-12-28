// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Every in-world dye, soap and tool change of this package as pairs, for {@code /dumpworldjei} (Creative
 * Devtools calls {@link #dump} by reflection; tools/jei_world/tab_tools.py turns the pairs into JEI rows). Asked from the
 * same code the clicks use, so the tabs cannot say something else.
 */
public final class DyeingJeiData {

	private DyeingJeiData() {}

	/** {@code dye: [{from, to, color}], soap: [{from, to, how}], tools: [{from, to, tool, state}]}. */
	public static JsonObject dump() {
		JsonArray dye = new JsonArray();
		JsonArray soap = new JsonArray();
		for (Block block : Registry.BLOCK) {
			ColorFamilies.dyes(block).forEach((color, to) -> dye.add(pair(block, to, "color", color.getName())));
			Block washed = ColorFamilies.washed(block);
			String key = BlocksColorAPI.getKey(block);
			boolean listed = key != null && CommonConfigs.Functional.SOAP_DYE_CLEAN_BLACKLIST.get().contains(key);
			if (washed != null && washed != Blocks.AIR && !listed) soap.add(pair(block, washed, "how", "color"));
		}
		JsonArray tools = new JsonArray();
		UncleanBlocks.pairs().forEach((from, p) -> {
			if (!from.defaultBlockState().is(ColorFamilies.NO_SOAP_WASH)) soap.add(pair(from, p.to(), "how", p.state()));
			if (!p.tool().isEmpty()) {
				JsonObject o = pair(from, p.to(), "tool", p.tool());
				o.addProperty("state", p.state());
				tools.add(o);
			}
		});
		JsonObject out = new JsonObject();
		out.add("dye", dye);
		out.add("soap", soap);
		out.add("tools", tools);
		return out;
	}

	private static JsonObject pair(Block from, Block to, String key, String value) {
		JsonObject o = new JsonObject();
		o.addProperty("from", Registry.BLOCK.getKey(from).toString());
		o.addProperty("to", Registry.BLOCK.getKey(to).toString());
		o.addProperty(key, value);
		return o;
	}
}
