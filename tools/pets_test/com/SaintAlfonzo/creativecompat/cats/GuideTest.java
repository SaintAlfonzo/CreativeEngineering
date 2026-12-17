// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;

/** Headless checks of the Cat Care Guide's pages (mod-integration #6, D19), run by tools/test_pets.sh. */
public class GuideTest {

	/** A book page: 114 pixels wide, 14 lines. */
	private static final int WIDTH = 114;
	private static final int LINES = 14;

	private static int fails, checks;

	private static void check(String what, boolean ok) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	/** Width of a character in the default font, the gap after it included. */
	private static int width(char c) {
		if ("!',.:;i|".indexOf(c) >= 0) return 2;
		if ("`l".indexOf(c) >= 0) return 3;
		if (" \"()*I[]t{}".indexOf(c) >= 0) return 4;
		if ("<>fk".indexOf(c) >= 0) return 5;
		if ("@~".indexOf(c) >= 0) return 7;
		return 6;
	}

	private static int width(String text, boolean bold) {
		int width = 0;
		for (char c : text.toCharArray()) width += width(c) + (bold ? 1 : 0);
		return width;
	}

	private static int lines(String text, boolean bold) {
		int lines = 0;
		for (String paragraph : text.split("\n", -1)) {
			lines++;
			String line = "";
			for (String word : paragraph.split(" ")) {
				String longer = line.isEmpty() ? word : line + " " + word;
				if (width(longer, bold) > WIDTH) {
					lines++;
					line = word;
				} else {
					line = longer;
				}
			}
		}
		return lines;
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		JsonObject lang;
		try (Reader reader = Files.newBufferedReader(Path.of(
				"development/creativeCompat/src/main/resources/assets/creativecompat/lang/en_us.json"))) {
			lang = JsonParser.parseReader(reader).getAsJsonObject();
		}
		int pages = CatGuide.PAGES.size();
		check("12 to 16 pages: " + pages, pages >= 12 && pages <= 16);
		CompoundTag book = CatGuide.content();
		check("the book holds them all", book.getList("pages", Tag.TAG_STRING).size() == pages && book.getBoolean("resolved"));
		for (String page : CatGuide.PAGES) {
			String key = CatGuide.KEY + page;
			if (!lang.has(key) || !lang.has(key + ".title")) {
				check(page + " has a title and a text", false);
				continue;
			}
			String title = lang.get(key + ".title").getAsString();
			String text = lang.get(key).getAsString();
			int lines = lines(title, true) + 1 + lines(text, false);
			check(page + " fits: " + lines + " lines", lines <= LINES && lines(title, true) == 1);
			check(page + " names nothing the pack lacks",
					!(title + text).toLowerCase().matches("(?s).*(ancient|cat collar|cat bed|command|backup|config).*"));
		}
		long keys = lang.keySet().stream().filter(key -> key.startsWith(CatGuide.KEY)).count();
		check("no text without a page", keys == 2L * pages);
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
