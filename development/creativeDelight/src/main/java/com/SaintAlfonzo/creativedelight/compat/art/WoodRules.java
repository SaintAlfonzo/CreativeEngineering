// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.art;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

/**
 * The color rules of whole wood sets, as texturetools/core/woodkit.py applies them with the "rules" of
 * texturetools/specs/wood_kit_kitchen.json (plan_wood_kitchen.md, color rules): same steps, same rounding, so the client makes
 * the pixels the kit makes ({@code tools/test_wood_art.sh} compares them). A rule changes only wood pixels. Plain
 * java.awt, no Minecraft classes.
 */
final class WoodRules {

	private WoodRules() {}

	/** {@code image} recolored; pixels where {@code keep} is true stay as drawn ({@code keep} may be null). */
	interface Rule {
		BufferedImage apply(BufferedImage image, boolean[][] keep);
	}

	/** Blossom, P3 pale 1: toward Ancient (45% in Lab, saturation + 0.12), hue - 24 degrees, then lighter and paler. */
	static Rule blossom(BufferedImage blossomPlanks, BufferedImage ancientPlanks) {
		IntUnaryOperator blend = blend(blossomPlanks, ancientPlanks, 0.45, 0.12);
		return colors(WoodRules::blossomWood, c -> pale(turn(blend.applyAsInt(c), -24), 7, 0.86));
	}

	/** Ancient, W1: almost without color. */
	static Rule ancient() {
		return colors(c -> hsv(c)[1] < 0.25, c -> pale(c, 1, 0.1));
	}

	/** Cherry from a Blossom texture: a palette swap of the wood pixels only. */
	static Rule cherryFromBlossom(BufferedImage cherryPlanks) {
		List<Integer> palette = Recolour.palette(cherryPlanks);
		return (image, keep) -> {
			boolean[][] still = new boolean[image.getHeight()][image.getWidth()];
			for (int y = 0; y < image.getHeight(); y++)
				for (int x = 0; x < image.getWidth(); x++)
					still[y][x] = keep != null && keep[y][x] || !blossomWood(image.getRGB(x, y));
			return Recolour.paletteSwap(image, palette, still);
		};
	}

	private static boolean blossomWood(int c) {
		double[] hsv = hsv(c);
		double hue = hsv[0] * 360;
		return (hue >= 340 || hue <= 18) && hsv[1] > 0.3 && hsv[2] > 0.08 && hsv[2] < 0.62;
	}

	private static Rule colors(IntPredicate wood, IntUnaryOperator change) {
		Map<Integer, Integer> done = new HashMap<>();
		return (image, keep) -> {
			BufferedImage out = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < image.getHeight(); y++)
				for (int x = 0; x < image.getWidth(); x++) {
					int c = image.getRGB(x, y);
					if (c >>> 24 != 0 && !(keep != null && keep[y][x]) && wood.test(c))
						c = c & 0xFF000000 | done.computeIfAbsent(c & 0xFFFFFF, change::applyAsInt);
					out.setRGB(x, y, c);
				}
			return out;
		};
	}

	// ------------------------------------------------------------------ steps, RGB to RGB

	/** The change a Lab mix of {@code from} toward its palette swap onto {@code to} makes, by the color's lightness. */
	private static IntUnaryOperator blend(BufferedImage from, BufferedImage to, double amount, double saturation) {
		BufferedImage swapped = Recolour.paletteSwap(from, Recolour.palette(to), null);
		Map<Integer, List<double[]>> changes = new LinkedHashMap<>();
		for (int y = 0; y < from.getHeight(); y++)
			for (int x = 0; x < from.getWidth(); x++) {
				int a = from.getRGB(x, y) & 0xFFFFFF;
				double[] la = lab(a), lb = lab(swapped.getRGB(x, y)), mixed = new double[3];
				for (int i = 0; i < 3; i++) mixed[i] = la[i] + (lb[i] - la[i]) * amount;
				double[] hsv = hsv(rgb(mixed));
				double[] ld = lab(rgb(hsv[0], Math.min(1, hsv[1] + saturation), hsv[2]));
				changes.computeIfAbsent(a, k -> new ArrayList<>()).add(new double[] {ld[0] - la[0], ld[1] - la[1], ld[2] - la[2]});
			}
		List<Integer> known = new ArrayList<>(changes.keySet());
		known.sort((a, b) -> Double.compare(lab(a)[0], lab(b)[0]));
		int n = known.size();
		double[] light = new double[n];
		double[][] delta = new double[n][3];
		for (int k = 0; k < n; k++) {
			light[k] = lab(known.get(k))[0];
			List<double[]> all = changes.get(known.get(k));
			for (int i = 0; i < 3; i++) {
				int axis = i;
				delta[k][i] = all.stream().mapToDouble(d -> d[axis]).sum() / all.size();
			}
		}
		return c -> {
			double[] lab = lab(c), out = new double[3];
			for (int i = 0; i < 3; i++) out[i] = lab[i] + between(light, delta, i, lab[0]);
			return rgb(out);
		};
	}

	private static double between(double[] light, double[][] delta, int axis, double l) {
		int last = light.length - 1;
		if (l <= light[0]) return delta[0][axis];
		if (l >= light[last]) return delta[last][axis];
		int k = 0;
		while (l >= light[k + 1]) k++;
		return delta[k][axis] + (delta[k + 1][axis] - delta[k][axis]) / (light[k + 1] - light[k]) * (l - light[k]);
	}

	/** The hue turned, the lightness kept. */
	private static int turn(int c, double degrees) {
		double[] hsv = hsv(c);
		double hue = (hsv[0] + degrees / 360) % 1;
		double[] lab = lab(rgb(hue < 0 ? hue + 1 : hue, hsv[1], hsv[2]));
		lab[0] = lab(c)[0];
		return rgb(lab);
	}

	private static int pale(int c, double lighter, double color) {
		double[] lab = lab(c);
		return rgb(new double[] {Math.min(100, Math.max(0, lab[0] + lighter)), lab[1] * color, lab[2] * color});
	}

	// ------------------------------------------------------------------ color spaces (texturetools/core/swap.py, Python's colorsys)

	private static final double[] WHITE = {0.95047, 1.0, 1.08883};
	private static final double[][] TO_XYZ = {{0.4124564, 0.3575761, 0.1804375}, {0.2126729, 0.7151522, 0.0721750}, {0.0193339, 0.1191920, 0.9503041}};
	/** The inverse of {@link #TO_XYZ}. */
	private static final double[][] TO_RGB = {{3.2404548360214087, -1.5371388501025751, -0.498531546868481}, {-0.9692663898756538, 1.876010928842491, 0.041556082346673545}, {0.05564341960421367, -0.20402585426769818, 1.057225162457929}};

	private static double[] lab(int c) {
		double[] linear = new double[3], f = new double[3];
		for (int i = 0; i < 3; i++) {
			double v = (c >> 16 - 8 * i & 0xFF) / 255.0;
			linear[i] = v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
		}
		for (int i = 0; i < 3; i++) {
			double v = (TO_XYZ[i][0] * linear[0] + TO_XYZ[i][1] * linear[1] + TO_XYZ[i][2] * linear[2]) / WHITE[i];
			f[i] = v > Math.pow(6 / 29.0, 3) ? Math.cbrt(v) : v / (3 * Math.pow(6 / 29.0, 2)) + 4 / 29.0;
		}
		return new double[] {116 * f[1] - 16, 500 * (f[0] - f[1]), 200 * (f[1] - f[2])};
	}

	private static int rgb(double[] lab) {
		double y = (lab[0] + 16) / 116;
		double[] f = {y + lab[1] / 500, y, y - lab[2] / 200}, xyz = new double[3];
		for (int i = 0; i < 3; i++) xyz[i] = (f[i] > 6 / 29.0 ? Math.pow(f[i], 3) : 3 * Math.pow(6 / 29.0, 2) * (f[i] - 4 / 29.0)) * WHITE[i];
		int out = 0;
		for (int i = 0; i < 3; i++) {
			double v = Math.min(1, Math.max(0, TO_RGB[i][0] * xyz[0] + TO_RGB[i][1] * xyz[1] + TO_RGB[i][2] * xyz[2]));
			out = out << 8 | channel(v <= 0.0031308 ? v * 12.92 : 1.055 * Math.pow(v, 1 / 2.4) - 0.055);
		}
		return out;
	}

	/** Hue, saturation and value, each 0 to 1. */
	static double[] hsv(int c) {
		double r = (c >> 16 & 0xFF) / 255.0, g = (c >> 8 & 0xFF) / 255.0, b = (c & 0xFF) / 255.0;
		double max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
		if (d == 0) return new double[] {0, 0, max};
		double rc = (max - r) / d, gc = (max - g) / d, bc = (max - b) / d;
		double h = (r == max ? bc - gc : g == max ? 2 + rc - bc : 4 + gc - rc) / 6 % 1;
		return new double[] {h < 0 ? h + 1 : h, d / max, max};
	}

	private static int rgb(double h, double s, double v) {
		int i = (int) (h * 6);
		double f = h * 6 - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
		double[] rgb = switch (i % 6) {
			case 0 -> new double[] {v, t, p};
			case 1 -> new double[] {q, v, p};
			case 2 -> new double[] {p, v, t};
			case 3 -> new double[] {p, q, v};
			case 4 -> new double[] {t, p, v};
			default -> new double[] {v, p, q};
		};
		return channel(rgb[0]) << 16 | channel(rgb[1]) << 8 | channel(rgb[2]);
	}

	private static int channel(double v) {
		return (int) Math.rint(v * 255);
	}
}
