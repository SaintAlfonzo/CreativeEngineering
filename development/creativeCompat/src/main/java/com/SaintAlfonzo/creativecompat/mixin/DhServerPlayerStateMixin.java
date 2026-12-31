// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Objects;

import com.SaintAlfonzo.creativecompat.compat.DhStoredTerrain;
import com.SaintAlfonzo.creativecompat.compat.StoredTerrainRules;
import com.seibel.distanthorizons.core.multiplayer.config.SessionConfig;
import com.seibel.distanthorizons.core.multiplayer.server.ServerPlayerState;
import com.seibel.distanthorizons.core.network.messages.AbstractNetworkMessage;
import com.seibel.distanthorizons.core.network.messages.base.SessionConfigMessage;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IServerPlayerWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A player in a dimension whose stored terrain is sent ({@link DhStoredTerrain}) is told that the server's generator makes
 * full chunks there, so their game asks; in any other dimension they are told what DH tells. DH has one answer for all
 * dimensions and sends it at login and when a setting changes, so it is sent again after a change of dimension.
 */
@Pseudo
@Mixin(value = ServerPlayerState.class, remap = false)
public abstract class DhServerPlayerStateMixin implements DhStoredTerrain.Told {

	/** The area the last message was about, null for DH's own answer. */
	@Unique
	private volatile StoredTerrainRules.Area creativecompat$told;

	@Shadow
	@Final
	public SessionConfig sessionConfig;

	@Shadow
	public abstract IServerPlayerWrapper getServerPlayer();

	@Shadow
	private void sendConfigMessage() {}

	@ModifyArg(method = "sendConfigMessage", index = 0, remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lcom/seibel/distanthorizons/core/network/session/NetworkSession;sendMessage(Lcom/seibel/distanthorizons/core/network/messages/AbstractNetworkMessage;)V"))
	private AbstractNetworkMessage creativecompat$tellStoredTerrain(AbstractNetworkMessage own) {
		StoredTerrainRules.Area area = DhStoredTerrain.area(getServerPlayer());
		creativecompat$told = area;
		return area == null ? own : new SessionConfigMessage(DhStoredTerrain.tell(sessionConfig, area));
	}

	@Override
	public void creativecompat$tellIfMoved() {
		if (!Objects.equals(creativecompat$told, DhStoredTerrain.area(getServerPlayer()))) sendConfigMessage();
	}
}
