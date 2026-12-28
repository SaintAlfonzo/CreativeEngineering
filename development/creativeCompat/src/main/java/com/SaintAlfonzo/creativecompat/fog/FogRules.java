// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.fog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The [fog] section's arithmetic (no game classes; tools/compat_rules_test FogRulesTest). */
public final class FogRules {

	/** Where fog starts and where it hides everything, blocks from the camera. */
	public record Span(float start, float end) {}

	private FogRules() {}

	/** True for {@code namespace:path=RRGGBB}. */
	public static boolean isColor(Object entry) {
		return entry instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_./-]+=[0-9A-Fa-f]{6}");
	}

	/** Biome id -> color; a malformed line is left out, the last line of a biome counts. */
	public static Map<String, Integer> colors(List<? extends String> lines) {
		Map<String, Integer> out = new HashMap<>();
		for (String line : lines) {
			if (!isColor(line)) continue;
			int eq = line.indexOf('=');
			out.put(line.substring(0, eq), Integer.parseInt(line.substring(eq + 1), 16));
		}
		return out;
	}

	/**
	 * The fog of the Nether. Where nothing is drawn past the render distance the fog has to be full there, and it then
	 * starts no later than halfway.
	 */
	public static Span span(int start, int end, float renderDistance, boolean farTerrain) {
		float full = Math.max(end, 1);
		if (!farTerrain && full > renderDistance) full = renderDistance;
		float from = Math.min(start, full >= end ? full - 1 : full / 2);
		return new Span(Math.max(from, 0), full);
	}

	/** Vanilla's thick fog, which the Nether has: full at half the render distance, at most at 96 blocks. */
	public static float vanillaEnd(float renderDistance) {
		return Math.min(renderDistance, 192.0F) * 0.5F;
	}

	/** Another mod has pulled the fog in closer than vanilla: it stays. */
	public static boolean keepsOther(float nowEnd, float renderDistance, float ourEnd) {
		return nowEnd < ourEnd && Math.abs(nowEnd - vanillaEnd(renderDistance)) > 0.5F;
	}
}
