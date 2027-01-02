// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.SaintAlfonzo.creativeloot.CreativeLoot;
import com.SaintAlfonzo.creativeloot.LootConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Treasure maps that search when they are used ({@code lootr #3}, feature_writeup/creative_loot.md). Loot gives an
 * unread map: a filled map without a map id, with the search in its tag. Using it looks around the player, off the server
 * thread, and turns one map of the stack into a normal explorer map. Nothing in reach: a message, and the map stays
 * unread for another place and remembers the area ({@link SearchedArea}), so the next search is shorter. Which
 * treasure: {@link TreasureBook}.
 */
@Mod.EventBusSubscriber(modid = CreativeLoot.MOD_ID)
public final class UnreadMap {

	public static final String TAG = "creativeloot:unread_map";
	/** In the search: the areas where nothing was found. */
	private static final String SEARCHED = "searched";
	private static final ResourceLocation BURIED_TREASURE = new ResourceLocation("minecraft", "buried_treasure");

	/** Players with a search running. Server thread only. */
	private static final Set<UUID> SEARCHING = new HashSet<>();

	private UnreadMap() {}

	public static boolean isUnread(ItemStack stack) {
		return stack.is(Items.FILLED_MAP) && stack.hasTag() && stack.getTag().contains(TAG);
	}

	static boolean isTreasure(CompoundTag search) {
		ResourceLocation destination = ResourceLocation.tryParse(search.getString("destination"));
		// Structure mods name a tag minecraft:buried_treasure that the game doesn't have
		return StructureTags.ON_TREASURE_MAPS.location().equals(destination) || BURIED_TREASURE.equals(destination);
	}

	/** The unread map for an exploration map of loot, or null when this destination isn't one of the config's. */
	public static ItemStack forLoot(TagKey<Structure> destination, MapDecoration.Type decoration, byte zoom, boolean skipKnown) {
		if (!LootConfig.TREASURE_MAPS.searchesOnUse(destination.location())) return null;
		CompoundTag search = new CompoundTag();
		search.putString("destination", destination.location().toString());
		search.putString("decoration", decoration.name());
		search.putByte("zoom", zoom);
		search.putBoolean("skipKnown", skipKnown);
		ItemStack stack = new ItemStack(Items.FILLED_MAP);
		stack.addTagElement(TAG, search);
		return stack;
	}

	@SubscribeEvent
	public static void onUse(PlayerInteractEvent.RightClickItem event) {
		if (!isUnread(event.getItemStack()) || event.getEntity() instanceof FakePlayer) return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
		if (event.getEntity() instanceof ServerPlayer player) search(player, event.getHand());
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) { SEARCHING.clear(); }

	private static void search(ServerPlayer player, InteractionHand hand) {
		UUID id = player.getUUID();
		if (!SEARCHING.add(id)) return;
		ServerLevel level = player.getLevel();
		MinecraftServer server = level.getServer();
		CompoundTag search = player.getItemInHand(hand).getTagElement(TAG).copy();
		int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
		BlockPos from = player.blockPosition();
		int blocks = Math.min(LootConfig.TREASURE_MAPS.searchBlocks.get(), LootConfig.TREASURE_MAPS.searchLimit());
		ResourceLocation destination = ResourceLocation.tryParse(search.getString("destination"));
		boolean treasure = isTreasure(search);
		String dimension = level.dimension().location().toString();
		List<SearchedArea> known = searched(search), searched = known.stream().filter(a -> a.countsFor(dimension, id)).toList();
		TreasureRecords records = TreasureRecords.of(level);
		Set<Long> passedOver = treasure ? records.book.passedOver(id) : Set.of();

		CompletableFuture<MapSearch.Result<BlockPos>> result;
		try {
			result = CompletableFuture.supplyAsync(() -> {
				if (destination == null) return new MapSearch.Result<>(null, false);
				if (treasure) return MapSearch.nearest(level, StructureTags.ON_TREASURE_MAPS, from, blocks, passedOver, searched);
				return MapSearch.nearestVanilla(level, TagKey.create(Registry.STRUCTURE_REGISTRY, destination), from, blocks, search.getBoolean("skipKnown"), searched);
			}, MapSearch.executor());
		} catch (RuntimeException e) {
			result = CompletableFuture.failedFuture(e);
		}
		result.whenComplete((ended, error) -> {
			if (error != null) CreativeLoot.LOGGER.error("[treasure] the search of a map for {} failed", destination, error);
			server.execute(() -> {
				SEARCHING.remove(id);
				if (!server.isRunning()) return;
				ServerPlayer reader = server.getPlayerList().getPlayer(id);
				if (reader == null) return;   // left the game: the map is still unread
				BlockPos target = error == null ? ended.found() : null;
				if (target == null && treasure && error == null) {
					Long other = records.book.nearestOpenedByOthers(id, from.getX(), from.getZ(), blocks);
					if (other != null) target = new ChunkPos(other).getBlockAt(9, 0, 9);
				}
				if (target == null) {
					if (error == null && ended.complete()) {
						boolean own = treasure && records.book.passedOwnMap(id, from.getX(), from.getZ(), blocks);
						remember(reader, slot, search, SearchedArea.with(known, new SearchedArea(dimension, from.getX(), from.getZ(),
								blocks - SearchedArea.MARGIN, own ? id : null)));
					}
					reader.displayClientMessage(Component.translatable("message.creativeloot.map_no_location"), true);
				} else if (read(reader, slot, search, level, target) && treasure && records.book.map(id, new ChunkPos(target).toLong())) {
					records.setDirty();
				}
			});
		});
	}

	/** Turns one unread map of the player's into the map of the target. False when the player no longer has it. */
	private static boolean read(ServerPlayer player, int slot, CompoundTag search, ServerLevel level, BlockPos target) {
		Inventory inventory = player.getInventory();
		slot = find(inventory, slot, search);
		if (slot < 0) return false;
		ItemStack unread = inventory.getItem(slot);
		ItemStack map = MapItem.create(level, target.getX(), target.getZ(), search.getByte("zoom"), true, true);
		CompoundTag tag = unread.getTag().copy();   // the name the loot table gave it
		tag.remove(TAG);
		tag.merge(map.getTag());
		map.setTag(tag);
		MapItem.renderBiomePreviewMap(level, map);
		MapItemSavedData.addTargetDecoration(map, target, "+", decoration(search.getString("decoration")));
		unread.shrink(1);
		if (unread.isEmpty()) inventory.setItem(slot, map);
		else if (!inventory.add(map)) player.drop(map, false);
		return true;
	}

	/** The slot of the map that was used, which may have moved, or -1. */
	private static int find(Inventory inventory, int slot, CompoundTag search) {
		if (matches(inventory.getItem(slot), search)) return slot;
		for (int i = 0; i < inventory.getContainerSize(); i++) if (matches(inventory.getItem(i), search)) return i;
		return -1;
	}

	private static void remember(ServerPlayer player, int slot, CompoundTag search, List<SearchedArea> areas) {
		slot = find(player.getInventory(), slot, search);
		if (slot >= 0) player.getInventory().getItem(slot).getTagElement(TAG).put(SEARCHED, save(areas));
	}

	static ListTag save(List<SearchedArea> areas) {
		ListTag list = new ListTag();
		for (SearchedArea a : areas) {
			CompoundTag tag = new CompoundTag();
			tag.putString("dimension", a.dimension());
			tag.putInt("x", a.x());
			tag.putInt("z", a.z());
			tag.putInt("radius", a.radius());
			if (a.player() != null) tag.putUUID("player", a.player());
			list.add(tag);
		}
		return list;
	}

	static List<SearchedArea> searched(CompoundTag search) {
		List<SearchedArea> areas = new ArrayList<>();
		for (Tag t : search.getList(SEARCHED, Tag.TAG_COMPOUND)) {
			CompoundTag tag = (CompoundTag) t;
			areas.add(new SearchedArea(tag.getString("dimension"), tag.getInt("x"), tag.getInt("z"), tag.getInt("radius"),
					tag.hasUUID("player") ? tag.getUUID("player") : null));
		}
		return areas;
	}

	private static boolean matches(ItemStack stack, CompoundTag search) {
		return isUnread(stack) && search.equals(stack.getTagElement(TAG));
	}

	private static MapDecoration.Type decoration(String name) {
		try {
			return MapDecoration.Type.valueOf(name);
		} catch (IllegalArgumentException e) {
			return MapDecoration.Type.RED_X;
		}
	}
}
