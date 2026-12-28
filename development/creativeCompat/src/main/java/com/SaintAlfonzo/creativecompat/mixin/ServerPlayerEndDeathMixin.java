// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.death.EndDeath;
import com.SaintAlfonzo.creativecompat.death.KeepScope;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The second half of {@link EndDeath}: the new player takes over from the dead one, {@code restoreFrom} (m_9015_),
 * {@code PlayerEvent.Clone} included. Applied late and required, as {@link LivingEntityEndDeathMixin}.
 */
@Mixin(value = ServerPlayer.class, priority = 2000, remap = false)
public abstract class ServerPlayerEndDeathMixin {

	@Inject(method = "m_9015_", at = @At("HEAD"), require = 1, remap = false)
	private void creativecompat$beforeRestore(ServerPlayer old, boolean alive, CallbackInfo ci) {
		EndDeath.beforeRestore(old);
	}

	@Inject(method = "m_9015_", at = @At("RETURN"), require = 1, remap = false)
	private void creativecompat$afterRestore(ServerPlayer old, boolean alive, CallbackInfo ci) {
		KeepScope.pop();
	}
}
