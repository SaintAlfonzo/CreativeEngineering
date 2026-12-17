// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.afk.AfkTests;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.chunk_loading.ChunkLoader;
import qouteall.imm_ptl.core.chunk_loading.ChunkVisibility;
import qouteall.imm_ptl.core.chunk_loading.DimensionalChunkPos;

import java.util.stream.Stream;

/**
 * Immersive Portals loads chunks by its own list of loaders per player and cancels the game's: a player in the AFK test
 * keeps one loader of radius 1 around them and none through portals (afk/AfkTests, misc-gameplay #11). Without this nothing
 * would unload with IP installed.
 */
@Mixin(value = ChunkVisibility.class, remap = false)
public abstract class IPAfkChunkLoaderMixin {

	@Inject(method = "getBaseChunkLoaders", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativecompat$afkLoaders(ServerPlayer player, CallbackInfoReturnable<Stream<ChunkLoader>> cir) {
		if (!AfkTests.skipChunks(player)) return;
		cir.setReturnValue(Stream.of(new ChunkLoader(new DimensionalChunkPos(player.level.dimension(), player.chunkPosition()), 1)));
	}
}
