// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

/**
 * Reads what a world saved before Creative Calendar and Creative Elements became Creative Atmosphere
 * (plan_creative_atmosphere.md 14, CA-19): keys under the old namespaces are renamed where they are first read, so the
 * rest of the code knows only the new names. Registry ids and the chunk capability are in the swap list
 * ({@code swaps/atmosphere_merge.json}). Never prune: a world last played before the merge can be opened at any time.
 */
public final class OldKeys {

	private OldKeys() {}

	private static final String NEW = CreativeAtmosphere.MOD_ID + ":";
	/** Whole namespaces that moved here. */
	private static final String[] OLD = {"creativeelements:", "creativecalendar:"};
	/** Keys of this code that were kept under Creative Compat's namespace. */
	private static final String[] OLD_COMPAT = {"creativecompat:burnStart", "creativecompat:burnLast"};

	/** Forge bus, before every other listener: an entity's own data, and the part of a player's that survives death. */
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide) return;
		CompoundTag data = event.getEntity().getPersistentData();
		rename(data);
		if (event.getEntity() instanceof Player && data.contains(Player.PERSISTED_NBT_TAG)) {
			rename(data.getCompound(Player.PERSISTED_NBT_TAG));
		}
	}

	/** An item's tag, renamed in place. */
	@Nullable
	public static CompoundTag tag(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		if (tag != null) rename(tag);
		return tag;
	}

	/** Renames the top-level keys of {@code tag}; a new key already there wins. */
	static void rename(CompoundTag tag) {
		List<String> old = null;
		for (String key : tag.getAllKeys()) {
			if (renamed(key) == null) continue;
			if (old == null) old = new ArrayList<>();
			old.add(key);
		}
		if (old == null) return;
		for (String key : old) {
			String to = renamed(key);
			if (!tag.contains(to)) tag.put(to, tag.get(key));
			tag.remove(key);
		}
	}

	@Nullable
	static String renamed(String key) {
		for (String ns : OLD) if (key.startsWith(ns)) return NEW + key.substring(ns.length());
		for (String k : OLD_COMPAT) if (key.equals(k)) return NEW + k.substring("creativecompat:".length());
		return null;
	}

	/** Level data whose file was renamed: the new file, else the old one's content saved under the new name. */
	public static <T extends SavedData> T data(ServerLevel level, Function<CompoundTag, T> load, Supplier<T> fresh, String name,
			String oldName) {
		var storage = level.getDataStorage();
		T d = storage.get(load, name);
		if (d != null) return d;
		d = storage.get(load, oldName);
		if (d == null) return storage.computeIfAbsent(load, fresh, name);
		storage.set(name, d);
		d.setDirty();
		return d;
	}
}
