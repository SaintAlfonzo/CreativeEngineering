// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

/**
 * Curios screen layout without a scroll bar (interface #35; feature_writeup/curios_slots.md section 3): every visible
 * curio slot is shown at once, in columns of up to {@link #ROWS} slots (the inventory panel's height) that grow to the
 * left of the inventory. Slot k (Curios' menu order, which is slot-type priority) sits in column k / 8, row k % 8;
 * column 0 is Curios' own column right next to the inventory. With any cosmetic slot type every column is as wide as
 * Curios' cosmetic panel and a cosmetic slot sits left of its slot. Positions are relative to the screen's leftPos and
 * topPos. Plain Java (no Minecraft or Curios classes), checked headless by tools/test_curios_columns.sh; the mixins
 * CuriosContainerColumnsMixin, CuriosScreenColumnsMixin and CuriosJeiAreaMixin use it.
 */
public final class CuriosColumns {

	private CuriosColumns() {
	}

	/** Slots per column: the inventory panel's height, as Curios' own column. */
	public static final int ROWS = 8;
	/** Slot pitch and the first slot's y, as Curios draws them. */
	public static final int PITCH = 18;
	public static final int FIRST_Y = 12;
	/** Curios' x of the slot and of its cosmetic slot in column 0. */
	public static final int SLOT_X = -18;
	public static final int COSMETIC_OFFSET = -19;
	/**
	 * Column step: Curios' panel strip (textures/gui/inventory.png, 27 wide, or 46 with the cosmetic column) less its
	 * 7 px left border, so the next strip covers that border and two pixels part the slot frames of neighboring columns.
	 */
	public static final int STEP = 20;
	public static final int STEP_COSMETIC = 39;
	/** Curios' panel strip: width and x relative to leftPos, plus its texture u. */
	public static final int PANEL_WIDTH = 27;
	public static final int PANEL_WIDTH_COSMETIC = 46;
	public static final int PANEL_X = -26;
	public static final int PANEL_X_COSMETIC = -45;
	public static final int PANEL_U = 0;
	public static final int PANEL_U_COSMETIC = 92;
	/** Panel strip: top border plus rows (from texture v 0), then the 7 px bottom border at texture v 151, drawn at topPos + 4. */
	public static final int PANEL_Y = 4;
	public static final int PANEL_TOP = 7;
	public static final int PANEL_BOTTOM = 7;
	public static final int PANEL_BOTTOM_V = 151;
	/** Vanilla inventory screen width and the recipe book's share of the needed width (InventoryScreen: 379). */
	public static final int IMAGE_WIDTH = 176;
	public static final int BASE_NEEDED_WIDTH = 379;
	/** Curios' own needed width with one plain column; the minimum kept. */
	public static final int CURIOS_NEEDED_WIDTH = 431;
	/** Left margin kept when the panel would leave the screen. */
	public static final int MARGIN = 2;

	public static int step(boolean cosmetic) {
		return cosmetic ? STEP_COSMETIC : STEP;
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
		return SLOT_X - column(k) * step(cosmetic);
	}

	public static int cosmeticX(int k, boolean cosmetic) {
		return slotX(k, cosmetic) + COSMETIC_OFFSET;
	}

	public static int slotY(int k) {
		return FIRST_Y + row(k) * PITCH;
	}

	/** Position k of a slot Curios placed at {@code y} (Curios steps y by 18 per slot from 12, for both slot kinds). */
	public static int indexFromCuriosY(int y) {
		return (y - FIRST_Y) / PITCH;
	}

	public static int panelX(int c, boolean cosmetic) {
		return (cosmetic ? PANEL_X_COSMETIC : PANEL_X) - c * step(cosmetic);
	}

	public static int panelHeight(int rows) {
		return PANEL_TOP + rows * PITCH;
	}

	/** How far the panel reaches left of leftPos; 0 without slots. */
	public static int extent(int slots, boolean cosmetic) {
		if (slots <= 0) return 0;
		return -panelX(columns(slots) - 1, cosmetic);
	}

	/** Panel height in all, borders included (the tallest column). */
	public static int panelFullHeight(int slots) {
		return slots <= 0 ? 0 : panelHeight(rowsIn(slots, 0)) + PANEL_BOTTOM;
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
