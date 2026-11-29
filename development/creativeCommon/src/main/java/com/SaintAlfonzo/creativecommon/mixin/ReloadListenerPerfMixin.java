// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleReloadInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.Executor;

/**
 * T5 perf hook (perf.md 3.9): per reload listener prepare and apply time. In SimpleReloadInstance's constructor each
 * listener gets its background and game-thread executors through StateFactory.create (m_10863_); both are wrapped
 * to time the listener's tasks (the same idea as vanilla's ProfiledReloadInstance). The listener itself is not
 * replaced, so code that checks listener classes is unaffected. One event per listener when the reload is done.
 */
@Mixin(value = SimpleReloadInstance.class, remap = false)
public abstract class ReloadListenerPerfMixin {
	private static final String CREATE = "Lnet/minecraft/server/packs/resources/SimpleReloadInstance$StateFactory;m_10863_("
			+ "Lnet/minecraft/server/packs/resources/PreparableReloadListener$PreparationBarrier;"
			+ "Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/server/packs/resources/PreparableReloadListener;"
			+ "Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;";

	@ModifyArg(method = "<init>", remap = false, require = 0, index = 3, at = @At(value = "INVOKE", target = CREATE, remap = false))
	private Executor creativecommon$perfPrepare(PreparableReloadListener.PreparationBarrier barrier, ResourceManager rm,
			PreparableReloadListener listener, Executor background, Executor game) {
		return PerfLoad.prepareExecutor(listener, listener.getName(), background);
	}

	@ModifyArg(method = "<init>", remap = false, require = 0, index = 4, at = @At(value = "INVOKE", target = CREATE, remap = false))
	private Executor creativecommon$perfApply(PreparableReloadListener.PreparationBarrier barrier, ResourceManager rm,
			PreparableReloadListener listener, Executor background, Executor game) {
		return PerfLoad.applyExecutor(listener, listener.getName(), game);
	}

	@Inject(method = "<init>", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfReloadCreated(CallbackInfo ci) {
		PerfLoad.reloadCreated(((ReloadInstance) (Object) this).done());
	}
}
