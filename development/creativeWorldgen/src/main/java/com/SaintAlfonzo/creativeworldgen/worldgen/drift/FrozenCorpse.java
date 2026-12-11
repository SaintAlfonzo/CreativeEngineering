// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.drift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The frozen corpse at the bottom of a deep trap ({@code biomes #21}; plan_cold_sweat.md 2.8 WD-H7, WD-H8, corpses
 * rising, FC-1; 6.6.4). A Corpse mod corpse built from NBT, as Creative Loot's ancient corpses are (no Corpse or
 * Compat classes here):
 * <ul>
 * <li>Creative Compat's {@code creativecompat:corpse} compound with {@code Frozen} = 1 (a disrobed stray), 2 (a
 * Frostbitten without its frost layer) or 3 (with it); Compat draws the look, names it "Frozen Corpse" and raises the
 * empty corpse as a stray or a Frostbitten (corpse/FrozenCorpses). Looks 2 and 3 need Frostbitten Backport.</li>
 * <li>A stray corpse may wear boots and a chestplate (iron, or leather, chain, copper, wood or warming clothing, worn;
 * CS-100), which carry its frost (legs, upper arms);
 * the frost goes when the piece is taken. Frostbitten corpses wear nothing.</li>
 * <li>Forge persistent data {@code creativeloot:corpse_loot} = {@code creativeloot:corpse/frozen}: Creative Loot rolls
 * the cold equipment loot into the corpse when it is first opened.</li>
 * </ul>
 */
final class FrozenCorpse {
	private FrozenCorpse() {}

	static final String LOOT_KEY = "creativeloot:corpse_loot";
	static final String LOOT_TABLE = "creativeloot:corpse/frozen";
	/** Compat's corpse state compound (creativecompat corpse/CorpseDecay#TAG) and its skeleton stage. */
	static final String COMPAT_TAG = "creativecompat:corpse";
	static final byte STAGE_SKELETON = 1;
	static final byte STRAY = 1, FROSTBITTEN = 2, FROSTBITTEN_FROST = 3;

	static byte look(SnowDrifts.Cfg cfg, RandomSource r) {
		boolean bitten = ModList.get().isLoaded("frostbittenbackport");
		int a = Math.max(0, cfg.strayWeight()), b = bitten ? Math.max(0, cfg.bittenWeight()) : 0, c = bitten ? Math.max(0, cfg.frostWeight()) : 0;
		int total = a + b + c;
		if (total <= 0) return STRAY;
		int roll = r.nextInt(total);
		return roll < a ? STRAY : roll < a + b ? FROSTBITTEN : FROSTBITTEN_FROST;
	}

	/** Warming clothing (Creative Elements' clothing families that warm, CS-52) joins the armor pool (CS-100). */
	static final List<TagKey<Item>> WARMING = List.of(
			ItemTags.create(new ResourceLocation("creativeelements", "clothing/clothing_cold")),
			ItemTags.create(new ResourceLocation("creativeelements", "clothing/clothes_chilly")));

	/**
	 * A worn piece for the slot: iron at the {@code iron} share, otherwise one of leather, chain, copper (Everything
	 * Copper), wood (Immersive Armors) or a warming clothing piece that fits the slot (CS-100), each as likely; missing
	 * mods drop out of the pool.
	 */
	static ItemStack worn(boolean iron, boolean boots, RandomSource r) {
		EquipmentSlot slot = boots ? EquipmentSlot.FEET : EquipmentSlot.CHEST;
		Item pick;
		if (iron) {
			pick = boots ? Items.IRON_BOOTS : Items.IRON_CHESTPLATE;
		} else {
			List<Item> pool = new ArrayList<>();
			pool.add(boots ? Items.LEATHER_BOOTS : Items.LEATHER_CHESTPLATE);
			pool.add(boots ? Items.CHAINMAIL_BOOTS : Items.CHAINMAIL_CHESTPLATE);
			addItem(pool, boots ? "everythingcopper:copper_boots" : "everythingcopper:copper_chestplate");
			addItem(pool, boots ? "immersive_armors:wooden_boots" : "immersive_armors:wooden_chestplate");
			List<Item> warm = new ArrayList<>();
			for (TagKey<Item> tag : WARMING) {
				for (Holder<Item> h : Registry.ITEM.getTagOrEmpty(tag)) {
					if (h.value() instanceof ArmorItem a && a.getSlot() == slot && !warm.contains(h.value())) warm.add(h.value());
				}
			}
			if (!warm.isEmpty()) pool.add(warm.get(r.nextInt(warm.size())));
			pick = pool.get(r.nextInt(pool.size()));
		}
		ItemStack s = new ItemStack(pick);
		int max = s.getMaxDamage();
		if (max > 0) s.setDamageValue((int) Math.round(max * (0.2 + 0.6 * r.nextDouble())));
		return s;
	}

	private static void addItem(List<Item> pool, String id) {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		if (item != null && item != Items.AIR) pool.add(item);
	}

	private static CompoundTag slotted(ItemStack stack, int slot) {
		CompoundTag t = stack.save(new CompoundTag());
		t.putInt("Slot", slot);
		return t;
	}

	static void spawn(WorldGenLevel level, RandomSource r, SnowDrifts.Cfg cfg, BlockPos pos) {
		ServerLevel server = level.getLevel();
		byte look = look(cfg, r);
		ItemStack boots = ItemStack.EMPTY, chest = ItemStack.EMPTY;
		if (look == STRAY) {
			if (r.nextDouble() < cfg.boots()) boots = worn(r.nextDouble() < cfg.iron(), true, r);
			if (r.nextDouble() < cfg.chestplate()) chest = worn(r.nextDouble() < cfg.iron(), false, r);
		}

		CompoundTag tag = new CompoundTag();
		tag.putString("id", "corpse:corpse");
		CompoundTag death = new CompoundTag();
		death.putUUID("Id", new UUID(r.nextLong(), r.nextLong()));
		death.putUUID("PlayerUuid", new UUID(0L, 0L));
		death.putString("PlayerName", "");
		ListTag armor = new ListTag();
		// armor inventory slots: 0 feet, 1 legs, 2 chest, 3 head
		if (!boots.isEmpty()) armor.add(slotted(boots, 0));
		if (!chest.isEmpty()) armor.add(slotted(chest, 2));
		death.put("ArmorInventory", armor);
		death.put("MainInventory", new ListTag());
		death.put("OffHandInventory", new ListTag());
		ListTag equipment = new ListTag();
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack shown = slot == EquipmentSlot.FEET ? boots : slot == EquipmentSlot.CHEST ? chest : ItemStack.EMPTY;
			equipment.add(shown.save(new CompoundTag()));
		}
		death.put("Equipment", equipment);
		death.putString("Dimension", server.dimension().location().toString());
		death.putDouble("PosX", pos.getX() + 0.5);
		death.putDouble("PosY", pos.getY());
		death.putDouble("PosZ", pos.getZ() + 0.5);
		tag.put("Death", death);

		CompoundTag state = new CompoundTag();
		state.putByte("Frozen", look);
		state.putByte("Stage", STAGE_SKELETON);
		tag.put(COMPAT_TAG, state);
		CompoundTag forge = new CompoundTag();
		forge.putString(LOOT_KEY, LOOT_TABLE);
		tag.put("ForgeData", forge);

		Entity e = EntityType.loadEntityRecursive(tag, server, ent -> {
			ent.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, r.nextFloat() * 360.0F, 0.0F);
			return ent;
		});
		if (e != null) level.addFreshEntity(e);
	}
}
