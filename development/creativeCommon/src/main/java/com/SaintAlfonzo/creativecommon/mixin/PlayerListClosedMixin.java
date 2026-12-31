// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import java.net.SocketAddress;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecommon.serverpack.ServerPack;
import com.mojang.authlib.GameProfile;

import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;

/**
 * Nobody joins while the launcher starts or checks an update (serverpack/ServerPack). Refused where bans and the
 * whitelist are, after the login exchange, so AutoModpack has already told the game which version to download. Plain
 * text: a new player's game has no language file of ours yet.
 */
@Mixin(PlayerList.class)
public abstract class PlayerListClosedMixin {
	@Inject(method = "m_6418_", at = @At("HEAD"), cancellable = true, remap = false) // canPlayerLogin
	private void creativecommon$closed(SocketAddress address, GameProfile profile, CallbackInfoReturnable<Component> cir) {
		String reason = ServerPack.closedReason();
		if (reason != null) cir.setReturnValue(Component.literal(reason));
	}
}
