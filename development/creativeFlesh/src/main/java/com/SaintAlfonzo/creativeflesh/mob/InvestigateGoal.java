// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mob;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.incubator.Awareness;
import com.SaintAlfonzo.creativeflesh.incubator.IncubatorSpawning;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * A flesh mob without a target walks to the spot its colony remembers ({@link Awareness}), looks around there and goes back to
 * what it did; once per time the spot is renewed. The way is walked in short hops, because a path is at most the mob's follow
 * range long. Below {@link AvoidHazardGoal}, so fire and lava still come first. Not for floating mobs and incubators
 * ({@link FleshMobEvents} adds it).
 */
public final class InvestigateGoal extends Goal {

	private static final int CHECK = 40, LOOK_TICKS = 120, TRIP_TICKS = 2400, FAILS = 8;
	private static final double THERE = 5.0;

	private final PathfinderMob mob;
	private Awareness.Alert alert;
	/** Renewal time of the last spot looked at or given up. */
	private long done = Long.MIN_VALUE;
	private int looking, ticks, fails;

	public InvestigateGoal(PathfinderMob mob) {
		this.mob = mob;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	private boolean free() {
		return mob.getTarget() == null && !mob.isNoGravity() && !mob.isPassenger() && !IncubatorSpawning.isEmerging(mob);
	}

	@Override
	public boolean canUse() {
		if (mob.getRandom().nextInt(reducedTickDelay(CHECK)) != 0 || !free()) return false;
		alert = Awareness.alertFor(mob);
		return alert != null && alert.time() != done;
	}

	@Override
	public boolean canContinueToUse() {
		return alert != null && alert.time() != done && free();
	}

	@Override
	public void start() {
		looking = ticks = fails = 0;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		BlockPos spot = alert.spot();
		Vec3 goal = Vec3.atBottomCenterOf(spot);
		if (looking > 0 || mob.position().distanceToSqr(goal) <= THERE * THERE) {
			mob.getNavigation().stop();
			if (looking++ % 30 == 0) {
				mob.getLookControl().setLookAt(mob.getX() + mob.getRandom().nextGaussian() * 4, mob.getEyeY(),
						mob.getZ() + mob.getRandom().nextGaussian() * 4);
			}
			if (looking >= LOOK_TICKS) done = alert.time();
			return;
		}
		if (++ticks > TRIP_TICKS || fails > FAILS) {
			done = alert.time();
			return;
		}
		if (!mob.getNavigation().isDone()) return;
		double speed = CFConfig.AWARENESS.investigateSpeed.get();
		if (mob.position().distanceToSqr(goal) < 256 && mob.getNavigation().moveTo(goal.x, goal.y, goal.z, speed)) {
			fails++;   // a path that ends short of the spot: not for ever
			return;
		}
		Vec3 hop = DefaultRandomPos.getPosTowards(mob, 14, 7, goal, Math.PI / 2);
		if (hop == null || !mob.getNavigation().moveTo(hop.x, hop.y, hop.z, speed)) fails++;
	}

	@Override
	public void stop() {
		mob.getNavigation().stop();
	}
}
