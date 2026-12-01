// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfAi;
import com.SaintAlfonzo.creativecommon.perf.PerfT2;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/** T2 deep perf: which entity is ticking (Level.guardEntityTick, m_46653_), so AI goal times get an entity type. */
@Mixin(value = Level.class, remap = false)
public abstract class LevelEntityGoalScopePerfMixin {
	@Inject(method = "m_46653_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfGoalScopeStart(Consumer<Entity> tick, Entity entity, CallbackInfo ci) {
		if (PerfT2.goals) PerfAi.currentEntity = entity;
	}

	@Inject(method = "m_46653_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfGoalScopeEnd(Consumer<Entity> tick, Entity entity, CallbackInfo ci) {
		if (PerfAi.currentEntity != null) PerfAi.currentEntity = null;
	}
}
