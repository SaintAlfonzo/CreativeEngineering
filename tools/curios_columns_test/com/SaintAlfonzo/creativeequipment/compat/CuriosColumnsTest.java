// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

/**
 * Headless checks of the Curios screen columns (interface #35, CuriosColumns): slot k in column k / 8 growing left,
 * Curios' own column unchanged, no overlap between columns, panel extent, needed width and screen position.
 */
public class CuriosColumnsTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) {
		// Curios' own single column stays where Curios draws it
		check(CuriosColumns.slotX(0, false) == -18 && CuriosColumns.slotY(0) == 12, "slot 0 at Curios' (-18, 12)");
		check(CuriosColumns.slotX(7, false) == -18 && CuriosColumns.slotY(7) == 12 + 7 * 18, "slot 7 last row of column 0");
		check(CuriosColumns.cosmeticX(0, true) == -37 && CuriosColumns.slotX(0, true) == -18, "cosmetic slot 0 at Curios' -37");
		check(CuriosColumns.panelX(0, false) == -26 && CuriosColumns.panelX(0, true) == -45, "column 0 panel at Curios' -26 / -45");
		check(CuriosColumns.extent(8, false) == 26 && CuriosColumns.extent(8, true) == 45, "one column: Curios' extent");
		check(CuriosColumns.extent(0, false) == 0 && CuriosColumns.columns(0) == 0, "no slots: no panel");
		check(CuriosColumns.neededWidth(8, false) == 431, "one plain column: Curios' needed width 431");

		// order: top to bottom, then the next column further left
		check(CuriosColumns.slotX(8, false) == -38 && CuriosColumns.slotY(8) == 12, "slot 8 tops column 1, left of column 0");
		check(CuriosColumns.slotX(16, false) == -58 && CuriosColumns.slotY(23) == 12 + 7 * 18, "column 2 at -58, 8 rows");
		check(CuriosColumns.slotX(8, true) == -57 && CuriosColumns.cosmeticX(8, true) == -76, "cosmetic columns step 39");
		check(CuriosColumns.columns(8) == 1 && CuriosColumns.columns(9) == 2 && CuriosColumns.columns(17) == 3, "columns of 8");
		check(CuriosColumns.rowsIn(13, 0) == 8 && CuriosColumns.rowsIn(13, 1) == 5 && CuriosColumns.rowsIn(13, 2) == 0, "13 slots: 8 + 5");
		for (int k = 0; k < 40; k++) {
			int y = CuriosColumns.slotY(k);
			if (y < 12 || y > 12 + 7 * 18) check(false, "slot " + k + " within the inventory panel's height");
			if (CuriosColumns.indexFromCuriosY(12 + 18 * k) != k) check(false, "slot " + k + " index from Curios' y");
		}
		check(true, "40 slots: rows within 8, index from Curios' y round-trips");

		// no overlap: the slot frame (x-1 .. x+17) and the render button (x+11 .. x+19) of a column end left of the next
		// column's frame; a cosmetic frame ends left of its own slot's frame
		for (boolean cos : new boolean[] {false, true}) {
			int right = CuriosColumns.slotX(0, cos);
			int left = CuriosColumns.slotX(8, cos);
			int leftOfRightCol = cos ? CuriosColumns.cosmeticX(0, true) - 1 : right - 1;
			check(left + 19 <= leftOfRightCol, (cos ? "cosmetic" : "plain") + ": column 1 frame and button clear of column 0");
			int panelRightEnd = CuriosColumns.panelX(1, cos) + (cos ? CuriosColumns.PANEL_WIDTH_COSMETIC : CuriosColumns.PANEL_WIDTH);
			check(panelRightEnd <= leftOfRightCol, (cos ? "cosmetic" : "plain") + ": column 1 strip stops before column 0's frames");
		}
		check(CuriosColumns.cosmeticX(0, true) + 17 < CuriosColumns.slotX(0, true) - 1, "cosmetic frame left of its slot");

		// extent and needed width grow per column
		check(CuriosColumns.extent(9, false) == 46 && CuriosColumns.extent(17, false) == 66, "extent +20 per plain column");
		check(CuriosColumns.extent(9, true) == 84, "extent +39 per cosmetic column");
		check(CuriosColumns.neededWidth(16, false) == 379 + 2 * 46, "needed width counts every column");
		check(CuriosColumns.panelFullHeight(3) == 7 + 3 * 18 + 7 && CuriosColumns.panelFullHeight(20) == 7 + 8 * 18 + 7,
				"panel height: tallest column plus borders");

		// screen position
		check(CuriosColumns.leftPos(480, 8, false, true) == 177 + (480 - 176 - 148) / 2, "book beside, one column: Curios' leftPos");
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
