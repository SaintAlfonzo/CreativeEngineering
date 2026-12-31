// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What {@link DhStoredTerrain} decides (no Distant Horizons or game classes; tools/compat_rules_test StoredTerrainRulesTest). */
public final class StoredTerrainRules {

	/** How far from 0, 0 a dimension's stored terrain is sent, in chunks; 0: within the bounds of DistantHorizons.toml. */
	public record Area(int chunks) {}

	public enum Answer {
		/** Read the section and send it, or say that it is not stored. */
		SEND,
		/** Ask again for its four parts: only full detail is sent. */
		SPLIT,
		/** Too far from where the server sees the player; the game asks again, or drops it once it agrees. */
		TOO_FAR,
		/** Never sent from here; the game leaves it alone for a while. */
		REJECT
	}

	/** Detail level of a section of 64 x 64 blocks, one column of data per block. */
	private static final int FULL_DETAIL = 6;

	private StoredTerrainRules() {}

	/** True for {@code namespace:path} and {@code namespace:path=chunks}. */
	public static boolean isArea(Object entry) {
		return entry instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_./-]+(=[1-9][0-9]{0,3})?");
	}

	/** Dimension id -> area; a malformed line is left out, the last line of a dimension counts. */
	public static Map<String, Area> areas(List<? extends String> lines) {
		Map<String, Area> out = new HashMap<>();
		for (String line : lines) {
			if (!isArea(line)) continue;
			int eq = line.indexOf('=');
			if (eq < 0) out.put(line, new Area(0));
			else out.put(line.substring(0, eq), new Area(Integer.parseInt(line.substring(eq + 1))));
		}
		return out;
	}

	/**
	 * @param distance chunks from the player to the section
	 * @param maxDistance the server's {@code maxGenerationRequestDistance}
	 * @param inArea whether any of the section lies in the dimension's {@link Area}
	 */
	public static Answer answer(int detailLevel, int distance, int maxDistance, boolean inArea) {
		if (!inArea) return Answer.REJECT;
		if (distance > maxDistance) return Answer.TOO_FAR;
		return detailLevel > FULL_DETAIL ? Answer.SPLIT : Answer.SEND;
	}
}
