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

	/** True for {@code namespace:path=blocks}. */
	public static boolean isDistance(Object entry) {
		return entry instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_./-]+=[0-9]{1,4}");
	}

	/** Biome id -> blocks, read as {@link #colors}. */
	public static Map<String, Integer> distances(List<? extends String> lines) {
		Map<String, Integer> out = new HashMap<>();
		for (String line : lines) {
			if (!isDistance(line)) continue;
			int eq = line.indexOf('=');
			out.put(line.substring(0, eq), Integer.parseInt(line.substring(eq + 1)));
		}
		return out;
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
	 * The fog of the Nether: from {@code start} it thickens up to {@code end}, or up to the render distance if that is
	 * nearer or {@code end} is 0. At least the last quarter fades, so a short render distance does not end in a wall.
	 */
	public static Span span(float start, int end, float renderDistance) {
		float full = end > 0 ? Math.min(renderDistance, end) : renderDistance;
		return new Span(Math.min(start, full * 0.75F), full);
	}

	/**
	 * The End's distant terrain ({@code compat.DhDimensionView}): fog starts at this share of its distance and is full at
	 * its edge. Of 96 chunks that is about 1000 blocks, where the outer islands begin as seen from the center island.
	 */
	public static final float END_START = 0.65F;

	/**
	 * Distant Horizons' "exponential squared" fog with these two values stays within 1% of the game's own curve (a
	 * smoothstep from start to end, in vanilla's and Rubidium's terrain shaders); its linear fog is up to 10% off.
	 */
	public static final float FAR_DENSITY = 1.54F;
	public static final float FAR_THICKNESS = 1.14F;

	/** How much fog the game's shaders put on terrain at a distance, 0 to 1. */
	public static float near(Span span, float distance) {
		float x = Math.min(Math.max((distance - span.start()) / (span.end() - span.start()), 0), 1);
		return x * x * (3 - 2 * x);
	}

	/** How much fog Distant Horizons' shader (3.4.1, fog.frag) puts on distant terrain with the values above, 0 to 1. */
	public static float far(Span span, float distance) {
		double x = Math.max((distance - span.start()) / (span.end() - span.start()), 0) * FAR_DENSITY;
		return (float) Math.min(FAR_THICKNESS - FAR_THICKNESS / Math.exp(x * x), 1);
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
