// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Every dead pet that is due back, with its whole entity data (feature_writeup/plan_pet_overhaul.md, PET-2, PET-3).
 * One list for the server, kept with the overworld. A record leaves the list only once its pet is in the world again;
 * one whose entity type is missing (mod removed) stays (PET-28).
 */
public final class PetRecords extends SavedData {

	private static final String NAME = "creativecompat_pets";

	/**
	 * @param pet      the pet's entity UUID, kept through the revival
	 * @param type     entity type id
	 * @param bedLevel the bed's dimension as Domestication Innovation writes it ({@code ResourceKey.toString()})
	 * @param diedDay  day count of the level at death; {@code diedAt} its game time
	 */
	public record Entry(UUID pet, UUID owner, String type, CompoundTag data, BlockPos bed, String bedLevel, long diedDay,
						long diedAt) {

		CompoundTag write() {
			CompoundTag tag = new CompoundTag();
			tag.putUUID("Pet", pet);
			tag.putUUID("Owner", owner);
			tag.putString("Type", type);
			tag.put("Data", data);
			tag.putLong("Bed", bed.asLong());
			tag.putString("BedLevel", bedLevel);
			tag.putLong("DiedDay", diedDay);
			tag.putLong("DiedAt", diedAt);
			return tag;
		}

		static Entry read(CompoundTag tag) {
			return new Entry(tag.getUUID("Pet"), tag.getUUID("Owner"), tag.getString("Type"), tag.getCompound("Data"),
					BlockPos.of(tag.getLong("Bed")), tag.getString("BedLevel"), tag.getLong("DiedDay"), tag.getLong("DiedAt"));
		}
	}

	private final List<Entry> entries = new ArrayList<>();

	public static PetRecords get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(PetRecords::load, PetRecords::new, NAME);
	}

	private static PetRecords load(CompoundTag tag) {
		PetRecords records = new PetRecords();
		for (Tag entry : tag.getList("Pets", Tag.TAG_COMPOUND)) {
			records.entries.add(Entry.read((CompoundTag) entry));
		}
		return records;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag list = new ListTag();
		entries.forEach(entry -> list.add(entry.write()));
		tag.put("Pets", list);
		return tag;
	}

	/** Adds the record, in place of an older one of the same pet. */
	public void put(Entry entry) {
		entries.removeIf(old -> old.pet().equals(entry.pet()));
		entries.add(entry);
		setDirty();
	}

	public void remove(UUID pet) {
		if (entries.removeIf(entry -> entry.pet().equals(pet))) setDirty();
	}

	/** Records waiting on the bed at {@code pos}, longest waiting first. */
	public List<Entry> atBed(String level, BlockPos pos) {
		if (entries.isEmpty()) return List.of();
		return entries.stream().filter(entry -> entry.bed().equals(pos) && entry.bedLevel().equals(level)).toList();
	}
}
