// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

/**
 * Layer math of Supplementaries jars ({@link JarMixing}): a jar has a number of layers (slots); most items take a layer
 * each, dusts share one ({@code items/jars #2}). Plain Java, no game classes (tools/test_jar_layers.sh).
 */
public final class JarLayers {

	private JarLayers() {}

	/** {@code count} items of one kind in one slot. */
	public record Layer<T>(T item, int count) {}

	/** Items a jar holds. */
	public static int capacity(int slots, int perLayer) {
		return slots * Math.max(1, perLayer);
	}

	/** Filled layers for {@code total} items: a started layer counts, never more than {@code slots}. */
	public static int level(int total, int perLayer, int slots) {
		int per = Math.max(1, perLayer);
		return Math.min(slots, (Math.max(0, total) + per - 1) / per);
	}

	/**
	 * Packs the contents from the bottom, keeping their order: neighbors of one kind share a layer up to
	 * {@code perLayer}. When that needs more than {@code slots} layers (the layer size was lowered, or its tag is not
	 * loaded yet), every kind goes into one layer with its whole count, so nothing is lost; there are never more kinds
	 * than slots they came from.
	 */
	public static <T> List<Layer<T>> pack(List<Layer<T>> contents, BiPredicate<T, T> same, ToIntFunction<T> perLayer, int slots) {
		List<Layer<T>> out = new ArrayList<>();
		for (Layer<T> l : contents) {
			int cap = Math.max(1, perLayer.applyAsInt(l.item()));
			int left = l.count();
			while (left > 0) {
				Layer<T> top = out.isEmpty() ? null : out.get(out.size() - 1);
				if (top != null && top.count() < cap && same.test(top.item(), l.item())) {
					int n = Math.min(left, cap - top.count());
					out.set(out.size() - 1, new Layer<>(top.item(), top.count() + n));
					left -= n;
				} else {
					int n = Math.min(left, cap);
					out.add(new Layer<>(l.item(), n));
					left -= n;
				}
			}
		}
		return out.size() <= slots ? out : byKind(out, same);
	}

	private static <T> List<Layer<T>> byKind(List<Layer<T>> layers, BiPredicate<T, T> same) {
		List<Layer<T>> kinds = new ArrayList<>();
		for (Layer<T> l : layers) {
			int at = -1;
			for (int i = 0; i < kinds.size() && at < 0; i++) {
				if (same.test(kinds.get(i).item(), l.item())) at = i;
			}
			if (at < 0) kinds.add(l);
			else kinds.set(at, new Layer<>(kinds.get(at).item(), kinds.get(at).count() + l.count()));
		}
		return kinds;
	}

	/**
	 * The largest fully opaque square of a sprite, as {x, y, size}, the one nearest the center when several are as
	 * large; {0, 0, 0} when no pixel is opaque. Dust is drawn with this part of its item texture.
	 */
	public static int[] opaqueSquare(boolean[][] opaque) {
		int h = opaque.length;
		int w = h == 0 ? 0 : opaque[0].length;
		int[][] size = new int[h][w]; // largest square whose lower right corner is here
		int[] best = {0, 0, 0};
		double bestOff = Double.MAX_VALUE;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				if (!opaque[y][x]) continue;
				size[y][x] = x == 0 || y == 0 ? 1
						: 1 + Math.min(size[y - 1][x - 1], Math.min(size[y - 1][x], size[y][x - 1]));
				int s = size[y][x];
				double off = Math.abs(x + 1 - s / 2.0 - w / 2.0) + Math.abs(y + 1 - s / 2.0 - h / 2.0);
				if (s > best[2] || s == best[2] && off < bestOff) {
					best = new int[] {x + 1 - s, y + 1 - s, s};
					bestOff = off;
				}
			}
		}
		return best;
	}
}
