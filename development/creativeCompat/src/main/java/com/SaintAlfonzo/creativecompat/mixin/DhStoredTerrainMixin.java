// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.function.Consumer;

import com.SaintAlfonzo.creativecompat.compat.DhStoredTerrain;
import com.seibel.distanthorizons.core.level.AbstractDhServerLevel;
import com.seibel.distanthorizons.core.multiplayer.server.ServerPlayerStateManager;
import com.seibel.distanthorizons.core.network.messages.fullData.FullDataSourceRequestMessage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Requests for distant terrain in a dimension whose stored terrain is sent are answered by {@link DhStoredTerrain#answer};
 * the first handler registered here is the one for those requests. All others go to DH as before.
 */
@Pseudo
@Mixin(value = AbstractDhServerLevel.class, remap = false)
public abstract class DhStoredTerrainMixin {

	@Shadow
	@Final
	protected ServerPlayerStateManager serverPlayerStateManager;

	@ModifyArg(method = "registerNetworkHandlers", index = 1, remap = false, require = 1, at = @At(value = "INVOKE", ordinal = 0, remap = false,
			target = "Lcom/seibel/distanthorizons/core/network/session/NetworkSession;registerHandler(Ljava/lang/Class;Ljava/util/function/Consumer;)V"))
	private Consumer<Object> creativecompat$sendStoredTerrain(Consumer<Object> own) {
		return message -> {
			if (message instanceof FullDataSourceRequestMessage request
					&& DhStoredTerrain.answer((AbstractDhServerLevel) (Object) this, serverPlayerStateManager, request)) return;
			own.accept(message);
		};
	}
}
