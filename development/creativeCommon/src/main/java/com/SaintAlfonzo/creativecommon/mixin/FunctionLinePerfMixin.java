// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFunctions;
import net.minecraft.commands.CommandFunction;
import net.minecraft.server.ServerFunctionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Deque;

/** T2 deep perf hook (perf.md 3.8): one queued function command (ServerFunctionManager.QueuedCommand.execute, m_179985_). */
@Mixin(value = ServerFunctionManager.QueuedCommand.class, remap = false)
public abstract class FunctionLinePerfMixin {
	@Shadow(remap = false) @Final private CommandFunction.Entry f_136134_;

	@Inject(method = "m_179985_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfLineStart(ServerFunctionManager manager, Deque<ServerFunctionManager.QueuedCommand> queue,
			int limit, ServerFunctionManager.TraceCallbacks tracer, CallbackInfo ci) {
		PerfFunctions.lineStart(this);
	}

	@Inject(method = "m_179985_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfLineEnd(ServerFunctionManager manager, Deque<ServerFunctionManager.QueuedCommand> queue,
			int limit, ServerFunctionManager.TraceCallbacks tracer, CallbackInfo ci) {
		PerfFunctions.lineEnd(this, f_136134_);
	}
}
