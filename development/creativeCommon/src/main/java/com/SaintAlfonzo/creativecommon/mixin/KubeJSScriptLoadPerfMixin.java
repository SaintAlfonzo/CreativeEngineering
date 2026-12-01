// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import dev.latvian.mods.kubejs.script.ScriptFile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T5 perf hook (perf.md 3.9): one event per KubeJS script file evaluated (ScriptFile.load), with its script type, pack
 * and file. A file that throws is reported by KubeJS itself and gets no event.
 */
@Mixin(value = ScriptFile.class, remap = false)
public abstract class KubeJSScriptLoadPerfMixin {
	@Unique
	private long creativecommon$loadStart;

	@Inject(method = "load", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfScriptStart(CallbackInfo ci) {
		creativecommon$loadStart = PerfLoad.scriptsOn() ? System.nanoTime() : 0L;
	}

	@Inject(method = "load", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfScriptEnd(CallbackInfo ci) {
		long start = creativecommon$loadStart;
		if (start == 0L) return;
		creativecommon$loadStart = 0L;
		ScriptFile f = (ScriptFile) (Object) this;
		PerfLoad.scriptLoaded(f.pack.manager.scriptType.name, f.info.pack.namespace, f.info.location,
				System.nanoTime() - start, false);
	}
}
