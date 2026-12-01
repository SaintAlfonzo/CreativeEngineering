// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFunctions;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.ServerFunctionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** T2 perf hook (perf.md 3.8): datapack functions per outermost function (ServerFunctionManager.execute, m_179960_). */
@Mixin(value = ServerFunctionManager.class, remap = false)
public abstract class FunctionPerfMixin {
	@Inject(method = "m_179960_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfFunctionStart(CommandFunction function, CommandSourceStack source,
			ServerFunctionManager.TraceCallbacks tracer, CallbackInfoReturnable<Integer> cir) {
		PerfFunctions.functionStart(function);
	}

	@Inject(method = "m_179960_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfFunctionEnd(CommandFunction function, CommandSourceStack source,
			ServerFunctionManager.TraceCallbacks tracer, CallbackInfoReturnable<Integer> cir) {
		PerfFunctions.functionEnd(function, cir.getReturnValueI());
	}
}
