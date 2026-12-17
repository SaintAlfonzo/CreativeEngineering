// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ReadyChunks;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The server pauses a player's own tick while the land they stand in is still generating, as the client does
 * ({@code LocalPlayer.tick} needs its chunk). Without it the first block read of the tick (fluids, temperature, inside
 * blocks) makes the whole server wait for that chunk. Movement packets, chat and menus go on.
 */
@Mixin(value = ServerPlayer.class, remap = false)
public abstract class ReadyChunkPlayerTickMixin {

	@Inject(method = "m_9240_", remap = false, require = 1, cancellable = true, at = @At("HEAD")) // doTick
	private void creativecompat$waitForLand(CallbackInfo ci) {
		if (ReadyChunks.pausesTick((ServerPlayer) (Object) this)) ci.cancel();
	}
}
