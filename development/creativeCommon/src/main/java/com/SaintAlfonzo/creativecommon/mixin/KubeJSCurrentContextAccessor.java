package com.SaintAlfonzo.creativecommon.mixin;

import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.rhino.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** KubeJS's slot per thread for the script load made last on it, for {@code client.ScriptContextRelease}. */
@Mixin(value = ScriptManager.class, remap = false)
public interface KubeJSCurrentContextAccessor {

	@Accessor(value = "CURRENT_CONTEXT", remap = false)
	static ThreadLocal<Context> creativecommon$currentContext() {
		throw new AssertionError();
	}
}
