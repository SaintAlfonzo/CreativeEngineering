// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfAi;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/** T2 perf hook (perf.md 3.8): path searches per entity type (PathFinder.findPath, m_77427_). */
@Mixin(value = PathFinder.class, remap = false)
public abstract class PathFinderPerfMixin {
	@Inject(method = "m_77427_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfPathStart(PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float range, int reach,
			float maxVisited, CallbackInfoReturnable<Path> cir) {
		PerfAi.pathStart(mob);
	}

	@Inject(method = "m_77427_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfPathEnd(PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float range, int reach,
			float maxVisited, CallbackInfoReturnable<Path> cir) {
		PerfAi.pathEnd(mob, cir.getReturnValue() != null);
	}
}
