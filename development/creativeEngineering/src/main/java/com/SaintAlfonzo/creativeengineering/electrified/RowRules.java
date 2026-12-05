// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.function.IntFunction;

/** The rules of electrified rows as plain Java, checked by {@code tools/test_electrified.sh}. */
public final class RowRules {

	/** What a row does: carries power, has none, or is interrupted by an open door, trapdoor or gate. */
	public enum Circuit { LIVE, DEAD, BROKEN }

	private RowRules() {}

	/** Blocks from index 0 on that are all the metal of index 0 (null = not a conductor), at most {@code max}. */
	public static int length(IntFunction<String> metalAt, int max) {
		String metal = metalAt.apply(0);
		if (metal == null) return 0;
		int n = 1;
		while (n < max && metal.equals(metalAt.apply(n))) n++;
		return n;
	}

	public static Circuit circuit(boolean closed, int poweredEnds) {
		return !closed ? Circuit.BROKEN : poweredEnds > 0 ? Circuit.LIVE : Circuit.DEAD;
	}

	/** Sides and bottom shock with one powered end; the top needs both. */
	public static boolean topShocks(Circuit circuit, int poweredEnds) {
		return circuit == Circuit.LIVE && poweredEnds >= 2;
	}

	/** Part of the energy a pylon of {@code blocks} loses: the wire loss of its tier per 16 blocks, averaged over it. */
	public static double pylonLoss(double lossPer16, int blocks) {
		return lossPer16 * blocks / 2 / 16;
	}

	/** Place of a pylon block in its pylon, from the block below (-1 when that is no pylon of the same tier). */
	public static int pylonIndex(int below, int max) {
		return below < 0 || below + 1 >= max ? 0 : below + 1;
	}
}
