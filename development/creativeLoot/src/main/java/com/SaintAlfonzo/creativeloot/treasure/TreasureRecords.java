// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.SaintAlfonzo.creativeloot.CreativeLoot;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * A dimension's {@link TreasureBook}, saved as {@code data/creativeloot_treasure.dat}. An opening is seen when a chest
 * rolls its buried treasure table: a Lootr chest rolls once for every player who opens it, a plain chest once for the
 * first. Chests opened before this was added are not in it.
 */
public final class TreasureRecords extends SavedData {

	private static final String NAME = "creativeloot_treasure";
	private static final ResourceLocation TABLE = new ResourceLocation("minecraft", "chests/buried_treasure");

	public final TreasureBook book = new TreasureBook();

	public static TreasureRecords of(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TreasureRecords::load, TreasureRecords::new, NAME);
	}

	/** LootTable.fill, from mixin.LootTableFillMixin: every container fill, so the id is checked first. */
	public static void onFill(ResourceLocation table, LootContext context) {
		if (!TABLE.equals(table)) return;
		Vec3 at = context.getParamOrNull(LootContextParams.ORIGIN);
		ServerLevel level = context.getLevel();
		if (at == null || level == null || !level.getServer().isSameThread()) return;
		UUID player = context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof ServerPlayer p ? p.getUUID() : TreasureBook.NOBODY;
		TreasureRecords records = of(level);
		if (records.book.open(new ChunkPos(new BlockPos(at)).toLong(), player)) records.setDirty();
	}

	private static TreasureRecords load(CompoundTag tag) {
		TreasureRecords records = new TreasureRecords();
		try {
			for (Tag t : tag.getList("opened", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				for (Tag player : entry.getList("players", Tag.TAG_INT_ARRAY))
					records.book.open(entry.getLong("chunk"), net.minecraft.nbt.NbtUtils.loadUUID(player));
			}
			for (Tag t : tag.getList("mapped", Tag.TAG_COMPOUND)) {
				CompoundTag entry = (CompoundTag) t;
				for (long chunk : entry.getLongArray("chunks")) records.book.map(entry.getUUID("player"), chunk);
			}
		} catch (RuntimeException e) {
			CreativeLoot.LOGGER.warn("[treasure] {} is damaged, kept what could be read: {}", NAME, e.toString());
		}
		return records;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag opened = new ListTag();
		for (Map.Entry<Long, Set<UUID>> e : book.opened().entrySet()) {
			ListTag players = new ListTag();
			e.getValue().forEach(id -> players.add(net.minecraft.nbt.NbtUtils.createUUID(id)));
			CompoundTag entry = new CompoundTag();
			entry.putLong("chunk", e.getKey());
			entry.put("players", players);
			opened.add(entry);
		}
		ListTag mapped = new ListTag();
		for (Map.Entry<UUID, Set<Long>> e : book.mapped().entrySet()) {
			CompoundTag entry = new CompoundTag();
			entry.putUUID("player", e.getKey());
			entry.putLongArray("chunks", e.getValue().stream().mapToLong(Long::longValue).toArray());
			mapped.add(entry);
		}
		tag.put("opened", opened);
		tag.put("mapped", mapped);
		return tag;
	}
}
