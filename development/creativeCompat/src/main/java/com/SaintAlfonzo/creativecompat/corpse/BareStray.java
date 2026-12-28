// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.corpse;

/**
 * A stray risen from a frozen corpse: drawn without its clothes (snow drifts, biomes #21; plan_cold_sweat.md 2.8
 * "bow-less/clothless stray"). Added to {@code Stray} by {@code mixin/StrayBareMixin} as a synced, saved flag; the
 * client's clothing layer skips it ({@code mixin/StrayClothingBareMixin}). Both applied only with the Corpse mod.
 */
public interface BareStray {
	boolean creativecompat$bare();

	void creativecompat$setBare(boolean bare);
}
