// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Supplementaries' Altimeter models per dimension, built from the item atlas and never dropped by the mod itself. */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.client.renderers.items.AltimeterItemRenderer", remap = false)
public interface AltimeterModelCacheAccessor {

	@Accessor(value = "MODEL_CACHE", remap = false)
	static Map<?, ?> creativecompat$models() {
		throw new AssertionError();
	}
}
