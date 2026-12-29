// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** A guarding pet that fights goes for the nearest hostile mob near its post, and leaves it once the mob is far off. */
final class PetGuardTargetGoal extends Goal {

	private final Mob pet;
	private LivingEntity hostile;

	PetGuardTargetGoal(Mob pet) {
		this.pet = pet;
		setFlags(EnumSet.of(Flag.TARGET));
	}

	@Override
	public boolean canUse() {
		if (!PetGuard.guarding(pet) || !PetGuard.attacks(pet) || pet.isBaby() || pet.isLeashed() || pet.isPassenger()
				|| pet.getRandom().nextInt(reducedTickDelay(10)) != 0) return false;
		hostile = PetGuard.nearest(pet, true);
		return hostile != null;
	}

	@Override
	public boolean canContinueToUse() {
		BlockPos post = PetGuard.post(pet);
		if (post == null || !hostile.isAlive() || pet.getTarget() != hostile || pet.isLeashed()) return false;
		Vec3 center = Vec3.atCenterOf(post);
		return hostile.level == pet.level && GuardRules.holds(PetGuard.ownerNear(pet, post), hostile.distanceToSqr(center),
				pet.distanceToSqr(center), hostile.distanceToSqr(pet), CompatConfig.PETS.guardLeash.get(), CompatConfig.PETS.guardAloneRange.get())
				&& PetGuard.mayAttack(pet, hostile);
	}

	@Override
	public void start() {
		pet.setTarget(hostile);
		PetGuard.alert(pet, hostile);
	}

	@Override
	public void stop() {
		if (pet.getTarget() == hostile) pet.setTarget(null);
		hostile = null;
	}
}
