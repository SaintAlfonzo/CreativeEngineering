// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

/**
 * What part of the world a map screen shows.
 *
 * @param left  block x at the screen's left edge
 * @param top   block z at the screen's top edge
 * @param scale GUI pixels per block
 */
record MapView(double left, double top, double scale, int width, int height, int mouseX, int mouseY) {
	/** Blocks beyond the screen's edge that still count as seen: an object is drawn from its middle. */
	private static final int MARGIN = 32;

	double mouseBlockX() {
		return left + mouseX / scale;
	}

	double mouseBlockZ() {
		return top + mouseY / scale;
	}

	boolean sees(double x, double z) {
		return sees(x, z, x, z);
	}

	boolean sees(double x1, double z1, double x2, double z2) {
		return x2 >= left - MARGIN && x1 <= left + width / scale + MARGIN && z2 >= top - MARGIN && z1 <= top + height / scale + MARGIN;
	}
}
