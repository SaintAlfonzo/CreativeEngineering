// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.List;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Alex's Mobs' caravan goals (elephants, gorillas, leafcutter ants) search and path less often (mobs/tweaks #17,
 * mob_block_tweaks.md): the entity search in {@code canUse} (m_8036_) runs once per 20 ticks per animal, and
 * {@code tick} (m_8037_) waits 20 ticks after a path that failed, could not reach its end or had nowhere to go. A
 * follower that is really walking starts its next path at once, as before. SRG names, remap = false.
 */
@Mixin(targets = {
		"com.github.alexthe666.alexsmobs.entity.ai.ElephantAIFollowCaravan",
		"com.github.alexthe666.alexsmobs.entity.ai.GorillaAIFollowCaravan",
		"com.github.alexthe666.alexsmobs.entity.ai.LeafcutterAntAIFollowCaravan"
}, remap = false)
public abstract class AmCaravanCooldownMixin {

	@Unique
	private static final int CREATIVECOMPAT$WAIT_TICKS = 20;

	/** Game time of the next allowed search; -1 before the first one, which is spread over the wait. */
	@Unique
	private long creativecompat$nextSearch = -1;

	/** Calls of {@code tick} left before the next path; goals tick every second game tick. */
	@Unique
	private int creativecompat$pathWait;

	@Redirect(method = "m_8036_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;m_45976_(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"),
			require = 1, remap = false)
	private List<? extends Entity> creativecompat$searchCooldown(Level level, Class<? extends Entity> type, AABB box) {
		long now = level.getGameTime();
		if (creativecompat$nextSearch < 0)
			creativecompat$nextSearch = now + level.random.nextInt(CREATIVECOMPAT$WAIT_TICKS);
		// game time set back (/time does not, a copied world may): search again
		if (now < creativecompat$nextSearch && creativecompat$nextSearch - now <= CREATIVECOMPAT$WAIT_TICKS)
			return List.of();
		creativecompat$nextSearch = now + CREATIVECOMPAT$WAIT_TICKS;
		return level.getEntitiesOfClass(type, box);
	}

	@Redirect(method = "m_8037_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_26571_()Z"), require = 1, remap = false)
	private boolean creativecompat$pathCooldown(PathNavigation navigation) {
		if (creativecompat$pathWait > 0) {
			creativecompat$pathWait--;
			return false;
		}
		return navigation.isDone();
	}

	@Redirect(method = "m_8037_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_26519_(DDDD)Z"), require = 1, remap = false)
	private boolean creativecompat$pathResult(PathNavigation navigation, double x, double y, double z, double speed) {
		boolean started = navigation.moveTo(x, y, z, speed);
		Path path = navigation.getPath();
		if (!started || path == null || path.getNodeCount() <= 1 || !path.canReach())
			creativecompat$pathWait = CREATIVECOMPAT$WAIT_TICKS / 2;
		return started;
	}
}
