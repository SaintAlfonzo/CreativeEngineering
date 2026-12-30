// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair;

/** Sets a server player's "changing dimension" flag, which makes it invulnerable (mixin {@code ServerPlayerDimensionMixin}). */
public interface DimensionFlag {
	void creativeatmosphere$setChangingDimension(boolean value);
}
