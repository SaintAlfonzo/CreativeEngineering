// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * The numbers of roofs and rooms (feature_writeup/design_temperature_rooms.md, row temperature #136). Pure, so
 * tools/temperature_test can run it; {@link Rooms} finds the rooms and their sources.
 */
public final class RoomRules {

	private RoomRules() {}

	/** {@code v} moved {@code levels} levels toward comfortable's middle, never past it. */
	public static double comfort(double v, double levels, TempParams p) {
		double c = TempScale.comfortableCenter(p), a = Math.max(0, levels) * p.levelPoints;
		return v < c ? Math.min(c, v + a) : Math.max(c, v - a);
	}

	/** Share of a source's worth that reaches a room of {@code air} blocks: all up to {@code full} blocks, then less. */
	public static double spread(int air, double full) {
		return air <= full || air <= 0 ? 1 : full / air;
	}

	/**
	 * Steps of a room's sources on the room value {@code v}: the warming ones add up, never past the warmest one's own
	 * temperature, the cooling ones the same way down.
	 *
	 * @param worth points each source adds (negative cools), already spread over the room
	 * @param cap   each source's own temperature
	 */
	public static double heat(double v, double[] worth, double[] cap, int count) {
		double up = 0, down = 0, warmest = v, coldest = v;
		for (int i = 0; i < count; i++) {
			if (worth[i] > 0 && cap[i] > v) {
				up += worth[i];
				warmest = Math.max(warmest, cap[i]);
			} else if (worth[i] < 0 && cap[i] < v) {
				down -= worth[i];
				coldest = Math.min(coldest, cap[i]);
			}
		}
		return Math.min(up, warmest - v) - Math.min(down, v - coldest);
	}

	/** A room's value: outside pulled toward comfortable, its sources, then the exchange with outside. */
	public static double room(double outside, double[] worth, double[] cap, int count, TempParams p, HeatParams h) {
		double v = comfort(outside, h.roomLevels, p);
		v += heat(v, worth, cap, count);
		return v + (outside - v) * h.roomExchange;
	}
}
