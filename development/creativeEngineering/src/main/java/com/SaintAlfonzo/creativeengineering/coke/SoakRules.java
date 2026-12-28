// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.coke;

/**
 * How sawdust soaks up creosote in the coke oven's container slot ({@code sawmill-and-components #17}). Plain Java, no
 * game classes (tools/test_sawdust_soak.sh).
 */
public final class SoakRules {

	/** Creosote one sawdust holds, in mB; at this much it is Creosote Soaked Sawdust. */
	public static final int FULL = 50;

	private SoakRules() {}

	/** One tick: {@code drain} mB leave the tank; {@code done}: one sawdust of the stack leaves the slot, soaked. */
	public record Step(int drain, boolean done) {
		static final Step NONE = new Step(0, false);
	}

	/**
	 * The next step for {@code count} sawdust that hold {@code held} mB each. A sawdust is finished only when the soaked one
	 * fits the output slot ({@code room}). A single sawdust takes what there is and keeps it; a stack waits until the tank
	 * can fill one of it, because half full ones would not stack.
	 */
	public static Step step(int tank, int held, int count, boolean room) {
		if (tank <= 0 || count <= 0) return Step.NONE;
		int need = Math.max(0, FULL - Math.max(0, held));
		if (tank >= need) return room ? new Step(need, true) : Step.NONE;
		return count == 1 ? new Step(tank, false) : Step.NONE;
	}
}
