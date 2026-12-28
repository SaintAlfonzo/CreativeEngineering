// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.FrozenMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Frozen mobs do not slip on ice (row temperature #140): the block friction read in {@code LivingEntity#travel}
 * ({@code m_7023_}), Forge's {@code IForgeBlockState#getFriction(LevelReader, BlockPos, Entity)}. {@code require = 0}:
 * when another mod takes the same call, they slip as before.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class FrozenMobGripMixin {

	@Redirect(method = "m_7023_", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
	private float creativeatmosphere$frozenGrip(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
		return FrozenMobs.friction(entity, state, state.getFriction(level, pos, entity));
	}
}
