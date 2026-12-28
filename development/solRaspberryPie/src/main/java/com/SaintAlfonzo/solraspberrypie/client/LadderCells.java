// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the Diet Ladder bar puts the icons of one milestone. Up to 3 stand in one column over the point; 4 fill a block
 * 2 wide and 2 high, 5 and more one 2 wide and 3 high, bottom row first. The block stays between the bar's ends. A
 * seventh icon does not fit: the last cell then stands for the rest ("+N"). No game classes, for the headless test.
 */
public final class LadderCells {
	public static final int ICON = 9;
	/** Cells of the biggest block. */
	public static final int MAX = 6;
	private static final int ROW = ICON + 2;

	/** Top left corners, {@code min(n, MAX)} of them, for {@code n} icons over the point {@code x} on a bar from {@code x0} to {@code x1}. */
	public static List<int[]> place(int n, int x, int x0, int x1, int barY) {
		List<int[]> out = new ArrayList<>();
		int bottom = barY - 3 - ICON;
		if (n <= 3) {
			for (int i = 0; i < n; i++) out.add(new int[]{x - ICON / 2, bottom - i * ROW});
			return out;
		}
		int width = 2 * ICON + 2;
		int left = Math.max(x0, Math.min(x - ICON - 1, x1 - width));
		for (int i = 0; i < Math.min(n, MAX); i++) out.add(new int[]{left + (i % 2) * (ICON + 2), bottom - (i / 2) * ROW});
		return out;
	}

	/** How many of {@code n} icons get a cell of their own; the rest share the last cell. */
	public static int own(int n) {
		return n > MAX ? MAX - 1 : n;
	}

	private LadderCells() {}
}
