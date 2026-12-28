// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

/**
 * The snow layer count a Snow! Real Magic snow-holding block (fence, wall, gate, slab, stairs) holds, on its render
 * options ({@code SnowBlockEntity.Options}), ruling CS-39 ({@code mod-integration #163}). 0 means SRM's own amount (one
 * layer where snow can lie). Added by {@code mixin.SrmLookOptionsMixin}, saved and synced by
 * {@code mixin.SrmLookSaveMixin}, read through {@link SrmHeldSnow}.
 */
public interface SrmHeldLayers {

	int creativeatmosphere$heldLayers();

	void creativeatmosphere$setHeldLayers(int layers);
}
