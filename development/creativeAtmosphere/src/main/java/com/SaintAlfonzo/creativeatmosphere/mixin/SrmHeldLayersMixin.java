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
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Snow! Real Magic's snow-holding fence ({@code fence}, {@code fence2}), wall, gate and slab hold 1 to 8 snow layers
 * (a slab 4), ruling CS-39, {@code mod-integration #163}; {@link SrmHeldSnow} decides.
 * <ul>
 *   <li>{@code layers()} (SRM's {@code SnowVariant} default: one layer where snow can lie): the held count. SRM's
 *       collision, outline, occlusion and chunk render read it through {@code getSnowState}.</li>
 *   <li>{@code onShovel()} (SRM's shovel and sneak hand scoop; default: all the snow at once): one layer.</li>
 *   <li>{@code randomTick} ({@code m_213898_}; SRM melts all the snow at once): one layer per melting tick.</li>
 * </ul>
 * Gated on {@code snowrealmagic}; {@code require = 0}.
 */
@Pseudo
@Mixin(targets = {"snownee.snow.block.SnowFenceBlock", "snownee.snow.block.SnowWallBlock",
		"snownee.snow.block.SnowFenceGateBlock", "snownee.snow.block.SnowSlabBlock"}, remap = false)
public abstract class SrmHeldLayersMixin {

	/** Overrides {@code SnowVariant.layers}. */
	public int layers(BlockState state, BlockGetter level, BlockPos pos) {
		return SrmHeldSnow.blockLayers(state, level, pos);
	}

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
			HookFaults.once("SrmHeldLayersMixin#melt", t);
		}
	}
}
