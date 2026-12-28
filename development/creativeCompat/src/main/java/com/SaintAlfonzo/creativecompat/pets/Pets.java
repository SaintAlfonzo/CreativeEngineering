// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import com.github.alexthe666.citadel.server.entity.CitadelEntityData;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.fml.ModList;

/** What counts as a pet and what is stored on it. Horses and their kin are pets here; Domestication Innovation skips them. */
final class Pets {

	private static final String COPY = "creativecompat:pet_copy";
	private static final String[] BED_KEYS = {"HasPetBed", "PetBedX", "PetBedY", "PetBedZ", "PetBedDimension"};

	private Pets() {}

	static boolean isCozy(Entity entity) {
		return ModList.get().isLoaded("cozys_improved_cats") && CozyRevival.isCat(entity);
	}

	static boolean isPet(Entity entity) {
		return entity instanceof LivingEntity && (TameableUtils.isTamed(entity)
				|| entity instanceof AbstractHorse horse && horse.isTamed() && horse.getOwnerUUID() != null);
	}

	static UUID owner(Entity pet) {
		return pet instanceof AbstractHorse horse ? horse.getOwnerUUID() : TameableUtils.getOwnerUUIDOf(pet);
	}

	/** It slept in a pet bed at least once (PET-14): DI keeps the old position when a bed goes. */
	static boolean slept(LivingEntity pet) {
		return CitadelEntityData.getOrCreateCitadelTag(pet).contains("PetBedX");
	}

	/** Copies the bed link and what it means to another mob (PET-39). */
	static void copyBed(LivingEntity from, LivingEntity to) {
		CompoundTag old = CitadelEntityData.getOrCreateCitadelTag(from);
		CompoundTag tag = CitadelEntityData.getOrCreateCitadelTag(to);
		for (String key : BED_KEYS) if (old.contains(key)) tag.put(key, old.get(key).copy());
		CitadelEntityData.setCitadelTag(to, tag);
	}

	/** Ends the protection of a bed (PET-38). */
	static void forgetBed(LivingEntity pet) {
		TameableUtils.removePetBedPos(pet);
		CompoundTag tag = CitadelEntityData.getOrCreateCitadelTag(pet);
		for (String key : BED_KEYS) tag.remove(key);
		CitadelEntityData.setCitadelTag(pet, tag);
	}

	static boolean linkedTo(LivingEntity pet, String level, BlockPos bed) {
		return bed.equals(TameableUtils.getPetBedPos(pet)) && TameableUtils.getPetBedDimension(pet).equals(level);
	}

	/** Following its owner: not sitting, not tied, in the follow mode of whichever mod runs it. */
	static boolean following(LivingEntity pet) {
		if (pet instanceof TamableAnimal animal && animal.isOrderedToSit()) return false;
		if (PetGuard.guarding(pet)) return false;
		if (pet instanceof Mob mob && mob.isLeashed() || pet instanceof AbstractHorse) return false;
		return isCozy(pet) ? CozyRevival.following(pet) : TameableUtils.shouldUnloadToLantern(pet);
	}

	static int copy(Entity pet) {
		return pet.getPersistentData().getInt(COPY);
	}

	static void copy(Entity pet, int number) {
		pet.getPersistentData().putInt(COPY, number);
	}
}
