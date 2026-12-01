// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mob;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * Flesh mobs flee fire and lava (plan_flesh_that_hates.md 3.2): when a hazard block is within {@code hazardScanRadius},
 * the mob walks to a spot away from it with no hazard within {@code hazardSafeRadius}. Added at priority 0 by
 * {@link FleshMobEvents}, so it wins over the attack goals; the path malus keeps attack paths off hazards the rest of
 * the time. Scans every 10 ticks.
 */
public final class AvoidHazardGoal extends Goal {

	private static final int VERTICAL = 2;
	private static final int TRIES = 6;

	private final PathfinderMob mob;
	private int cooldown;
	@Nullable private Vec3 target;

	public AvoidHazardGoal(PathfinderMob mob) {
		this.mob = mob;
		setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
	}

	/** Fire, soul fire, lit campfires, magma and lava. */
	public static boolean isHazard(BlockState state) {
		return state.is(BlockTags.FIRE) || state.getFluidState().is(FluidTags.LAVA) || state.is(Blocks.MAGMA_BLOCK)
				|| (state.is(BlockTags.CAMPFIRES) && CampfireBlock.isLitCampfire(state));
	}

	@Nullable
	static BlockPos nearestHazard(BlockGetter level, BlockPos center, int radius) {
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -VERTICAL, -radius),
				center.offset(radius, VERTICAL, radius))) {
			if (!isHazard(level.getBlockState(pos))) continue;
			double d = pos.distSqr(center);
			if (d < bestDist) {
				bestDist = d;
				best = pos.immutable();
			}
		}
		return best;
	}

	@Override
	public boolean canUse() {
		if (cooldown-- > 0) return false;
		cooldown = 10;
		CFConfig.FleshMobs cfg = CFConfig.FLESH_MOBS;
		BlockPos hazard = nearestHazard(mob.level, mob.blockPosition(), cfg.hazardScanRadius.get());
		if (hazard == null) return false;
		int safe = cfg.hazardSafeRadius.get();
		int flee = cfg.hazardFleeDistance.get();
		Vec3 away = Vec3.atCenterOf(hazard);
		for (int i = 0; i < TRIES; i++) {
			Vec3 pos = DefaultRandomPos.getPosAway(mob, flee, 4, away);
			if (pos == null) continue;
			if (safe == 0 || nearestHazard(mob.level, new BlockPos(pos), safe) == null) {
				target = pos;
				return true;
			}
		}
		return false;
	}

	@Override
	public void start() {
		if (target != null) {
			mob.getNavigation().moveTo(target.x, target.y, target.z, CFConfig.FLESH_MOBS.hazardFleeSpeed.get());
		}
	}

	@Override
	public boolean canContinueToUse() {
		return target != null && !mob.getNavigation().isDone();
	}

	@Override
	public void stop() {
		target = null;
	}
}
