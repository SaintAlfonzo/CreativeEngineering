// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

/**
 * Sizes of the inventory effect list's two columns ({@code mixin/EffectColumnsMixin}). Plain Java, no game classes
 * (tools/test_effect_rules.sh).
 */
public final class EffectColumnWidths {

	/** Width of one wide entry (the effect background texture). */
	public static final int FULL = 120;
	/** The texture's right border, drawn at the end of a narrowed box. */
	public static final int EDGE = 4;
	/** Space between the columns. */
	public static final int GAP = 2;
	/** Where vanilla starts the text, from the box's left side, and the free space after it. */
	private static final int TEXT_START = 28;
	private static final int TEXT_END = 7;

	private EffectColumnWidths() {}

	/** Width of a box around its longest line of text (GUI pixels), never wider than the texture. */
	public static int box(int longestLine) {
		return Math.min(FULL, TEXT_START + Math.max(0, longestLine) + TEXT_END);
	}

	/** True when a first column of this width, the gap and a full second column fit into {@code room}. */
	public static boolean fits(int room, int firstWidth) {
		return room >= firstWidth + GAP + FULL;
	}
}
