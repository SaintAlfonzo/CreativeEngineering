// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import java.util.function.IntBinaryOperator;

/**
 * The pure arithmetic of timed burns and tool salvage (item_physics.md 9.6.1 R28, plan_item_physics_2.md P5), kept free
 * of Minecraft classes so a plain javac harness can test it.
 */
public final class BurnMath {

	private BurnMath() {}

	/** A burn that has not been touched for this many ticks starts its timer again (ON_FIRE hits come every 20). */
	public static final long TIMER_GAP = 30L;

	/**
	 * Advance a burn timer. {@code state} is {start, last} game time, or {-1, -1} for a fresh one; it is updated in
	 * place. Returns true once {@code delay} ticks have passed since the start.
	 */
	public static boolean timerDone(long[] state, long now, long delay) {
		if (state[0] < 0 || now - state[1] > TIMER_GAP || now < state[1]) state[0] = now;
		state[1] = now;
		return now - state[0] >= delay;
	}

	/**
	 * Salvage of one tool. {@code units}: material count in the tool's crafting recipe; {@code damage} and
	 * {@code maxDamage} its durability ({@code maxDamage <= 0} = not damageable, counted as full). Returns
	 * {material, nuggets}: full = units; below full = units - 1; 2/3 or below = 1; below 1/3 = 1 to 3 nuggets; a 1-unit
	 * tool below full goes straight to the nugget step. {@code rand.applyAsInt(min, max)} rolls an inclusive range.
	 */
	public static int[] salvage(int units, int damage, int maxDamage, IntBinaryOperator rand) {
		units = Math.max(1, units);
		if (maxDamage <= 0 || damage <= 0) return new int[] { units, 0 };
		double left = (double) (maxDamage - Math.min(damage, maxDamage)) / maxDamage;
		if (units > 1 && left >= 1.0 / 3.0) {
			if (left > 2.0 / 3.0) return new int[] { units - 1, 0 };
			return new int[] { 1, 0 };
		}
		return new int[] { 0, rand.applyAsInt(1, 3) };
	}

	/** Sum of {@code count} rolls of {@code rand(min, max)}. */
	public static int rollEach(int count, int min, int max, IntBinaryOperator rand) {
		int total = 0;
		for (int n = 0; n < count; n++) total += rand.applyAsInt(min, max);
		return total;
	}
}
