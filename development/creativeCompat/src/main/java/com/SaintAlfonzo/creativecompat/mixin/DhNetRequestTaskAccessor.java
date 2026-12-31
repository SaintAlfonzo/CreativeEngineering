// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** One section a game waits for ({@link DhRemoteAnswerMixin}); the class is closed to other packages. */
@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.core.multiplayer.client.AbstractFullDataNetworkRequestQueue$NetRequestTask", remap = false)
public interface DhNetRequestTaskAccessor {

	@Accessor(value = "pos", remap = false)
	long creativecompat$pos();

	@Accessor(value = "future", remap = false)
	CompletableFuture<?> creativecompat$future();
}
