// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecommon.serverpack.ServerPack;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

/**
 * Nobody joins while the launcher checks an update (serverpack/ServerPack). At the first login packet, so AutoModpack does
 * not hand out a version that may be taken back. Plain text: a new player's game has no language file of ours yet.
 */
@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginClosedMixin {
	@Shadow
	public abstract void disconnect(Component reason);

	@Inject(method = "handleHello", at = @At("HEAD"), cancellable = true)
	private void creativecommon$closed(ServerboundHelloPacket packet, CallbackInfo ci) {
		if (!ServerPack.closed()) return;
		disconnect(Component.literal("The server is checking an update. Try again in a few minutes."));
		ci.cancel();
	}
}
