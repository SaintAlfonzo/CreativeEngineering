// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

/**
 * Headless checks of the Curios screen columns (interface #35, #40, CuriosColumns): slot k in column k / 8 growing left,
 * every frame inside the wood panel, shared dividers, clicks on the panel, panel extent, needed width and screen position.
 */
public class CuriosColumnsTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) {
		check(CuriosColumns.slotX(0, false) == -23 && CuriosColumns.slotY(0) == 8, "slot 0: 4 px panel and 2 px frame in from the edge");
		check(CuriosColumns.slotX(7, false) == -23 && CuriosColumns.slotY(7) == 8 + 7 * 18, "slot 7 last row of column 0");
		check(CuriosColumns.cosmeticX(0, true) == -41 && CuriosColumns.slotX(0, true) == -23, "cosmetic slot 18 px left of its slot");
		check(CuriosColumns.panelWidth(8, false) == 28 && CuriosColumns.panelX(8, false) == -29, "one column: panel 28 wide, 1 px off");
		check(CuriosColumns.panelHeight(8) == 158 && CuriosColumns.panelHeight(3) == 14 + 3 * 18 && CuriosColumns.panelHeight(20) == 158,
				"panel height follows the tallest column, 158 at 8 rows");
		check(CuriosColumns.extent(0, false) == 0 && CuriosColumns.columns(0) == 0 && CuriosColumns.panelWidth(0, true) == 0, "no slots: no panel");
		check(CuriosColumns.neededWidth(8, false) == 379 + 2 * 29, "one plain column: needed width");

		// order: top to bottom, then the next column further left
		check(CuriosColumns.slotX(8, false) == -41 && CuriosColumns.slotY(8) == 8, "slot 8 tops column 1, left of column 0");
		check(CuriosColumns.slotX(16, false) == -59 && CuriosColumns.slotY(23) == 8 + 7 * 18, "column 2 at -59, 8 rows");
		check(CuriosColumns.slotX(8, true) == -59 && CuriosColumns.cosmeticX(8, true) == -77, "cosmetic columns step 36");
		check(CuriosColumns.columns(8) == 1 && CuriosColumns.columns(9) == 2 && CuriosColumns.columns(17) == 3, "columns of 8");
		check(CuriosColumns.rowsIn(13, 0) == 8 && CuriosColumns.rowsIn(13, 1) == 5 && CuriosColumns.rowsIn(13, 2) == 0, "13 slots: 8 + 5");
		boolean round = true;
		for (int k = 0; k < 40; k++) round &= CuriosColumns.indexFromCuriosY(12 + 18 * k) == k;
		check(round, "40 slots: index from Curios' y round-trips");

		// every 20 px frame lies inside the panel's 4 px border, and frames share exactly 2 px with their neighbors
		for (boolean cos : new boolean[] {false, true}) {
			boolean inside = true;
			for (int n = 1; n <= 40; n++) {
				int px = CuriosColumns.panelX(n, cos);
				int bottom = CuriosColumns.PANEL_Y + CuriosColumns.panelHeight(n) - 4;
				for (int k = 0; k < n; k++) {
					int left = (cos ? CuriosColumns.cosmeticX(k, true) : CuriosColumns.slotX(k, false)) - 2;
					int right = CuriosColumns.slotX(k, cos) + 18;
					int y = CuriosColumns.slotY(k);
					inside &= left >= px + 4 && right <= -CuriosColumns.GAP - 4 && y - 2 >= 4 && y + 18 <= bottom;
				}
			}
			check(inside, (cos ? "cosmetic" : "plain") + ": 1 to 40 slots, every frame inside the panel's border");
			int nextRight = CuriosColumns.slotX(8, cos) + 18;
			int firstLeft = (cos ? CuriosColumns.cosmeticX(0, true) : CuriosColumns.slotX(0, false)) - 2;
			check(nextRight - firstLeft == 2, (cos ? "cosmetic" : "plain") + ": columns share a 2 px divider");
		}

		// clicks: the wood counts as inside the screen, the gap and the space around it do not
		check(CuriosColumns.onPanel(-29, 0, 8, false) && CuriosColumns.onPanel(-1.5, 157.9, 8, false), "panel corners are on it");
		check(!CuriosColumns.onPanel(-30, 5, 8, false) && !CuriosColumns.onPanel(-1, 5, 8, false)
				&& !CuriosColumns.onPanel(-10, 158, 8, false) && !CuriosColumns.onPanel(-10, 5, 0, false), "outside, gap, below, no slots");

		// extent and needed width grow per column
		check(CuriosColumns.extent(9, false) == 47 && CuriosColumns.extent(17, false) == 65, "extent +18 per plain column");
		check(CuriosColumns.extent(8, true) == 47 && CuriosColumns.extent(9, true) == 83, "extent +36 per cosmetic column");
		check(CuriosColumns.neededWidth(16, false) == 379 + 2 * 47, "needed width counts every column");

		// screen position
		check(CuriosColumns.leftPos(480, 8, false, true) == 177 + (480 - 176 - 142) / 2, "book beside, one column: leftPos for a 29 px extent");
		int w = 500;
		int lp = CuriosColumns.leftPos(w, 16, false, true);
		check(lp - CuriosColumns.extent(16, false) >= (w - 147) / 2 - 86 + 147 - 2, "book beside: panel starts right of the book");
		check(lp + 176 <= w, "book beside: inventory fits when the width is enough");
		check(CuriosColumns.leftPos(400, 8, false, false) == 112, "no book: centered");
		int nudged = CuriosColumns.leftPos(300, 24, true, false);
		check(nudged - CuriosColumns.extent(24, true) >= 0 || nudged == 300 - 176, "no book: panel kept on screen when it fits");
		check(CuriosColumns.leftPos(300, 24, true, false) + 176 <= 300, "no book: inventory never pushed off the right edge");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
