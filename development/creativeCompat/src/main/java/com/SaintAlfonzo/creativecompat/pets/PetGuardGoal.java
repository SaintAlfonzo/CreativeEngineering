// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** A guarding pet walks around its post now and then, and back to it when it got away. */
final class PetGuardGoal extends Goal {

	private static final int WALK_EVERY = 100;
	/** A pet that gets no nearer for this long gives up until its next try. */
	private static final int GIVE_UP = 200;

	private final Mob pet;
	private Vec3 to;
	private int left;
	private long next;

	PetGuardGoal(Mob pet) {
		this.pet = pet;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		if (!PetGuard.guarding(pet) || !free() || pet.level.getGameTime() < next) return false;
		BlockPos post = PetGuard.post(pet);
		Vec3 center = Vec3.atBottomCenterOf(post);
		double radius = CompatConfig.PETS.guardRadius.get();
		boolean away = pet.distanceToSqr(center) > radius * radius;
		if (!away && pet.getRandom().nextInt(reducedTickDelay(WALK_EVERY)) != 0) return false;
		to = away ? center : near(center, radius * 0.6);
		return to != null;
	}

	/** A random spot the pet can reach, close to the post. */
	private Vec3 near(Vec3 center, double radius) {
		if (!(pet instanceof PathfinderMob mob)) return null;
		Vec3 spot = DefaultRandomPos.getPos(mob, 6, 3);
		if (spot != null && spot.distanceToSqr(center) <= radius * radius) return spot;
		return pet.distanceToSqr(center) > radius * radius * 0.5 ? center : null;
	}

	private boolean free() {
		return pet.getTarget() == null && !pet.isPassenger() && !pet.isVehicle() && !pet.isLeashed();
	}

	@Override
	public boolean canContinueToUse() {
		return left > 0 && PetGuard.guarding(pet) && free() && !pet.getNavigation().isDone();
	}

	@Override
	public void start() {
		left = adjustedTickDelay(GIVE_UP);
		pet.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
	}

	@Override
	public void stop() {
		pet.getNavigation().stop();
		next = pet.level.getGameTime() + 40;
	}

	@Override
	public void tick() {
		left--;
	}
}
