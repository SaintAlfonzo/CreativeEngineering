// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ReadyChunks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A player's collision check does not wait for a chunk that is still generating ({@link ReadyChunks}). The profile of
 * STRS-35 names Immersive Portals' redirect of {@code Entity.collide}; away from a portal it only calls vanilla's
 * {@code collide}, and the wait is here, in vanilla's chunk lookup. A null chunk is skipped by the vanilla loop.
 */
@Mixin(value = BlockCollisions.class, remap = false)
public abstract class ReadyChunkCollisionMixin {

	@Shadow(remap = false)
	@Final
	private CollisionContext f_186393_; // context

	@Redirect(method = "m_186411_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/CollisionGetter;m_7925_(II)Lnet/minecraft/world/level/BlockGetter;"))
	private BlockGetter creativecompat$skipUnfinished(CollisionGetter getter, int chunkX, int chunkZ) {
		if (getter instanceof ServerLevel level && f_186393_ instanceof EntityCollisionContext context && context.getEntity() != null
				&& level.getServer().isSameThread() && ReadyChunks.skipsCollisions(context.getEntity())) {
			return ReadyChunks.at(level, chunkX, chunkZ);
		}
		return getter.getChunkForCollisions(chunkX, chunkZ);
	}
}
