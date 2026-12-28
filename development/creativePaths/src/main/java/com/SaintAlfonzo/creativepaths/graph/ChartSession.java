// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One player's charting walk with the Charting Map (mod-integration #212, design section 4 "Charting"). The server feeds
 * it the player's own position and the path quality there; it keeps the nodes to place in a list and touches the graph
 * only when the walk is finished, so a canceled or refused walk leaves nothing behind. Pure Java, tested headless.
 */
public final class ChartSession {

	public enum Result {
		OK, LOW_QUALITY, OFF_PATH, TOO_SHORT, TOO_LONG;

		public String key() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	/** A block position. */
	public record Point(int x, int y, int z) {
		double distance(Point o) {
			double dx = x - o.x, dy = y - o.y, dz = z - o.z;
			return Math.sqrt(dx * dx + dy * dy + dz * dz);
		}
	}

	/** The rules of one walk, from the config. */
	public record Rules(int spacing, double quality, int maxGap, int minLength, int maxLength) {
	}

	/** Where the walk started: an existing node (id), or a new node at {@code point} (a sign's block or open path). */
	public final long startNode;
	public final Point start;
	public final Rules rules;
	private final List<Point> pending = new ArrayList<>();
	private final List<Float> pendingQuality = new ArrayList<>();
	private Point last;
	private int samples, good;
	private double length, worstGap;

	public ChartSession(long startNode, Point start, Rules rules) {
		this.startNode = startNode;
		this.start = start;
		this.rules = rules;
		this.last = start;
	}

	/**
	 * One sample of the walking player: {@code feet} is the block the player stands in, {@code quality} the share of
	 * path blocks around it. Returns true when a node was placed.
	 */
	public boolean sample(Point feet, float quality) {
		samples++;
		boolean onPath = quality >= rules.quality;
		if (onPath) good++;
		double d = feet.distance(last);
		worstGap = Math.max(worstGap, d);
		if (d < rules.spacing || !onPath) return false;
		pending.add(feet);
		pendingQuality.add(quality);
		length += d;
		last = feet;
		worstGap = 0;
		return true;
	}

	/** Nodes placed so far, in walking order (the start and the end are not in it). */
	public List<Point> pending() {
		return Collections.unmodifiableList(pending);
	}

	public List<Float> pendingQuality() {
		return Collections.unmodifiableList(pendingQuality);
	}

	public Point last() {
		return last;
	}

	public int samples() {
		return samples;
	}

	/** Mean path quality of the walk, 0 to 1 (1 before the first sample). */
	public double quality() {
		return samples == 0 ? 1 : (double) good / samples;
	}

	/**
	 * Judges the walk ending at {@code end}. On OK the last pending node is dropped when it lies closer to the end than
	 * the smallest spacing, so the end does not sit on top of it.
	 */
	public Result finish(Point end) {
		if (samples > 0 && quality() < rules.quality) return Result.LOW_QUALITY;
		double tail = end.distance(last);
		if (Math.max(worstGap, tail) > rules.maxGap) return Result.OFF_PATH;
		double total = length + tail;
		if (total < rules.minLength) return Result.TOO_SHORT;
		if (total > rules.maxLength) return Result.TOO_LONG;
		if (!pending.isEmpty() && tail < PathGraph.MIN_SPACING) {
			pending.remove(pending.size() - 1);
			pendingQuality.remove(pendingQuality.size() - 1);
		}
		return Result.OK;
	}

	public double length() {
		return length;
	}
}
