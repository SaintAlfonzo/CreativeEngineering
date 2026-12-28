// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.claims.FtbClaims;
import dev.ftb.mods.ftbchunks.client.FTBChunksClient;
import dev.ftb.mods.ftbchunks.net.SendChunkPacket;
import dev.ftb.mods.ftbchunks.net.SendManyChunksPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The claims FTB Chunks tells the client of, for Xaero's map ({@link FtbClaims}). */
@Mixin(value = FTBChunksClient.class, remap = false)
public abstract class FtbChunksClaimsMixin {

	@Inject(method = "updateChunk", at = @At("HEAD"), remap = false)
	private void creativecompat$claim(SendChunkPacket packet, CallbackInfo ci) {
		FtbClaims.received(packet.dimension, packet.chunk, packet.teamId);
	}

	@Inject(method = "updateAllChunks", at = @At("HEAD"), remap = false)
	private void creativecompat$claims(SendManyChunksPacket packet, CallbackInfo ci) {
		for (SendChunkPacket.SingleChunk chunk : packet.chunks) FtbClaims.received(packet.dimension, chunk, packet.teamId);
	}
}
