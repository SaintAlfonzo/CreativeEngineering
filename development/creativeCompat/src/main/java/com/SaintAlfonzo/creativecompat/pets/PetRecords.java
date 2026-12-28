// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

/**
 * Every pet that is dead or lost and due back, with its whole entity data (feature_writeup/plan_pet_overhaul.md, PET-2,
 * PET-3, PET-9, PET-14). One list for the server, kept with the overworld.
 *
 * <p>Nothing here may lose a pet to a crash (PET-28). A change is written at the end of its tick, not at the next
 * autosave. A pet brought back keeps its record, marked {@code returned}, until the world has been saved with the pet in
 * it; a record still marked so when the file is read means the server died in between, and the pet is due again. Each
 * return raises the pet's copy number, kept in {@link #copies}, so an older copy in some saved chunk is recognized.
 */
public final class PetRecords extends SavedData {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String NAME = "creativecompat_pets";
	/** Waiting pets per owner; one more deletes that owner's oldest (PET-49). */
	static final int POOL_CAP = 50;
	private static final int LINES_CAP = 20;

	enum State {
		/** Dead, comes back at its bed. */
		BED,
		/** Dead with its bed gone: a Wayward Lantern brings it back. */
		POOL,
		/** Alive, left behind in an unloaded chunk while following. */
		LOST,
		/** On a shoulder, carried by a player or inside an item: a backup, not due. */
		CARRIED
	}

	static final class Entry {
		UUID pet;
		UUID owner;
		State state;
		/** Entity type id; a record of a missing mod's pet stays. */
		String type;
		/** The pet's name as component JSON. */
		String name;
		CompoundTag data;
		/** The bed and its dimension as Domestication Innovation writes it ({@code ResourceKey.toString()}); bed null when gone. */
		BlockPos bed;
		String bedLevel = "";
		/** Dimension id where it died or was lost. */
		String level = "";
		/** Day count of that level at death. */
		long day;
		/** Game time at which it died or was lost. */
		long since;
		/** The bed could not take it: it may also come back at a lantern. */
		boolean bedFailed;
		/** In the world again, not saved there yet. */
		boolean returned;

		/** Whether a lantern may bring it back, now or from the next morning. */
		boolean inPool() {
			return state == State.POOL || state == State.LOST || state == State.BED && bedFailed;
		}

		private CompoundTag write() {
			CompoundTag tag = new CompoundTag();
			tag.putUUID("Pet", pet);
			tag.putUUID("Owner", owner);
			tag.putString("State", state.name());
			tag.putString("Type", type);
			tag.putString("Name", name);
			tag.put("Data", data);
			if (bed != null) tag.putLong("Bed", bed.asLong());
			tag.putString("BedLevel", bedLevel);
			tag.putString("Level", level);
			tag.putLong("Day", day);
			tag.putLong("Since", since);
			tag.putBoolean("BedFailed", bedFailed);
			return tag;
		}

		private static Entry read(CompoundTag tag) {
			Entry entry = new Entry();
			entry.pet = tag.getUUID("Pet");
			entry.owner = tag.getUUID("Owner");
			entry.state = State.valueOf(tag.getString("State"));
			entry.type = tag.getString("Type");
			entry.name = tag.getString("Name");
			entry.data = tag.getCompound("Data");
			entry.bed = tag.contains("Bed") ? BlockPos.of(tag.getLong("Bed")) : null;
			entry.bedLevel = tag.getString("BedLevel");
			entry.level = tag.getString("Level");
			entry.day = tag.getLong("Day");
			entry.since = tag.getLong("Since");
			entry.bedFailed = tag.getBoolean("BedFailed");
			return entry;
		}
	}

	private final List<Entry> entries = new ArrayList<>();
	/** Latest copy number per pet that came back at least once; {@code Integer.MAX_VALUE} for one that became another mob. */
	private final Map<UUID, Integer> copies = new HashMap<>();
	/** Hotbar lines for owners who were offline, as {@code type + '|' + name JSON}. */
	private final Map<UUID, List<String>> lines = new HashMap<>();
	/** Records this version cannot read, written back as they are. */
	private final ListTag unread = new ListTag();
	private boolean writeNow;

	public static PetRecords get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(PetRecords::load, PetRecords::new, NAME);
	}

	private static PetRecords load(CompoundTag tag) {
		PetRecords records = new PetRecords();
		for (Tag raw : tag.getList("Pets", Tag.TAG_COMPOUND)) {
			try {
				records.entries.add(Entry.read((CompoundTag) raw));
			} catch (RuntimeException e) {
				LOGGER.error("[creativecompat] a pet record could not be read and is kept as it is", e);
				records.unread.add(raw);
			}
		}
		for (Tag raw : tag.getList("Copies", Tag.TAG_COMPOUND)) {
			CompoundTag copy = (CompoundTag) raw;
			records.copies.put(copy.getUUID("Pet"), copy.getInt("Copy"));
		}
		for (Tag raw : tag.getList("Lines", Tag.TAG_COMPOUND)) {
			CompoundTag owner = (CompoundTag) raw;
			List<String> waiting = new ArrayList<>();
			for (Tag line : owner.getList("Lines", Tag.TAG_STRING)) waiting.add(line.getAsString());
			records.lines.put(owner.getUUID("Owner"), waiting);
		}
		return records;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag pets = new ListTag();
		entries.forEach(entry -> pets.add(entry.write()));
		pets.addAll(unread);
		tag.put("Pets", pets);
		ListTag numbers = new ListTag();
		copies.forEach((pet, copy) -> {
			CompoundTag number = new CompoundTag();
			number.putUUID("Pet", pet);
			number.putInt("Copy", copy);
			numbers.add(number);
		});
		tag.put("Copies", numbers);
		ListTag owners = new ListTag();
		lines.forEach((id, waiting) -> {
			CompoundTag owner = new CompoundTag();
			owner.putUUID("Owner", id);
			ListTag list = new ListTag();
			waiting.forEach(line -> list.add(StringTag.valueOf(line)));
			owner.put("Lines", list);
			owners.add(owner);
		});
		tag.put("Lines", owners);
		return tag;
	}

	/** As vanilla, but through a second file, so a crash while writing leaves the old one whole. */
	@Override
	public void save(File file) {
		if (!isDirty()) return;
		CompoundTag root = new CompoundTag();
		root.put("data", save(new CompoundTag()));
		root.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
		try {
			Path target = file.toPath();
			Path fresh = target.resolveSibling(target.getFileName() + ".tmp");
			Files.createDirectories(target.getParent());
			NbtIo.writeCompressed(root, fresh.toFile());
			Files.move(fresh, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			setDirty(false);
		} catch (IOException e) {
			LOGGER.error("[creativecompat] the pet records could not be saved; trying again", e);
		}
	}

	private void changed() {
		setDirty();
		writeNow = true;
	}

	/** End of every tick, and after the world's last save. */
	void write(MinecraftServer server) {
		if (!writeNow) return;
		writeNow = false;
		save(server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(NAME + ".dat").toFile());
		writeNow = isDirty();
	}

	/** Adds the record in place of an older one of the same pet. Past the cap the owner's oldest waiting pet goes. */
	void put(Entry entry) {
		entries.removeIf(old -> old.pet.equals(entry.pet));
		entries.add(entry);
		trim(entry.owner);
		changed();
	}

	/** Keeps the cap after a record joined the pool. */
	void trim(UUID owner) {
		List<Entry> pool = pool(owner);
		for (int extra = 0; extra < pool.size() - POOL_CAP; extra++) {
			Entry oldest = pool.get(extra);
			entries.remove(oldest);
			LOGGER.info("[creativecompat] pet {} of {} is gone: more than {} pets were waiting", oldest.pet, owner, POOL_CAP);
		}
		changed();
	}

	void remove(UUID pet) {
		if (entries.removeIf(entry -> entry.pet.equals(pet))) changed();
	}

	Entry find(UUID pet) {
		for (Entry entry : entries) if (entry.pet.equals(pet)) return entry;
		return null;
	}

	List<Entry> all(Predicate<Entry> test) {
		return entries.isEmpty() ? List.of() : entries.stream().filter(test).toList();
	}

	/** Pets waiting on the bed at {@code pos}, longest waiting first. */
	List<Entry> atBed(String level, BlockPos pos) {
		return all(entry -> entry.state == State.BED && !entry.returned && pos.equals(entry.bed) && entry.bedLevel.equals(level));
	}

	/** An owner's pets a lantern may bring back, longest waiting first. */
	List<Entry> pool(UUID owner) {
		return entries.isEmpty() ? List.of() : entries.stream()
				.filter(entry -> !entry.returned && entry.inPool() && entry.owner.equals(owner))
				.sorted(Comparator.comparingLong(entry -> entry.since)).toList();
	}

	/** The pet is in the world again; its record goes with the next world save. */
	void returned(Entry entry) {
		entry.returned = true;
		changed();
	}

	/** The world was saved: records of returned pets in {@code saved} have done their work. */
	void confirm(Predicate<Entry> saved) {
		if (entries.removeIf(entry -> entry.returned && saved.test(entry))) changed();
	}

	/** Latest copy number of the pet, 0 for one that never came back. */
	int copy(UUID pet) {
		return copies.getOrDefault(pet, 0);
	}

	void copy(UUID pet, int number) {
		copies.put(pet, number);
		changed();
	}

	void keepLine(UUID owner, String line) {
		List<String> waiting = lines.computeIfAbsent(owner, id -> new ArrayList<>());
		waiting.add(line);
		if (waiting.size() > LINES_CAP) waiting.remove(0);
		changed();
	}

	List<String> takeLines(UUID owner) {
		List<String> waiting = lines.remove(owner);
		if (waiting == null) return List.of();
		changed();
		return waiting;
	}

	void touch() {
		changed();
	}
}
