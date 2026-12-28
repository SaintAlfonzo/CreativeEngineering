// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.surface.IceLandings;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Landing on an icicle (row temperature #139; {@link IceLandings}): both icicles' own {@code fallOn}
 * ({@code m_142072_}) counts every landing on a tip as a fall that hurts, and breaks the top segments after it.
 */
@Pseudo
@Mixin(targets = {"com.ordana.immersive_weathering.blocks.IcicleBlock", "com.SaintAlfonzo.frostbittenbackport.block.IcicleBlock"}, remap = false)
public abstract class IcicleLandMixin {

	@ModifyVariable(method = "m_142072_", at = @At("HEAD"), ordinal = 0, argsOnly = true, remap = false)
	private float creativeatmosphere$always(float distance, Level level, BlockState state, BlockPos pos, Entity entity, float own) {
		return IceLandings.distance(state, entity, distance);
	}

	@Inject(method = "m_142072_", at = @At("TAIL"), remap = false)
	private void creativeatmosphere$break(Level level, BlockState state, BlockPos pos, Entity entity, float distance, CallbackInfo ci) {
		try {
			IceLandings.landed(level, state, pos, entity, distance);
		} catch (Throwable t) {
			HookFaults.once("IcicleLandMixin", t);
		}
	}
}
