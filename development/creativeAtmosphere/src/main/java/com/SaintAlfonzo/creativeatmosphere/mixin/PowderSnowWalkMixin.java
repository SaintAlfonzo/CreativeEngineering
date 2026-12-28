// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowLayers;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMotion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Warm footwear in powder snow (plan_cold_sweat.md 6.3, SN-12, SN-16; {@code blockrunner #28}):
 * <ul>
 *   <li>RETURN of {@code canEntityWalkOnPowderSnow} ({@code m_154255_}, which also decides climbing out): any warm
 *       footwear, cold-adapted or light mob counts ({@code surface.SnowLayers#standsOn}), not only leather boots.</li>
 *   <li>HEAD of {@code getCollisionShape} ({@code m_5939_}): after letting go of crouch the wearer catches at the next
 *       world half block down ({@code surface.SnowPileMotion#powderSnowStep}).</li>
 * </ul>
 * SRG names, {@code remap = false}.
 */
@Mixin(value = PowderSnowBlock.class, remap = false)
public abstract class PowderSnowWalkMixin {

	@Inject(method = "m_154255_", at = @At("RETURN"), cancellable = true, remap = false)
	private static void creativeatmosphere$warmFeet(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) return;
		try {
			if (SnowLayers.standsOn(entity)) cir.setReturnValue(true);
		} catch (Throwable t) {
			HookFaults.once("PowderSnowWalkMixin#walk", t);
		}
	}

	@Inject(method = "m_5939_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$halfStep(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx,
										   CallbackInfoReturnable<VoxelShape> cir) {
		if (!(ctx instanceof EntityCollisionContext ec) || !(ec.getEntity() instanceof LivingEntity le)) return;
		try {
			VoxelShape step = SnowPileMotion.powderSnowStep(pos, le);
			if (step != null) cir.setReturnValue(step);
		} catch (Throwable t) {
			HookFaults.once("PowderSnowWalkMixin#step", t);
		}
	}
}
