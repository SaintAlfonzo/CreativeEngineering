// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ReadyChunks;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * MCA replaces villagers and zombies through a queue, one of each kind a server tick, and reads the block and the
 * difficulty at their place. In land that is still generating the server waited for it (performance-and-server #50: over
 * 60 s with 32 players apart, so the watchdog ended the server). The first one whose chunk is finished is taken now; the
 * others stay in the queue, which gives the same villagers once their land is there.
 */
@Pseudo
@Mixin(targets = "forge.net.mca.server.SpawnQueue", remap = false)
public abstract class McaSpawnQueueMixin {

	@Redirect(method = "tick", remap = false, require = 3, at = @At(value = "INVOKE", remap = false,
			target = "Ljava/util/concurrent/ConcurrentLinkedQueue;poll()Ljava/lang/Object;"))
	private Object creativecompat$firstInFinishedLand(ConcurrentLinkedQueue<?> queue) {
		for (Iterator<?> it = queue.iterator(); it.hasNext(); ) {
			Object next = it.next();
			if (next instanceof Entity e && e.level instanceof ServerLevel level
					&& ReadyChunks.at(level, e.getBlockX() >> 4, e.getBlockZ() >> 4) == null) {
				continue;
			}
			it.remove();
			return next;
		}
		return null;
	}
}
