// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.concurrent.Semaphore;

import com.SaintAlfonzo.creativecompat.compat.AnsweredSections;
import com.seibel.distanthorizons.core.generation.queues.RemoteWorldRetrievalQueue;
import com.seibel.distanthorizons.core.level.DhClientLevel;
import com.seibel.distanthorizons.core.multiplayer.client.AbstractFullDataNetworkRequestQueue;
import com.seibel.distanthorizons.core.multiplayer.client.ClientNetworkState;
import com.seibel.distanthorizons.core.network.exceptions.RequestRejectedException;
import com.seibel.distanthorizons.core.network.messages.fullData.FullDataSourceResponseMessage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The server's answers about distant terrain are remembered ({@link AnsweredSections}). A refusal ends the request as DH
 * ends a canceled one, without its error in the log. A section that came is remembered while the server sends full chunks
 * only: it may be stored there in part, which DH takes for missing.
 */
@Pseudo
@Mixin(value = AbstractFullDataNetworkRequestQueue.class, remap = false)
public abstract class DhRemoteAnswerMixin {

	@Shadow
	@Final
	public ClientNetworkState networkState;
	@Shadow
	@Final
	protected DhClientLevel level;
	@Shadow
	@Final
	private Semaphore pendingTasksSemaphore;

	@Inject(method = "handleNetResponse", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$remember(@Coerce Object request, FullDataSourceResponseMessage response, Throwable refusal, CallbackInfo ci) {
		if (!((Object) this instanceof RemoteWorldRetrievalQueue)) return;
		DhNetRequestTaskAccessor task = (DhNetRequestTaskAccessor) request;
		boolean refused = refusal instanceof RequestRejectedException;
		if (!refused && (refusal != null || networkState.sessionConfig.getGeneratorPlan().surfaceGenEnabled)) return;
		AnsweredSections.CLIENT.add(level.getLevelWrapper().getDhIdentifier(), task.creativecompat$pos(), System.currentTimeMillis());
		if (!refused) return;
		pendingTasksSemaphore.release();
		task.creativecompat$future().cancel(false);
		ci.cancel();
	}
}
