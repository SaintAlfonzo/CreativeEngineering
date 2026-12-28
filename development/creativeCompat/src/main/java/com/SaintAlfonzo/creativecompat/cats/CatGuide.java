// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;

/**
 * The pack's own text of Cozy's Cat Care Guide (D19; from mixin/CozyGuidebookMixin): what works here, in place of the
 * mod's 102 pages about ancient fish, collars, cat beds, commands and backups. One page to a subject, a title and a text
 * that fits under it (tools/pets_test GuideTest measures them). Cozy sets the pages anew each time the book is opened,
 * so older books change too.
 */
public final class CatGuide {

	static final String KEY = "guide.creativecompat.cats.";
	static final List<String> PAGES = List.of("taming", "modes", "home", "return", "food", "hunger", "bowl", "bond", "stats",
			"kittens", "classes", "more_classes", "rare", "play", "peace", "reroll");

	private CatGuide() {}

	public static CompoundTag content() {
		CompoundTag book = new CompoundTag();
		book.putString("title", "Cat Care Guide");
		book.putString("author", "Cozy");
		book.putInt("generation", 0);
		book.putBoolean("resolved", true);
		ListTag pages = new ListTag();
		for (String page : PAGES) pages.add(StringTag.valueOf(Component.Serializer.toJson(text(page))));
		book.put("pages", pages);
		return book;
	}

	static Component text(String page) {
		return Component.empty()
				.append(Component.translatable(KEY + page + ".title").withStyle(ChatFormatting.BOLD))
				.append("\n\n")
				.append(Component.translatable(KEY + page));
	}
}
