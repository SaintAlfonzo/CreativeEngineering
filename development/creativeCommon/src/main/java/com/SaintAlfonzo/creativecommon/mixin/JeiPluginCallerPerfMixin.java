// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import mezz.jei.api.IModPlugin;
import mezz.jei.library.load.PluginCaller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.function.Consumer;

/**
 * T5 perf hook (perf.md 3.9): JEI 11's per-plugin calls (PluginCaller.callOnPlugins(title, plugins, func)); the
 * function is wrapped so each plugin's call is timed with the step title and the plugin uid.
 */
@Mixin(value = PluginCaller.class, remap = false)
public abstract class JeiPluginCallerPerfMixin {
	@ModifyVariable(method = "callOnPlugins", remap = false, require = 0, at = @At("HEAD"), argsOnly = true)
	private static Consumer<IModPlugin> creativecommon$perfJeiPlugins(Consumer<IModPlugin> func, String title,
			List<IModPlugin> plugins, Consumer<IModPlugin> original) {
		return PerfLoad.jeiPlugins(title, func, p -> String.valueOf(p.getPluginUid()));
	}
}
