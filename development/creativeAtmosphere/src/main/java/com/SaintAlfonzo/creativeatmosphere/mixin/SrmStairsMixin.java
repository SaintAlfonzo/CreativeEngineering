// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.compat.SrmHeldSnow;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Snow! Real Magic's snow-holding stairs hold 1 to 4 snow layers (ruling CS-161, {@code mod-integration #163}); 1 is
 * SRM's own snow cap, more lie on the lower step. {@link SrmHeldSnow} decides. SRM's {@code layers()} of the stairs
 * stays 0 (its render draws no bottom snow; Creative Atmosphere's client draws the clipped layers).
 * <ul>
 *   <li>{@code onShovel()} (shovel and sneak hand scoop; SRM's default: all the snow): one layer.</li>
 *   <li>{@code randomTick} ({@code m_213898_}): one layer per melting tick.</li>
 *   <li>Collision ({@code m_5939_}) walk-through until 4 layers, then solid; outline ({@code m_5940_}) the stairs and
 *       the snow on the lower step.</li>
 * </ul>
 * Gated on {@code snowrealmagic}; {@code require = 0}.
 */
@Pseudo
@Mixin(targets = "snownee.snow.block.SnowStairsBlock", remap = false)
public abstract class SrmStairsMixin {

	/** Overrides {@code SnowVariant.onShovel}. */
	public BlockState onShovel(BlockState state, Level level, BlockPos pos) {
		return SrmHeldSnow.shovel(state, level, pos);
	}

	@Inject(method = "m_213898_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void creativeatmosphere$meltOne(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
										  CallbackInfo ci) {
		try {
			if (SrmHeldSnow.meltTick(state, level, pos)) ci.cancel();
		} catch (Throwable t) {
			HookFaults.once("SrmStairsMixin#melt", t);
		}
	}

	@Inject(method = "m_5939_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void creativeatmosphere$collision(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx,
											CallbackInfoReturnable<VoxelShape> cir) {
		try {
			VoxelShape shape = SrmHeldSnow.stairsCollision(level, pos, state);
			if (shape != null) cir.setReturnValue(shape);
		} catch (Throwable t) {
			HookFaults.once("SrmStairsMixin#collision", t);
		}
	}

	@Inject(method = "m_5940_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void creativeatmosphere$outline(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx,
										  CallbackInfoReturnable<VoxelShape> cir) {
		try {
			VoxelShape shape = SrmHeldSnow.stairsOutline(level, pos, state);
			if (shape != null) cir.setReturnValue(shape);
		} catch (Throwable t) {
			HookFaults.once("SrmStairsMixin#outline", t);
		}
	}
}
