// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.entity;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import java.util.EnumSet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;

/** The Frostbitten's two attack goals: throwing ice balls (priority 1) and melee (priority 2). */
final class FrostbittenGoals {
	private FrostbittenGoals() {}

	/**
	 * Throws while {@link Frostbitten#shouldThrow} holds: keeps walking toward the target, throws when it can see it,
	 * the wait between throws set by difficulty and shorter up close.
	 */
	static final class Throw extends Goal {
		private final Frostbitten mob;
		private LivingEntity target;
		private int attackTime = -1;

		Throw(Frostbitten mob) {
			this.mob = mob;
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity t = mob.getTarget();
			if (t == null || !t.isAlive() || !mob.shouldThrow()) return false;
			target = t;
			return true;
		}

		@Override
		public boolean canContinueToUse() {
			return (canUse() || target != null && target.isAlive() && !mob.getNavigation().isDone()) && mob.shouldThrow();
		}

		@Override
		public void start() {
			mob.setAggressive(true);
			mob.throwing = true;
		}

		@Override
		public void stop() {
			target = null;
			attackTime = -1;
			mob.setAggressive(false);
			mob.throwing = false;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			if (target == null) return;
			double distSqr = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
			boolean sees = mob.getSensing().hasLineOfSight(target);
			mob.getNavigation().moveTo(target, 1.0);
			mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
			int min = mob.throwIntervalMin();
			int max = mob.throwIntervalMax();
			double dist = Math.sqrt(distSqr);
			if (--attackTime == 0) {
				if (!sees) return;
				float power = Mth.clamp((float) (dist / FrostbittenRules.THROW_RANGE), 0.1F, 1.0F);
				mob.performRangedAttack(target, power);
				attackTime = FrostbittenRules.nextThrowDelay(dist, min, max);
			} else if (attackTime < 0) {
				attackTime = FrostbittenRules.nextThrowDelay(dist, min, max);
			}
		}
	}

	/** The zombie melee goal, hitting every 30 ticks instead of 20, not tracking a target it cannot see. */
	static final class Melee extends ZombieAttackGoal {
		Melee(Frostbitten mob) {
			super(mob, 1.0, false);
		}

		@Override
		protected int getAttackInterval() {
			return adjustedTickDelay(FrostbittenRules.MELEE_INTERVAL);
		}
	}
}
