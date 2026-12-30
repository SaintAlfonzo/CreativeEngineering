// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.swap;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/** Wood removals (performance-and-server #53): block entity retype, track materials, which woods the lists cut. */
public final class BlockCutsTest {
	private static int ran;
	private static int failed;

	private static void check(String name, boolean ok) {
		ran++;
		if (!ok) failed++;
		System.out.println((ok ? "ok   " : "FAIL ") + name);
	}

	private static CompoundTag saved(String id) {
		CompoundTag item = new CompoundTag();
		item.putString("id", "minecraft:diamond");
		item.putByte("Count", (byte) 7);
		item.putByte("Slot", (byte) 3);
		ListTag items = new ListTag();
		items.add(item);
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id);
		tag.putInt("x", 1);
		tag.put("Items", items);
		return tag;
	}

	private static void retype() {
		Map<String, String> table = Map.of("everycomp:q_chest", "quark:variant_chest");
		CompoundTag chest = saved("everycomp:q_chest");
		CompoundTag before = chest.copy();
		CompoundTag out = BlockEntityRetype.retype(chest, table, "quark:variant_chest"::equals);
		check("listed type on a swapped block changes", out.getString("id").equals("quark:variant_chest"));
		check("contents and position are kept", out.get("Items").equals(before.get("Items")) && out.getInt("x") == 1);
		check("the saved tag is not edited", out != chest && chest.equals(before));
		check("a kept wood's block keeps its type", BlockEntityRetype.retype(chest, table, "everycomp:q_chest"::equals) == chest);
		check("a block both types fit keeps its type", BlockEntityRetype.retype(chest, table, id -> true) == chest);
		check("a block neither type fits is left alone", BlockEntityRetype.retype(chest, table, id -> false) == chest);
		CompoundTag other = saved("minecraft:barrel");
		check("an unlisted type is left alone", BlockEntityRetype.retype(other, table, id -> false) == other);
		CompoundTag none = new CompoundTag();
		check("a tag with no id is left alone", BlockEntityRetype.retype(none, table, id -> true) == none);
	}

	/** The block side with real vanilla types: barrel stands for the Every Compat type, chest for the base mod's. */
	private static void onBlocks() throws ReflectiveOperationException {
		Map<String, String> table = Map.of("minecraft:barrel", "minecraft:chest", "gone:type", "minecraft:chest");
		CompoundTag tag = saved("minecraft:barrel");
		check("on a chest block", id(table, Blocks.CHEST, tag).equals("minecraft:chest"));
		check("on a barrel block", id(table, Blocks.BARREL, tag).equals("minecraft:barrel"));
		check("on another block entity block", id(table, Blocks.FURNACE, tag).equals("minecraft:barrel"));
		check("on a block with no block entity", id(table, Blocks.STONE, tag).equals("minecraft:barrel"));
		check("a listed type no mod registers any more", id(table, Blocks.CHEST, saved("gone:type")).equals("minecraft:chest"));
		// handcrafted:storage does not list Handcrafted's drawers as valid blocks, though they make that type
		Field valid = BlockEntityType.class.getDeclaredField("validBlocks");
		valid.setAccessible(true);
		Object was = valid.get(BlockEntityType.CHEST);
		valid.set(BlockEntityType.CHEST, Set.of());
		check("a type that forgot its block still fits it", !BlockEntityType.CHEST.isValid(Blocks.CHEST.defaultBlockState())
				&& id(table, Blocks.CHEST, tag).equals("minecraft:chest"));
		valid.set(BlockEntityType.CHEST, was);
	}

	private static String id(Map<String, String> table, Block block, CompoundTag tag) {
		return BlockEntityRetype.onLoad(BlockPos.ZERO, block.defaultBlockState(), tag, table).getString("id");
	}

	private static void tracks() {
		for (String wood : new String[] {"create_dd:rose", "create_dd:smoked", "create_dd:rubber", "create_dd:spirit",
				"biomesoplenty:cherry", "biomesoplenty:dead", "biomesoplenty:fir", "biomesoplenty:hellbark",
				"biomesoplenty:jacaranda", "biomesoplenty:magic", "biomesoplenty:mahogany", "biomesoplenty:palm",
				"biomesoplenty:redwood", "biomesoplenty:umbran", "biomesoplenty:willow"}) {
			check(wood + " curves in three gauges", BlockCuts.trackMaterial(wood).equals("railways:oak")
					&& BlockCuts.trackMaterial(wood + "_wide").equals("railways:oak_wide")
					&& BlockCuts.trackMaterial(wood + "_narrow").equals("railways:oak_narrow"));
		}
		for (String name : new String[] {"create:andesite", "railways:oak_wide", "railways:spruce", "quark:azalea_wide", "smoked",
				"create_dd:rubber_", "create_dd:unknown_wide", ":", "", "biomesoplenty:"})
			check("'" + name + "' passes through", BlockCuts.trackMaterial(name).equals(name));
		check("null passes through", BlockCuts.trackMaterial(null) == null);
	}

	private static void lists() {
		for (String wood : new String[] {"Rose", "Smoked", "Rubber", "Spirit"}) check("D&D " + wood + " is cut", BlockCuts.isDesiresWoodCut(wood));
		for (String wood : new String[] {"rose", "smoked", "rubber", "spirit"}) check("D&D " + wood + " track is cut", BlockCuts.isDesiresTrackCut(wood));
		check("a Biomes O' Plenty track is cut", BlockCuts.isBopTrackCut("fir") && !BlockCuts.isBopTrackCut("oak"));
		check("Lightman's and Dramatic Doors woods are cut", BlockCuts.isLightmansModCut("biomesoplenty") && BlockCuts.isLightmansModCut("quark")
				&& BlockCuts.isDramaticDoorsBopCut());
		check("Lightman's calls for other mods run", !BlockCuts.isLightmansModCut("ftbchunks") && !BlockCuts.isLightmansModCut("byg") && !BlockCuts.isLightmansModCut(null));
		for (String kept : new String[] {"create_dd:rubber", "create_dd:raw_rubber", "create_dd:rubber_block", "create_dd:raw_rubber_block",
				"create_dd:padded_rubber", "myrtrees:rubberwood_planks", "upgrade_aquatic:river_planks"})
			check(kept + " stays", !BlockCuts.isModCut(kept));
		check("driftwood traders go (B160)", BlockCuts.isEveryCompatCut("lc/upgrade_aquatic/shelf_driftwood"));
		check("cherry and twisted traders go", BlockCuts.isEveryCompatCut("lc/vinery/shelf_cherry") && BlockCuts.isEveryCompatCut("lc/architects_palette/shelf_twisted"));
	}

	public static void main(String[] args) throws ReflectiveOperationException {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		retype();
		onBlocks();
		tracks();
		lists();
		System.out.println(failed == 0 ? "ALL " + ran + " OK" : failed + " FAILED of " + ran);
		System.exit(failed == 0 ? 0 : 1);
	}
}
