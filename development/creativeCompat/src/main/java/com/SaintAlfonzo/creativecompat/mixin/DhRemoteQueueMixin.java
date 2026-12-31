// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.AnsweredSections;
import com.seibel.distanthorizons.core.generation.queues.RemoteWorldRetrievalQueue;
import com.seibel.distanthorizons.core.level.DhClientLevel;
import com.seibel.distanthorizons.core.multiplayer.client.AbstractFullDataNetworkRequestQueue;
import com.seibel.distanthorizons.core.multiplayer.client.ClientNetworkState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A section the server answered for in the last ten minutes is not asked for ({@link AnsweredSections}). */
@Pseudo
@Mixin(value = RemoteWorldRetrievalQueue.class, remap = false)
public abstract class DhRemoteQueueMixin extends AbstractFullDataNetworkRequestQueue {

	private DhRemoteQueueMixin(ClientNetworkState networkState, DhClientLevel level) {
		super(networkState, level, false, null);
	}

	@Inject(method = "isRetrievalAllowed", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$askedAlready(long pos, CallbackInfoReturnable<Boolean> cir) {
		if (AnsweredSections.CLIENT.has(level.getLevelWrapper().getDhIdentifier(), pos, System.currentTimeMillis())) cir.setReturnValue(false);
	}
}
