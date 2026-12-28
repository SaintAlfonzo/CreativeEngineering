// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.compat.SrmHeldSnow;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Snow! Real Magic's snow-holding slab keeps fixed shapes (the slab, and its outline with one layer on top); with more
 * layers on it (CS-39, {@code mod-integration #163}) its collision ({@code m_5939_}) and outline ({@code m_5940_}) take
 * the snow's height, {@link SrmHeldSnow#slabCollision}. Gated on {@code snowrealmagic}; {@code require = 0}.
 */
@Pseudo
@Mixin(targets = "snownee.snow.block.SnowSlabBlock", remap = false)
public abstract class SrmSlabShapeMixin {

	@Inject(method = "m_5939_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void creativeatmosphere$collision(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx,
											CallbackInfoReturnable<VoxelShape> cir) {
		try {
			VoxelShape shape = SrmHeldSnow.slabCollision(level, pos, state);
			if (shape != null) cir.setReturnValue(shape);
		} catch (Throwable t) {
			HookFaults.once("SrmSlabShapeMixin#collision", t);
		}
	}

	@Inject(method = "m_5940_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void creativeatmosphere$outline(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx,
										  CallbackInfoReturnable<VoxelShape> cir) {
		try {
			VoxelShape shape = SrmHeldSnow.slabOutline(level, pos, state);
			if (shape != null) cir.setReturnValue(shape);
		} catch (Throwable t) {
			HookFaults.once("SrmSlabShapeMixin#outline", t);
		}
	}
}
