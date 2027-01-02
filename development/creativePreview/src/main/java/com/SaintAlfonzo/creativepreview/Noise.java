// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

/** Small, smooth random fields from a position alone: the same in every chunk, whatever the order of generation. */
public final class Noise {
	private Noise() {
	}

	public static int hash(int a, int b, int c) {
		int h = a * 0x27d4eb2d ^ b * 0x165667b1 ^ c * 0x9e3779b9;
		h = (h ^ h >>> 15) * 0x85ebca6b;
		h = (h ^ h >>> 13) * 0xc2b2ae35;
		return h ^ h >>> 16;
	}

	/** 0 to 1, different for every position. */
	public static double unit(int a, int b, int c) {
		return (hash(a, b, c) >>> 1) / 2147483648.;
	}

	private static double ease(double t) {
		return t * t * (3 - 2 * t);
	}

	/** About -1 to 1, hills as wide as {@code size} blocks. */
	public static double at(double x, double z, double size, int salt) {
		double a = x / size, b = z / size;
		int i = (int) Math.floor(a), j = (int) Math.floor(b);
		double u = ease(a - i), v = ease(b - j);
		double s = unit(i, j, salt) * (1 - u) + unit(i + 1, j, salt) * u, t = unit(i, j + 1, salt) * (1 - u) + unit(i + 1, j + 1, salt) * u;
		return (s * (1 - v) + t * v) * 2 - 1;
	}

	public static double at(double x, double y, double z, double size, int salt) {
		double b = y / size;
		int j = (int) Math.floor(b);
		double v = ease(b - j);
		return at(x, z, size, salt + 7919 * j) * (1 - v) + at(x, z, size, salt + 7919 * (j + 1)) * v;
	}

	/** 0 below {@code a}, 1 above {@code b}, soft between them. */
	public static double step(double a, double b, double v) {
		return ease(Math.min(Math.max((v - a) / (b - a), 0), 1));
	}
}
