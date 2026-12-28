// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.death.KeepScope;
import de.maxhenkel.corpse.corelib.death.PlayerDeathEvent;
import de.maxhenkel.corpse.events.DeathEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No empty corpse and no death file for a player who keeps everything ({@code death.EndDeath}). Leftovers still get one. */
@Mixin(value = DeathEvents.class, remap = false)
public abstract class CorpseEndDeathMixin {

	@Inject(method = "playerDeath", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$nothingToKeep(PlayerDeathEvent event, CallbackInfo ci) {
		if (KeepScope.keeping() && event.getDeath().getAllItems().isEmpty()) ci.cancel();
	}
}
