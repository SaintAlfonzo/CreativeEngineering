// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Alex's Mobs' sugar glider keeps each "can I hold on to this block" answer for 5 ticks instead of asking every tick
 * for up to 6 blocks (mobs/tweaks #17, mob_block_tweaks.md). A glider that moves to another block asks at once, so it
 * never holds on to a wall it has left. SRG names, remap = false.
 */
@Mixin(targets = "com.github.alexthe666.alexsmobs.entity.EntitySugarGlider", remap = false)
public abstract class AmSugarGliderWallMixin {

	@Unique
	private static final int CREATIVECOMPAT$KEEP_TICKS = 5;
	@Unique
	private final long[] creativecompat$wallPos = new long[6];
	@Unique
	private final long[] creativecompat$wallUntil = new long[6];
	@Unique
	private final boolean[] creativecompat$wall = new boolean[6];

	@Redirect(method = "m_8119_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;m_46578_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Direction;)Z"),
			require = 1, remap = false)
	private boolean creativecompat$wallCheck(Level level, BlockPos pos, Entity entity, Direction face) {
		int i = face.get3DDataValue();
		long now = level.getGameTime();
		long at = pos.asLong();
		long left = creativecompat$wallUntil[i] - now;
		if (creativecompat$wallPos[i] != at || left <= 0 || left > CREATIVECOMPAT$KEEP_TICKS) {
			creativecompat$wall[i] = level.loadedAndEntityCanStandOnFace(pos, entity, face);
			creativecompat$wallPos[i] = at;
			creativecompat$wallUntil[i] = now + CREATIVECOMPAT$KEEP_TICKS;
		}
		return creativecompat$wall[i];
	}
}
