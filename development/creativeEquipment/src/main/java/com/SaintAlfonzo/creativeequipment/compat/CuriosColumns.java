// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

/**
 * Curios screen layout (interface #35, #39, #40; feature_writeup/curios_slots.md section 3): every visible curio slot is
 * shown at once, in columns of up to {@link #ROWS} slots that grow to the left of the inventory, on one wood panel. Slot
 * k (Curios' menu order, which is slot-type priority) sits in column k / 8, row k % 8; column 0 is the one next to the
 * inventory, always full first. Slots are 18 px apart both ways, so their frames share a 2 px divider, and 4 px of panel
 * (1 px outline, 3 px wood) stay left and right of the frames. With any cosmetic slot type (only a world's own Curios
 * settings add one) every column is two slots wide, the cosmetic slot left of its slot. Positions are relative to the
 * screen's leftPos and topPos, and are those of the 16 px item, not the frame. Plain Java (no Minecraft or Curios
 * classes), checked headless by tools/test_curios_columns.sh; the mixins CuriosContainerColumnsMixin,
 * CuriosScreenColumnsMixin and CuriosJeiAreaMixin use it.
 */
public final class CuriosColumns {

	private CuriosColumns() {
	}

	/** Slots per column: the inventory panel's height. */
	public static final int ROWS = 8;
	public static final int PITCH = 18;
	/** Curios' own y of its first slot, to read a slot's position back from the y it is built with. */
	public static final int CURIOS_FIRST_Y = 12;
	/** Panel: 1 px left of the inventory, level with its top. */
	public static final int GAP = 1;
	public static final int PANEL_Y = 0;
	/** From the panel's edge to the first item: 4 (6 at the top) px to the frame, then the 2 px frame. */
	public static final int INSET_X = 6;
	public static final int INSET_Y = 8;
	/** Vanilla inventory screen width and the recipe book's share of the needed width (InventoryScreen: 379). */
	public static final int IMAGE_WIDTH = 176;
	public static final int BASE_NEEDED_WIDTH = 379;
	/** Curios' own needed width with one plain column; the minimum kept. */
	public static final int CURIOS_NEEDED_WIDTH = 431;
	/** Left margin kept when the panel would leave the screen. */
	public static final int MARGIN = 2;

	/** Column step: one slot, or two with cosmetic slots. */
	public static int step(boolean cosmetic) {
		return cosmetic ? 2 * PITCH : PITCH;
	}

	public static int columns(int slots) {
		return slots <= 0 ? 0 : (slots + ROWS - 1) / ROWS;
	}

	public static int column(int k) {
		return k / ROWS;
	}

	public static int row(int k) {
		return k % ROWS;
	}

	/** Slots in column {@code c}. */
	public static int rowsIn(int slots, int c) {
		return Math.max(0, Math.min(ROWS, slots - c * ROWS));
	}

	public static int slotX(int k, boolean cosmetic) {
		return -GAP - INSET_X - (PITCH - 2) - column(k) * step(cosmetic);
	}

	public static int cosmeticX(int k, boolean cosmetic) {
		return slotX(k, cosmetic) - PITCH;
	}

	public static int slotY(int k) {
		return PANEL_Y + INSET_Y + row(k) * PITCH;
	}

	/** Position k of a slot Curios placed at {@code y} (Curios steps y by 18 per slot from 12, for both slot kinds). */
	public static int indexFromCuriosY(int y) {
		return (y - CURIOS_FIRST_Y) / PITCH;
	}

	/** Panel width: 10 px (4 px each side, the outer frame's 2 px) and the columns; 0 without slots. */
	public static int panelWidth(int slots, boolean cosmetic) {
		return slots <= 0 ? 0 : 2 * INSET_X - 2 + columns(slots) * step(cosmetic);
	}

	public static int panelX(int slots, boolean cosmetic) {
		return -GAP - panelWidth(slots, cosmetic);
	}

	/** Panel height for the tallest column; 158 at 8 rows, 0 without slots. */
	public static int panelHeight(int slots) {
		return slots <= 0 ? 0 : 2 * INSET_Y - 2 + rowsIn(slots, 0) * PITCH;
	}

	/** How far the panel reaches left of leftPos; 0 without slots. */
	public static int extent(int slots, boolean cosmetic) {
		return slots <= 0 ? 0 : -panelX(slots, cosmetic);
	}

	/** Whether a point relative to leftPos and topPos is on the panel. */
	public static boolean onPanel(double x, double y, int slots, boolean cosmetic) {
		return slots > 0 && x >= panelX(slots, cosmetic) && x < -GAP && y >= PANEL_Y && y < PANEL_Y + panelHeight(slots);
	}

	/** Screen width below which the recipe book covers the inventory (Curios' widthTooNarrow). */
	public static int neededWidth(int slots, boolean cosmetic) {
		return Math.max(CURIOS_NEEDED_WIDTH, BASE_NEEDED_WIDTH + 2 * extent(slots, cosmetic));
	}

	/**
	 * leftPos: with the recipe book open beside the inventory, the panel starts where vanilla's inventory would (right
	 * of the book; Curios' 177 + (width - 176 - offset) / 2 with offset 200 - 2 * extent); otherwise centered, moved
	 * right when the panel would leave the screen's left edge, as long as the inventory still fits.
	 */
	public static int leftPos(int screenWidth, int slots, boolean cosmetic, boolean bookBeside) {
		int ext = extent(slots, cosmetic);
		if (bookBeside) return 177 + (screenWidth - IMAGE_WIDTH - (200 - 2 * ext)) / 2;
		int centered = (screenWidth - IMAGE_WIDTH) / 2;
		int wanted = Math.max(centered, ext + MARGIN);
		return Math.max(centered, Math.min(wanted, screenWidth - IMAGE_WIDTH));
	}
}
