// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.HashMap;
import java.util.Map;

import com.seibel.distanthorizons.core.multiplayer.config.SessionConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * What a Distant Horizons server tells a player about itself ({@code compat.DhStoredTerrain#tell}). Its own setter merges
 * with the server's setting, so a generator that is off stays off through it. Pseudo: DH may be removed.
 */
@Pseudo
@Mixin(value = SessionConfig.class, remap = false)
public interface DhSessionConfigAccessor {

	/** Values that replace the config file's. */
	@Accessor(value = "values", remap = false)
	HashMap<String, Object> creativecompat$values();

	/** All values as they would be sent. */
	@Invoker(value = "getValues", remap = false)
	Map<String, ?> creativecompat$allValues();
}
