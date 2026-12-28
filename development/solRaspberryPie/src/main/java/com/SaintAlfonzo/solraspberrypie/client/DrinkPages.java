// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.client;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The page plan of the Liquid Diet Log: the overview, then the drinks had (latest first), then the drinks not had yet.
 * No game classes, for the headless test.
 */
public final class DrinkPages {
	/** One grid page: {@code items} from {@code from}; {@code tasted} says which list. */
	public record Grid<T>(boolean tasted, List<T> items) {}

	/** The grid pages after the overview. A list with nothing in it has no page. */
	public static <T> List<Grid<T>> grids(List<T> tasted, List<T> missing, int perPage) {
		List<Grid<T>> out = new ArrayList<>();
		for (int i = 0; i < tasted.size(); i += perPage) out.add(new Grid<>(true, tasted.subList(i, Math.min(tasted.size(), i + perPage))));
		for (int i = 0; i < missing.size(); i += perPage) out.add(new Grid<>(false, missing.subList(i, Math.min(missing.size(), i + perPage))));
		return out;
	}

	/** The entries of {@code all} that are not in {@code tasted}, in their order. */
	public static <T> List<T> missing(List<T> all, List<T> tasted) {
		Set<T> left = new LinkedHashSet<>(all);
		tasted.forEach(left::remove);
		return new ArrayList<>(left);
	}

	/** Drink types come from item tags of any mod named like {@code food_family/drink/tea} or {@code food_family/alcohol/wine}. */
	private static final Pattern TYPE_TAG = Pattern.compile("food_family/(?:drink|alcohol)/([a-z0-9_]+)");

	/** The drink type an item tag path stands for, or null. */
	public static String type(String tagPath) {
		Matcher m = TYPE_TAG.matcher(tagPath);
		return m.matches() ? m.group(1) : null;
	}

	/** A type's name when the language file has none: {@code iced_tea} is "Iced tea". */
	public static String plainName(String type) {
		String s = type.replace('_', ' ');
		return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
	}

	private DrinkPages() {}
}
