// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.function.IntFunction;

/** The rules of electrified rows as plain Java, checked by {@code tools/test_electrified.sh}. */
public final class RowRules {

	/**
	 * What a row block does: carries power, has none (no end of the row powered), or is cut off from the powered end by an
	 * open hinged block (R102).
	 */
	public enum Part { LIVE, DEAD, CUT }

	/**
	 * Makeup of one row block (R102), baked when the row is made and on any block change in it: conducts (closed, or not
	 * hinged), open and hinged on the start side (index 0 side) or the far side, or open and double hinged (a fence gate or
	 * center-folding door: live only when both sides are).
	 */
	public static final byte CONDUCT = 0, HINGE_START = 1, HINGE_FAR = 2, DOUBLE = 3;

	private static final byte START = 1, FAR = 2;

	/**
	 * The power of each block of a row, index 0 next to the start end: its part, and which ends reach it (bits: 1 start,
	 * 2 far), powered or not.
	 */
	public record Flow(Part[] parts, byte[] reach, boolean startPowered, boolean farPowered) {
		public Part part(int i) {
			return parts[i];
		}

		/** Powered ends that feed block {@code i}: 0 to 2. A live double-hinged block has both. */
		public int feeds(int i) {
			if (parts[i] != Part.LIVE) return 0;
			return (fromStart(i) && startPowered ? 1 : 0) + (fromFar(i) && farPowered ? 1 : 0);
		}

		public boolean fromStart(int i) {
			return (reach[i] & START) != 0;
		}

		public boolean fromFar(int i) {
			return (reach[i] & FAR) != 0;
		}

		public boolean anyLive() {
			for (Part p : parts) if (p == Part.LIVE) return true;
			return false;
		}
	}

	private RowRules() {}

	/** Blocks from index 0 on that are all the metal of index 0 (null = not a conductor), at most {@code max}. */
	public static int length(IntFunction<String> metalAt, int max) {
		String metal = metalAt.apply(0);
		if (metal == null) return 0;
		int n = 1;
		while (n < max && metal.equals(metalAt.apply(n))) n++;
		return n;
	}

	/** True when a block of makeup {@code kind} joins the block or end next to it on its start side. */
	private static boolean joinsStart(byte kind) {
		return kind == CONDUCT || kind == HINGE_START;
	}

	private static boolean joinsFar(byte kind) {
		return kind == CONDUCT || kind == HINGE_FAR;
	}

	/**
	 * The power along a row of {@code makeup} (R102). Each end feeds the blocks it reaches through joined faces: an open
	 * door or trapdoor keeps the face on its hinge side and loses the other, so the hinge side takes that end's potential and
	 * the far side is cut unless its own end is powered. A double-hinged block joins neither side: live when both of its
	 * sides are. Closed blocks join both faces.
	 */
	public static Flow flow(byte[] makeup, boolean startPowered, boolean farPowered) {
		int n = makeup.length;
		byte[] reach = new byte[n];
		for (int i = 0; i < n && joinsStart(makeup[i]); i++) {
			reach[i] |= START;
			if (!joinsFar(makeup[i])) break;
		}
		for (int i = n - 1; i >= 0 && joinsFar(makeup[i]); i--) {
			reach[i] |= FAR;
			if (!joinsStart(makeup[i])) break;
		}
		boolean any = startPowered || farPowered;
		Part[] parts = new Part[n];
		for (int i = 0; i < n; i++) {
			if (makeup[i] == DOUBLE) continue;
			boolean live = (reach[i] & START) != 0 && startPowered || (reach[i] & FAR) != 0 && farPowered;
			parts[i] = live ? Part.LIVE : any ? Part.CUT : Part.DEAD;
		}
		for (int i = 0; i < n; i++) {
			if (makeup[i] != DOUBLE) continue;
			boolean left = i == 0 ? startPowered : joinsFar(makeup[i - 1]) && parts[i - 1] == Part.LIVE;
			boolean right = i == n - 1 ? farPowered : joinsStart(makeup[i + 1]) && parts[i + 1] == Part.LIVE;
			reach[i] = START | FAR;
			parts[i] = left && right ? Part.LIVE : any ? Part.CUT : Part.DEAD;
		}
		return new Flow(parts, reach, startPowered, farPowered);
	}

	/**
	 * Makeup of an open hinged block from its closed and open outline along the row axis (block coordinates 0 to 1): the
	 * hinge is where the two overlap. Overlap toward the start side = {@link #HINGE_START}, toward the far side =
	 * {@link #HINGE_FAR}, across the middle (a hinge along the row, which still joins both sides) = {@link #CONDUCT}; no
	 * overlap = {@link #DOUBLE}.
	 */
	public static byte hinge(double closedMin, double closedMax, double openMin, double openMax) {
		double lo = Math.max(closedMin, openMin), hi = Math.min(closedMax, openMax);
		if (lo > hi + 1e-6) return DOUBLE;
		double center = (lo + hi) / 2;
		return center < 0.5 - 1e-3 ? HINGE_START : center > 0.5 + 1e-3 ? HINGE_FAR : CONDUCT;
	}

	/**
	 * R104: a fence gate whose fence line crosses the row stops it. Axes as 0 x, 1 y, 2 z; a gate faces perpendicular to its
	 * fence line, so it is parallel to a horizontal row when it faces across it. A vertical row always crosses a gate's
	 * (horizontal) fence line.
	 */
	public static boolean gateAcross(int gateFacingAxis, int rowAxis) {
		return rowAxis == 1 || gateFacingAxis == rowAxis;
	}

	/** Sides and bottom shock when the block is live; the top needs both ends feeding it. */
	public static boolean topShocks(Part part, int feeds) {
		return part == Part.LIVE && feeds >= 2;
	}

	/**
	 * True when a hand reaching a row block shocks (R97): mining needs the block live; using the block or placing against it
	 * needs the clicked part live, so the top face needs both ends feeding it.
	 */
	public static boolean handShocks(boolean rightClick, boolean topFace, Part part, int feeds) {
		if (part != Part.LIVE) return false;
		return !rightClick || !topFace || topShocks(part, feeds);
	}

	/**
	/**
	 * Damage of a touch: {@code full} when the sources hold at least the wire's transfer rate, less in proportion below it.
	 * Immersive Engineering's ShockingWire.getDamageAmount: factor * min(available, rate) / rate * 8.
	 */
	public static double damage(double full, double available, int rate) {
		if (rate <= 0) return available > 0 ? full : 0;
		return full * Math.max(0, Math.min(available, rate)) / rate;
	}

	/** Push of a live side or bottom, as Immersive Engineering's live wires: a tenth of the damage, up to 12 (R88). */
	public static double push(double damage) {
		return Math.min(12, Math.max(0, damage) / 10);
	}

	/** Place of a pylon block in its pylon, from the block before it on the axis (-1 when that is no pylon of the same tier and axis). */
	public static int pylonIndex(int below, int max) {
		return below < 0 || below + 1 >= max ? 0 : below + 1;
	}
}
