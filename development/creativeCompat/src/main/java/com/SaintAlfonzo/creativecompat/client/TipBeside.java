// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.fml.ModList;

/** The text of one thing shown beside the tips of its feature ({@link TipPage}, {@code beside}). */
final class TipBeside {
	private static final int MAX_LINES = 7;	// a longer tooltip would not fit a page

	private TipBeside() {}

	static String text(String ref) {
		int colon = ref.indexOf(':');
		String kind = ref.substring(0, colon);
		ResourceLocation id = new ResourceLocation(ref.substring(colon + 1));
		StringBuilder out = new StringBuilder("$(br)$(o)");
		if (kind.equals("item")) {
			if (!Registry.ITEM.containsKey(id)) return out.append(clean(id.toString())).append("$() (not installed)").toString();
			Item item = Registry.ITEM.get(id);
			ItemStack stack = new ItemStack(item);
			out.append(clean(stack.getHoverName().getString())).append("$()");
			List<Component> lines = stack.getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL);
			String mod = ModList.get().getModContainerById(id.getNamespace())
					.map(c -> c.getModInfo().getDisplayName()).orElse("Minecraft");
			int shown = 0;
			for (int i = 1; i < lines.size() && shown < MAX_LINES; i++) {
				String line = clean(lines.get(i).getString()).trim();
				// the mod's name and the durability are on every item and no tip of the pack
				if (line.isEmpty() || line.equals(mod) || line.startsWith("Durability: ")) continue;
				out.append("$(br)").append(line);
				shown++;
			}
			if (shown == 0) out.append(": no tooltip");
		} else {
			String key = kind + "." + id.getNamespace() + "." + id.getPath();
			String description = key + (kind.equals("effect") ? ".description" : ".desc");
			out.append(clean(I18n.get(key))).append("$()$(br)")
					.append(I18n.exists(description) ? clean(I18n.get(description)) : "no description");
		}
		return out.toString();
	}

	/** Without what Patchouli would read as a command. */
	private static String clean(String text) {
		return text.replace("$(", "(").replace("/$", "/").replaceAll("\u00a7.", "");
	}
}
