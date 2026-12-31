// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.FirstTickWater;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;

/**
 * Notes the block ticks that settling water schedules ({@link FirstTickWater#onSchedule}): HEAD of
 * {@code LevelTicks.schedule} ({@code m_183393_}). Vanilla-class target, {@code remap = false}.
 */
@Mixin(value = LevelTicks.class, remap = false)
public abstract class LevelTicksSettleMixin {

	@Inject(method = "m_183393_", at = @At("HEAD"), remap = false)
	private void creativeworldgen$noteSettleTick(ScheduledTick<?> tick, CallbackInfo ci) {
		FirstTickWater.onSchedule(tick);
	}
}
