// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.recolor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The default swap of {@code textureswapper/palette_swap.py} (texturetools/core/swap.py: mode rank, interpolate smaller,
 * opaque palette pixels, source alpha) with {@code --drop-darkest} and {@code --preserve}, for sprites made while the game
 * loads ({@link RecolorPack}). Same pixels as the tool: {@code tools/test_recolor_pack.sh} compares both. No Minecraft
 * classes.
 *
 * <p>The source's colors are ranked by brightness (red + green + blue). A palette with as many colors as the source or more:
 * each takes the palette color at the same relative brightness. A smaller one: the source's brightness levels are spread
 * evenly over it and blended between neighbors.
 */
public final class PaletteSwap {

	private PaletteSwap() {}

	/** Ties come out of the tool in Python's set order; this rule is fixed instead. None of our palettes has one. */
	private static final Comparator<Integer> DARK_TO_BRIGHT = Comparator.<Integer>comparingInt(PaletteSwap::brightness)
			.thenComparingInt(c -> c & 0xFF).thenComparingInt(c -> (c >> 8) & 0xFF);

	private static int brightness(int argb) {
		return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF);
	}

	/**
	 * A PNG as plain ARGB, the values as they stand in the file, as the game and the tool read them: {@code getRGB} would
	 * apply a color profile or a gamma curve to gray and true color files. Of 16 bits a channel the upper 8 count.
	 */
	public static BufferedImage read(byte[] png) throws IOException {
		BufferedImage in = ImageIO.read(new ByteArrayInputStream(png));
		if (in == null) throw new IOException("not an image");
		BufferedImage out = new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Raster raw = in.getRaster();
		int bands = raw.getNumBands(), depth = raw.getSampleModel().getSampleSize(0);
		boolean plain = !(in.getColorModel() instanceof IndexColorModel) && depth >= 8;
		boolean alpha = in.getColorModel().hasAlpha();
		int[] v = new int[bands];
		for (int y = 0; y < in.getHeight(); y++) {
			for (int x = 0; x < in.getWidth(); x++) {
				int argb = in.getRGB(x, y);
				if (plain) {
					raw.getPixel(x, y, v);
					for (int i = 0; i < bands; i++) v[i] >>= depth - 8;
					argb = (alpha ? v[bands - 1] : 0xFF) << 24 | (bands < 3 ? v[0] * 0x010101 : v[0] << 16 | v[1] << 8 | v[2]);
				}
				out.setRGB(x, y, argb);
			}
		}
		return out;
	}

	public static byte[] png(BufferedImage image) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(image, "png", out);
		return out.toByteArray();
	}

	/** The opaque colors of an image, dark to bright, without the {@code dropDarkest} darkest. */
	public static List<Integer> palette(BufferedImage image, int dropDarkest) {
		Set<Integer> colors = new LinkedHashSet<>();
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int c = image.getRGB(x, y);
				if (c >>> 24 == 0xFF) colors.add(c);
			}
		}
		return ordered(colors, dropDarkest);
	}

	/** A listed palette ({@code 0xRRGGBB}), the same way. */
	public static List<Integer> palette(int[] rgb, int dropDarkest) {
		Set<Integer> colors = new LinkedHashSet<>();
		for (int c : rgb) colors.add(0xFF000000 | c);
		return ordered(colors, dropDarkest);
	}

	private static List<Integer> ordered(Set<Integer> colors, int dropDarkest) {
		List<Integer> list = new ArrayList<>(colors);
		list.sort(DARK_TO_BRIGHT);
		return dropDarkest > 0 && dropDarkest < list.size() ? list.subList(dropDarkest, list.size()) : list;
	}

	/**
	 * {@code source} in the colors of {@code palette} (dark to bright); {@code preserve} (0 to 1) of the original color is
	 * kept. Transparent pixels and every pixel's alpha stay.
	 */
	public static BufferedImage swap(BufferedImage source, List<Integer> palette, double preserve) {
		if (palette.isEmpty()) throw new IllegalArgumentException("empty palette");
		int w = source.getWidth(), h = source.getHeight();
		Set<Integer> colors = new LinkedHashSet<>();
		TreeSet<Integer> levels = new TreeSet<>();
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int c = source.getRGB(x, y);
				if (c >>> 24 == 0) continue;
				colors.add(c);
				levels.add(brightness(c));
			}
		}
		Map<Integer, Integer> byLevel = new HashMap<>();
		boolean blend = palette.size() > 1 && palette.size() < colors.size();
		int rank = 0;
		for (int level : levels) {
			double t = levels.size() == 1 ? 0.5
					: blend ? rank / (double) (levels.size() - 1)
					: (level - levels.first()) / (double) (levels.last() - levels.first());
			byLevel.put(level, blend ? between(palette, t) : palette.get((int) Math.rint(t * (palette.size() - 1))));
			rank++;
		}
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int c = source.getRGB(x, y);
				out.setRGB(x, y, c >>> 24 == 0 ? c : c & 0xFF000000 | mix(byLevel.get(brightness(c)), c, preserve) & 0xFFFFFF);
			}
		}
		return out;
	}

	private static int between(List<Integer> palette, double t) {
		double pos = t * (palette.size() - 1);
		int lo = (int) pos;
		return mix(palette.get(lo), palette.get(Math.min(lo + 1, palette.size() - 1)), pos - lo);
	}

	/** Python and numpy round halves to even, as {@link Math#rint} does. */
	private static int mix(int a, int b, double share) {
		int out = 0xFF000000;
		for (int shift = 16; shift >= 0; shift -= 8) {
			int from = (a >> shift) & 0xFF, to = (b >> shift) & 0xFF;
			out |= (int) Math.rint(from + (to - from) * share) << shift;
		}
		return out;
	}
}
