// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat;

import com.SaintAlfonzo.solraspberrypie.client.AlcoholShanks.Part;
import com.SaintAlfonzo.solraspberrypie.compat.PackRemoved;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.ScriptableObject;

import java.util.List;
import java.util.Set;

/** Alcohol shanks (tooltips #42), the can's servings row (ui/tooltips #2), removed foods (food-tuning #91). */
public final class FoodTooltipTest {
	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	public static void main(String[] args) {
		// AppleSkin's icon columns: 16 + n * 9 outlines, 52/61 plain, 88/97 rotten, + 18 the faded ones
		check(Part.of(52) == Part.FULL && Part.of(88) == Part.FULL, "whole shank");
		check(Part.of(61) == Part.HALF && Part.of(97) == Part.HALF, "half shank");
		for (int u : new int[] {70, 79, 106, 115}) check(Part.of(u) == Part.NONE, "faded shank " + u);
		for (int u : new int[] {16, 25, 34, 43, 133}) check(Part.of(u) == Part.EMPTY, "outline " + u);

		check(CanShankRow.width(3, 0) == 27, "three shanks");
		check(CanShankRow.width(1, 10) == 9 + 2 + 8, "one shank with AppleSkin's count");
		check(CanShankRow.textAfter(12) == 11, "text width");

		Context cx = Context.enter();
		ScriptableObject scope = cx.initStandardObjects();
		Object list = cx.evaluateString(scope, "var l = ['a:b']; l.push('c:' + 'd', 'a:b'); l", "test", 1, null);
		check(PackRemoved.toIds(list).equals(Set.of("a:b", "c:d")), "a script's array: " + PackRemoved.toIds(list));
		check(PackRemoved.toIds(List.of("a:b")).equals(Set.of("a:b")), "a Java list");
		check(PackRemoved.toIds(null).isEmpty() && PackRemoved.toIds("a:b").isEmpty(), "no list");
		Set<String> removed = Set.of("a:b");
		check(PackRemoved.leftOut("a:b", removed, false), "removed, never eaten: out");
		check(!PackRemoved.leftOut("a:b", removed, true), "removed, eaten before: stays");
		check(!PackRemoved.leftOut("c:d", removed, false), "in play: stays");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
