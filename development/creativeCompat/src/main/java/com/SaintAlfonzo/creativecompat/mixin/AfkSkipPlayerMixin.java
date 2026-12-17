// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.afk.AfkTests;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A player in the AFK test holds no chunks, the game's own way for spectators who may not generate chunks
 * ({@code ChunkMap.skipPlayer}; afk/AfkTests, misc-gameplay #11). AfkTests calls {@code ChunkSource.move} on each change.
 */
@Mixin(value = ChunkMap.class, remap = false)
public abstract class AfkSkipPlayerMixin {

	@Inject(method = "m_140329_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$afkSkip(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (AfkTests.skipChunks(player)) cir.setReturnValue(true);
	}
}
