// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

/** How a framed metal door or trapdoor opens (plan CF28, CF33, CF37): the behavior of the metal door it is made with. */
public enum Metal {
	/** Redstone only, closes a while after the signal ends. */
	EXPOSED(10),
	WEATHERED(20),
	/** Redstone only, each new signal flips it. */
	RUSTED(0),
	/** By hand; a signal locks it and never moves it. */
	GOLD(0),
	/** By hand while it has a signal; the signal alone never moves it. */
	SILVER(0),
	/** After three quick clicks, no redstone. */
	LEAD(20),
	/** By hand or signal, closes by itself. */
	TOOTH(20),
	/** By hand, with the key it is locked to; no redstone. */
	NETHERITE(0);

	/** Ticks until it closes, or until started clicks are forgotten. */
	public final int delay;

	Metal(int delay) {
		this.delay = delay;
	}

	public boolean late() {
		return this == EXPOSED || this == WEATHERED;
	}
}
