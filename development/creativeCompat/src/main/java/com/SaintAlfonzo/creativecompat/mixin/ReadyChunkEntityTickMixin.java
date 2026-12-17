// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ReadyChunks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The second half of {@link ReadyChunkPlayerTickMixin}: the level's own tick of a player ({@code ServerPlayer.tick}), where
 * other mods look up structures at the player's feet (YUNG's Better Desert Temples) and would wait for unfinished land.
 * Stopped in the level, before any of their injections.
 */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class ReadyChunkEntityTickMixin {

	@Inject(method = "m_8647_", remap = false, require = 1, cancellable = true, at = @At("HEAD")) // tickNonPassenger
	private void creativecompat$waitForLand(Entity entity, CallbackInfo ci) {
		if (entity instanceof ServerPlayer player && ReadyChunks.pausesTick(player)) ci.cancel();
	}
}
