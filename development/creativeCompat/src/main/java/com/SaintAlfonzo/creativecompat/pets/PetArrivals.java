// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * Pets walking in to a lantern (PET-24, PET-25). The pet's own movement goals are held meanwhile, or its follow goal
 * would teleport it to the owner at once. An owner nearer than the lantern becomes the target. At the lantern the pet
 * goes to its owner, or wanders there until a path to the owner exists. Not saved: after a restart the pet just follows.
 */
final class PetArrivals {

	private static final int WALK_LIMIT = 60 * 20;
	private static final int WAIT_LIMIT = 600 * 20;
	private static final List<Arrival> ACTIVE = new ArrayList<>();

	private static final class Arrival {
		final LivingEntity pet;
		final UUID owner;
		/** Null when the owner carries the lantern. */
		final BlockPos lantern;
		final List<BlockPos> way;
		int step;
		int age;
		boolean waiting;

		Arrival(LivingEntity pet, UUID owner, BlockPos lantern, List<BlockPos> way) {
			this.pet = pet;
			this.owner = owner;
			this.lantern = lantern;
			this.way = way;
		}
	}

	private PetArrivals() {}

	static void start(LivingEntity pet, UUID owner, BlockPos lantern, List<BlockPos> way) {
		if (pet instanceof TamableAnimal animal) {
			animal.setOrderedToSit(false);
			animal.setInSittingPose(false);
		}
		PetRevival.command(pet, 2);
		if (pet instanceof Mob) ACTIVE.add(new Arrival(pet, owner, lantern, way));
	}

	static void tick(MinecraftServer server) {
		if (!ACTIVE.isEmpty()) ACTIVE.removeIf(arrival -> done(server, arrival));
	}

	static void clear() {
		ACTIVE.clear();
	}

	private static boolean done(MinecraftServer server, Arrival arrival) {
		Mob pet = (Mob) arrival.pet;
		if (pet.isRemoved() || !pet.isAlive()) return true;
		arrival.age++;
		ServerPlayer owner = server.getPlayerList().getPlayer(arrival.owner);
		if (owner != null && (!owner.isAlive() || owner.level != pet.level)) owner = null;
		// told to sit or tied on the way: that is the owner's word
		if (pet.isLeashed() || pet instanceof TamableAnimal animal && animal.isOrderedToSit()) return finish(pet, false);
		if (arrival.waiting) return waited(arrival, pet, owner);

		pet.goalSelector.disableControlFlag(Goal.Flag.MOVE);
		pet.goalSelector.disableControlFlag(Goal.Flag.JUMP);
		if (arrival.age > WALK_LIMIT) return finish(pet, true);
		if (arrival.age % 10 != 1) return false;
		double toOwner = owner == null ? Double.MAX_VALUE : pet.distanceToSqr(owner);
		double toLantern = arrival.lantern == null ? Double.MAX_VALUE : pet.distanceToSqr(Vec3.atBottomCenterOf(arrival.lantern));
		if (toOwner < 9.0) return finish(pet, true);
		if (toOwner < toLantern && toOwner < 144.0 && pet.getNavigation().moveTo(owner, 1.1)) return false;
		while (arrival.step < arrival.way.size() && near(pet, arrival.way.get(arrival.step))) arrival.step++;
		if (arrival.step >= arrival.way.size()) {
			if (arrival.lantern == null) return finish(pet, true);
			arrival.waiting = true;
			arrival.age = 0;
			return false;
		}
		// a few blocks ahead, so the pet keeps moving between looks
		BlockPos next = arrival.way.get(Math.min(arrival.step + 4, arrival.way.size() - 1));
		pet.getNavigation().moveTo(next.getX() + 0.5, next.getY(), next.getZ() + 0.5, 1.1);
		return false;
	}

	private static boolean near(Mob pet, BlockPos pos) {
		return Vec3.atBottomCenterOf(pos).distanceToSqr(pet.position()) < 6.25;
	}

	private static boolean waited(Arrival arrival, Mob pet, ServerPlayer owner) {
		if (arrival.age == 1) {
			pet.goalSelector.enableControlFlag(Goal.Flag.MOVE);
			pet.goalSelector.enableControlFlag(Goal.Flag.JUMP);
			if (reaches(pet, owner)) return finish(pet, true);
			PetRevival.command(pet, 0);
		}
		if (arrival.age % 40 == 0 && reaches(pet, owner)) return finish(pet, true);
		return arrival.age > WAIT_LIMIT && finish(pet, true);
	}

	private static boolean reaches(Mob pet, ServerPlayer owner) {
		if (owner == null) return false;
		if (pet.distanceToSqr(owner) < 9.0) return true;
		Path path = pet.getNavigation().createPath(owner, 1);
		return path != null && path.canReach();
	}

	private static boolean finish(Mob pet, boolean follow) {
		pet.goalSelector.enableControlFlag(Goal.Flag.MOVE);
		pet.goalSelector.enableControlFlag(Goal.Flag.JUMP);
		if (follow) PetRevival.command(pet, 2);
		return true;
	}
}
