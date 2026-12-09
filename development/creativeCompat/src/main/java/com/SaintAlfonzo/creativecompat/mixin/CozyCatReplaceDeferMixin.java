// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.cozy.cozysimprovedcats.event.CatReplacementHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cozy's Improved Cats swaps every vanilla cat for its own cat from the entity load event: it adds the new cat and
 * discards the old one right there. When the load comes from a chunk's entity section changing status, vanilla is
 * still walking that section's entity list, and the add and remove threw a ConcurrentModificationException in
 * {@code PersistentEntitySectionManager.updateChunkStatus} (server crash near a desert village, server-stability #4;
 * ruling SF-D13, server-stability #8). Here the swap runs as a server task after the current tick work instead. A cat
 * that is gone by then (unloaded again, killed, already replaced) is skipped; Cozy swaps it on its next load.
 */
@Mixin(value = CatReplacementHandler.class, remap = false)
public abstract class CozyCatReplaceDeferMixin {

	/** True while the deferred task calls the swap, so this hook lets that call through. */
	@Unique
	private static boolean creativecompat$deferredRun;

	@Shadow(remap = false)
	private static void replaceVanillaCat(Cat cat, ServerLevel level) {
		throw new AssertionError();
	}

	@Inject(method = "replaceVanillaCat(Lnet/minecraft/world/entity/animal/Cat;Lnet/minecraft/server/level/ServerLevel;)V",
			at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativecompat$deferReplace(Cat cat, ServerLevel level, CallbackInfo ci) {
		if (creativecompat$deferredRun) return;
		MinecraftServer server = level.getServer();
		if (server == null) return;
		ci.cancel();
		// tell() always queues (execute() runs at once on the server thread); the task runs between ticks
		server.tell(new TickTask(server.getTickCount(), () -> {
			if (cat.isRemoved() || !cat.isAlive() || cat.level != level || level.getEntity(cat.getUUID()) != cat) return;
			creativecompat$deferredRun = true;
			try {
				replaceVanillaCat(cat, level);
			} finally {
				creativecompat$deferredRun = false;
			}
		}));
	}
}
