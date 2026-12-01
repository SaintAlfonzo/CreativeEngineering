package com.SaintAlfonzo.cdevcapture;

/**
 * GUI coordinates for the {@code hover} step's relative forms (client_capture.md 2.2), kept free of Minecraft classes so
 * a plain javac harness checks them (tools/client_capture/hover_math_check).
 *
 * <p>Effect list: vanilla 1.19.2 {@code EffectRenderingInventoryScreen.renderEffects} draws the active effects (sorted,
 * {@code Ordering.natural()}) in a column at x = left + imageWidth + 2, from y = top, each entry {@code step} tall: 33, or
 * {@code 132 / (n - 1)} with more than 5 effects; the column is shown only when the space to the right is at least 32
 * GUI pixels, and with less than 120 it is compact (icons only), the mode in which hovering an icon draws its tooltip.
 */
final class HoverMath {
	private HoverMath() {
	}

	/** Entry height of the effect column for n effects. */
	static int effectStep(int n) {
		return n > 5 ? 132 / (n - 1) : 33;
	}

	/**
	 * GUI point over the icon of effect {@code index} (0 = first in the sorted list), or null when the column is not drawn
	 * (no effects, index out of range, or under 32 GUI pixels to the right of the screen's image).
	 */
	static double[] effectIcon(int left, int top, int imageWidth, int screenWidth, int n, int index) {
		int x = left + imageWidth + 2;
		if (n <= 0 || index < 0 || index >= n || screenWidth - x < 32) {
			return null;
		}
		return new double[]{x + 16, top + index * effectStep(n) + 16};
	}

	/** True when the column is the compact icon column (hover shows a tooltip there; the wide one prints the names). */
	static boolean effectCompact(int left, int imageWidth, int screenWidth) {
		return screenWidth - (left + imageWidth + 2) < 120;
	}

	/**
	 * Anchor point plus offset: "gui" = the container image's top left, "gui_right" = its top right corner, "center" =
	 * the screen center, "screen" = the screen's top left (same as the absolute form).
	 */
	static double[] anchor(String name, int left, int top, int imageWidth, int screenWidth, int screenHeight, double dx, double dy) {
		switch (name) {
			case "gui":
				return new double[]{left + dx, top + dy};
			case "gui_right":
				return new double[]{left + imageWidth + dx, top + dy};
			case "center":
				return new double[]{screenWidth / 2.0 + dx, screenHeight / 2.0 + dy};
			case "screen":
				return new double[]{dx, dy};
			default:
				return null;
		}
	}
}
