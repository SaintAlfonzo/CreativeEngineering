// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.graph;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * A Via Romana 1.1.3 sign link, read from the sign's block entity data ({@code linkedSign}, {@code linkedSignTop},
 * {@code linkedSignBottom}): Base64 of {@code px%py%pz%x%y%z%key}, numbers as text with decimals. Only checked values
 * become a dashed edge; the original data stays in place.
 *
 * @param from the position the link was made from
 * @param to   the linked sign
 */
public record OldLink(double[] from, double[] to, String key) {

	/** Farthest link accepted, in blocks along x and z. */
	public static final double MAX_RANGE = 30_000_000;

	/** The link, or null when the data is not six numbers within world height and range. */
	public static OldLink parse(String data, int minY, int maxY) {
		if (data == null || data.isEmpty()) return null;
		String text;
		try {
			text = new String(Base64.getDecoder().decode(data.trim()), StandardCharsets.UTF_8);
		} catch (IllegalArgumentException e) {
			return null;
		}
		String[] parts = text.split("%", 7);
		if (parts.length < 6) return null;
		double[] v = new double[6];
		for (int i = 0; i < 6; i++) {
			try {
				v[i] = Double.parseDouble(parts[i].trim());
			} catch (NumberFormatException e) {
				return null;
			}
			if (!Double.isFinite(v[i])) return null;
		}
		for (int i = 0; i < 6; i += 3) {
			if (Math.abs(v[i]) > MAX_RANGE || Math.abs(v[i + 2]) > MAX_RANGE) return null;
			if (v[i + 1] < minY || v[i + 1] > maxY) return null;
		}
		return new OldLink(new double[] {v[0], v[1], v[2]}, new double[] {v[3], v[4], v[5]}, parts.length > 6 ? parts[6] : "");
	}

	public static String encode(double[] from, double[] to, String key) {
		String text = from[0] + "%" + from[1] + "%" + from[2] + "%" + to[0] + "%" + to[1] + "%" + to[2] + "%" + key;
		return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
	}
}
