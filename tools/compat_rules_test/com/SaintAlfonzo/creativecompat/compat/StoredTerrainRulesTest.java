// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativecompat.Checks;
import com.SaintAlfonzo.creativecompat.compat.StoredTerrainRules.Answer;
import com.SaintAlfonzo.creativecompat.compat.StoredTerrainRules.Area;

/** Distant terrain a server sends from its store: the dimension list, the answers and what the game remembers of them. */
public final class StoredTerrainRulesTest {

	private StoredTerrainRulesTest() {}

	public static void run() {
		Checks.eq("areas", StoredTerrainRules.areas(List.of("minecraft:the_end=96", "bad", "minecraft:overworld", "a:b=0", "a:b=")),
				Map.of("minecraft:the_end", new Area(96), "minecraft:overworld", new Area(0)));
		Checks.eq("the last line of a dimension counts", StoredTerrainRules.areas(List.of("a:b=5", "a:b=7")), Map.of("a:b", new Area(7)));
		Checks.eq("no line, no area", StoredTerrainRules.areas(List.of()), Map.of());

		Checks.eq("a full detail section", StoredTerrainRules.answer(6, 20, 256, true), Answer.SEND);
		Checks.eq("a larger section is split", StoredTerrainRules.answer(7, 20, 256, true), Answer.SPLIT);
		Checks.eq("at the server's distance", StoredTerrainRules.answer(6, 256, 256, true), Answer.SEND);
		Checks.eq("past it", StoredTerrainRules.answer(6, 257, 256, true), Answer.TOO_FAR);
		Checks.eq("outside of the area, near or far, never asked again", List.of(StoredTerrainRules.answer(6, 20, 256, false),
				StoredTerrainRules.answer(9, 20, 256, false), StoredTerrainRules.answer(6, 900, 256, false)), List.of(Answer.REJECT, Answer.REJECT, Answer.REJECT));

		AnsweredSections sections = new AnsweredSections();
		sections.add("minecraft:the_end", 5, 1000);
		Checks.eq("not asked again for ten minutes", sections.has("minecraft:the_end", 5, 1000 + AnsweredSections.KEEP_MS - 1), true);
		Checks.eq("asked after them", sections.has("minecraft:the_end", 5, 1000 + AnsweredSections.KEEP_MS), false);
		Checks.eq("another section, another dimension", List.of(sections.has("minecraft:the_end", 6, 1000), sections.has("minecraft:overworld", 5, 1000)),
				List.of(false, false));
		for (int i = 0; i < 5000; i++) sections.add("a:b", i, 2000 + AnsweredSections.KEEP_MS);
		Checks.eq("old entries are dropped", sections.has("minecraft:the_end", 5, 0), false);
		Checks.eq("new ones stay", sections.size(), 5000);
		sections.clear();
		Checks.eq("cleared", sections.size(), 0);

		Checks.eq("the Nether is hidden, with Distant Horizons' prefix too", List.of(DhDimensions.hidden("minecraft:the_nether"),
				DhDimensions.hidden("885635313_key@minecraft:the_nether"), DhDimensions.hidden("minecraft:the_end"), DhDimensions.hidden("minecraft:overworld")),
				List.of(true, true, false, false));
	}
}
