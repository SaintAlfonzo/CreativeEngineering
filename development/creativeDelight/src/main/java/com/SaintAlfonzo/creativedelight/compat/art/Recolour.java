package com.SaintAlfonzo.creativedelight.compat.art;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pixel operations for {@link CompartmentArt}: the textures CD's compartments need are built on the client from other mods'
 * art instead of shipping modified copies (plan_cb_publish.md 10, TODO licence/cd #1, mobs/nests #2). Plain java.awt, no
 * Minecraft classes, so the logic can be checked against the hand-made art outside the game.
 * <ul>
 *     <li>{@link #paletteSwap}: textureswapper/palette_swap.py's default mode. The source's opaque colors are placed by
 *     brightness (R+G+B) between its darkest and brightest; each takes the palette color at the same relative position
 *     (palette ordered dark to bright, ties by {@link #ORDER}; rounding half to even like Python's round).</li>
 *     <li>{@link #recolour}: a fixed color-for-color map, every other pixel unchanged.</li>
 *     <li>{@link #evenSwap}: palette_swap.py's {@code --mode even}, for {@link CropArtRecipes}.</li>
 *     <li>{@link #quantileSwap}: each color takes the palette color at the same share of the pixels, dark to bright.</li>
 * </ul>
 */
public final class Recolour {

	private Recolour() {}

	private static int brightness(int argb) {
		return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF);
	}

	/**
	 * Palette order: brightness, then alpha, blue, green, red. The tool breaks brightness ties in Python set order; this
	 * rule matches the owner's rack art for 20 of its 21 woods (the 21st differs only between equally bright colors).
	 */
	static final Comparator<Integer> ORDER = Comparator.<Integer>comparingInt(Recolour::brightness)
			.thenComparingInt(c -> (c >>> 24) & 0xFF)
			.thenComparingInt(c -> c & 0xFF)
			.thenComparingInt(c -> (c >> 8) & 0xFF)
			.thenComparingInt(c -> (c >> 16) & 0xFF);

	public static BufferedImage read(byte[] png) throws IOException {
		BufferedImage in = ImageIO.read(new ByteArrayInputStream(png));
		if (in == null) throw new IOException("not an image");
		BufferedImage out = new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < in.getHeight(); y++)
			for (int x = 0; x < in.getWidth(); x++) out.setRGB(x, y, in.getRGB(x, y));
		return out;
	}

	public static byte[] png(BufferedImage image) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(image, "png", out);
		return out.toByteArray();
	}

	private static boolean opaque(int argb) {
		return (argb >>> 24) != 0;
	}

	/** The image's distinct opaque colors, dark to bright. */
	public static List<Integer> palette(BufferedImage image) {
		Set<Integer> colours = new LinkedHashSet<>();
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++) {
				int c = image.getRGB(x, y);
				if (opaque(c)) colours.add(c);
			}
		List<Integer> list = new ArrayList<>(colours);
		list.sort(ORDER);
		return list;
	}

	/**
	 * {@code shape} recoloured with {@code palette} (dark to bright). Pixels where {@code keep} is true are left out of the
	 * swap and copied unchanged ({@code keep} may be null).
	 */
	public static BufferedImage paletteSwap(BufferedImage shape, List<Integer> palette, boolean[][] keep) {
		int w = shape.getWidth(), h = shape.getHeight();
		int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
		for (int y = 0; y < h; y++)
			for (int x = 0; x < w; x++) {
				int c = shape.getRGB(x, y);
				if (!opaque(c) || kept(keep, x, y)) continue;
				int b = brightness(c);
				lo = Math.min(lo, b);
				hi = Math.max(hi, b);
			}
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		int n = palette.size();
		for (int y = 0; y < h; y++)
			for (int x = 0; x < w; x++) {
				int c = shape.getRGB(x, y);
				if (!opaque(c) || kept(keep, x, y) || n == 0) {
					out.setRGB(x, y, c);
					continue;
				}
				double t = hi != lo ? (brightness(c) - lo) / (double) (hi - lo) : 0.5;
				int i = (int) Math.rint(t * (n - 1));
				out.setRGB(x, y, palette.get(Math.max(0, Math.min(n - 1, i))));
			}
		return out;
	}

	private static boolean kept(boolean[][] keep, int x, int y) {
		return keep != null && y < keep.length && x < keep[y].length && keep[y][x];
	}

	/** {@code image} with every color in {@code map} (ARGB to ARGB) replaced. */
	public static BufferedImage recolour(BufferedImage image, Map<Integer, Integer> map) {
		BufferedImage out = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++) {
				int c = image.getRGB(x, y);
				out.setRGB(x, y, map.getOrDefault(c, c));
			}
		return out;
	}

	/** Pixels of each opaque color, dark to bright. */
	static Map<Integer, Integer> counts(BufferedImage image) {
		Map<Integer, Integer> out = new LinkedHashMap<>();
		for (int c : palette(image)) out.put(c, 0);
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++) {
				int c = image.getRGB(x, y);
				if (opaque(c)) out.merge(c, 1, Integer::sum);
			}
		return out;
	}

	/**
	 * {@code shape} recoloured as {@code palette_swap.py --mode even} does it with its defaults: the shape's brightness levels
	 * are spread evenly over the palette, whatever their distance. A palette with fewer colors than the shape is blended
	 * between its neighbors; a larger one gives each level the most used color of its stretch.
	 *
	 * @param palette color to its pixel count, dark to bright
	 */
	public static BufferedImage evenSwap(BufferedImage shape, Map<Integer, Integer> palette) {
		List<Integer> source = palette(shape), pal = new ArrayList<>(palette.keySet());
		List<Integer> levels = source.stream().map(Recolour::brightness).distinct().sorted().toList();
		int n = pal.size(), l = levels.size();
		Map<Integer, Integer> map = new HashMap<>();
		for (int c : source) {
			int rank = levels.indexOf(brightness(c));
			double t = l > 1 ? rank / (double) (l - 1) : 0.5;
			int to;
			if (n > 1 && n < source.size()) to = between(pal, t * (n - 1));
			else if (n >= l && l > 1) to = mostUsed(pal, palette, rank, l);
			else to = pal.get(Math.max(0, Math.min(n - 1, (int) Math.rint(t * (n - 1)))));
			map.put(c, (to & 0xFFFFFF) | (c & 0xFF000000));
		}
		return recolour(shape, map);
	}

	private static int between(List<Integer> pal, double pos) {
		int lo = (int) pos, a = pal.get(lo), b = pal.get(Math.min(lo + 1, pal.size() - 1)), out = 0;
		for (int shift = 24; shift >= 0; shift -= 8) {
			int from = (a >>> shift) & 0xFF, to = (b >>> shift) & 0xFF;
			out |= (int) Math.rint(from + (to - from) * (pos - lo)) << shift;
		}
		return out;
	}

	/** Of the palette colors nearest to level {@code rank}'s even place: the most used, then the nearest, then the darker. */
	private static int mostUsed(List<Integer> pal, Map<Integer, Integer> uses, int rank, int levels) {
		int n = pal.size(), first = -1, middle = -1;
		double place = rank * (n - 1) / (double) (levels - 1);
		List<Integer> run = new ArrayList<>();
		for (int k = 0; k < n; k++) {
			if ((int) Math.rint(k * (levels - 1) / (double) (n - 1)) != rank) continue;
			if (first < 0) first = k;
			if (middle < 0 || Math.abs(k - place) < Math.abs(middle - place)) middle = k;
			run.add(k);
		}
		int center = middle, start = first;
		return pal.get(run.stream().min(Comparator.<Integer>comparingInt(k -> -uses.get(pal.get(k)))
				.thenComparingInt(k -> Math.abs(k - center)).thenComparingInt(k -> k - start)).orElseThrow());
	}

	/** Every color of {@code shape} takes the palette color at the same share of the pixels, both dark to bright by luminance. */
	public static BufferedImage quantileSwap(BufferedImage shape, BufferedImage palette) {
		List<Map.Entry<Integer, Integer>> from = byLuminance(shape), to = byLuminance(palette);
		double all = from.stream().mapToInt(Map.Entry::getValue).sum(), room = to.stream().mapToInt(Map.Entry::getValue).sum();
		Map<Integer, Integer> map = new HashMap<>();
		int before = 0;
		for (Map.Entry<Integer, Integer> e : from) {
			double at = (before + e.getValue() / 2.0) / all * room;
			before += e.getValue();
			int seen = 0;
			for (Map.Entry<Integer, Integer> p : to) {
				seen += p.getValue();
				map.put(e.getKey(), (p.getKey() & 0xFFFFFF) | (e.getKey() & 0xFF000000));
				if (at < seen) break;
			}
		}
		return recolour(shape, map);
	}

	private static List<Map.Entry<Integer, Integer>> byLuminance(BufferedImage image) {
		List<Map.Entry<Integer, Integer>> out = new ArrayList<>(counts(image).entrySet());
		out.sort(Comparator.comparingDouble(e -> 0.299 * ((e.getKey() >> 16) & 0xFF) + 0.587 * ((e.getKey() >> 8) & 0xFF) + 0.114 * (e.getKey() & 0xFF)));
		return out;
	}

	/** The palette with its hue turned by {@code degrees} (palette_swap.py --hue-shift), dark to bright again. */
	static Map<Integer, Integer> hueShift(Map<Integer, Integer> palette, double degrees) {
		Map<Integer, Integer> shifted = new HashMap<>();
		palette.forEach((c, n) -> shifted.merge(hueShift(c, degrees), n, Integer::sum));
		return sorted(shifted);
	}

	private static int hueShift(int c, double degrees) {
		double r = ((c >> 16) & 0xFF) / 255.0, g = ((c >> 8) & 0xFF) / 255.0, b = (c & 0xFF) / 255.0;
		double max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
		if (d == 0) return c;
		double h = max == r ? (g - b) / d : max == g ? 2 + (b - r) / d : 4 + (r - g) / d;
		h = h / 6 + degrees / 360;
		h -= Math.floor(h);
		double s = d / max;
		int i = (int) (h * 6);
		double f = h * 6 - i, p = max * (1 - s), q = max * (1 - s * f), t = max * (1 - s * (1 - f));
		double[] rgb = switch (i % 6) {
			case 0 -> new double[] {max, t, p};
			case 1 -> new double[] {q, max, p};
			case 2 -> new double[] {p, max, t};
			case 3 -> new double[] {p, q, max};
			case 4 -> new double[] {t, p, max};
			default -> new double[] {max, p, q};
		};
		return (c & 0xFF000000) | (int) Math.rint(rgb[0] * 255) << 16 | (int) Math.rint(rgb[1] * 255) << 8 | (int) Math.rint(rgb[2] * 255);
	}

	private static Map<Integer, Integer> sorted(Map<Integer, Integer> palette) {
		Map<Integer, Integer> out = new LinkedHashMap<>();
		palette.entrySet().stream().sorted(Map.Entry.comparingByKey(ORDER)).forEach(e -> out.put(e.getKey(), e.getValue()));
		return out;
	}

	/** The palette without {@code colors} (RGB, each channel at most {@code tolerance} off). */
	static Map<Integer, Integer> without(Map<Integer, Integer> palette, List<Integer> colors, int tolerance) {
		Map<Integer, Integer> out = new LinkedHashMap<>(palette);
		out.keySet().removeIf(c -> colors.stream().anyMatch(x -> Math.abs(((c >> 16) & 0xFF) - ((x >> 16) & 0xFF)) <= tolerance
				&& Math.abs(((c >> 8) & 0xFF) - ((x >> 8) & 0xFF)) <= tolerance && Math.abs((c & 0xFF) - (x & 0xFF)) <= tolerance));
		return out.isEmpty() ? palette : out;
	}

	/** Every pixel times {@code rgb}, as the game tints a block texture. */
	static BufferedImage tint(BufferedImage image, int rgb) {
		BufferedImage out = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++) {
				int c = image.getRGB(x, y), to = c & 0xFF000000;
				for (int shift = 16; shift >= 0; shift -= 8) to |= ((c >> shift) & 0xFF) * ((rgb >> shift) & 0xFF) / 255 << shift;
				out.setRGB(x, y, to);
			}
		return out;
	}
}
