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
 * <li>Every corpse carries a kit ({@link #kit}, CS-101, row {@code corpses #13}): poor vanilla food, torches, 1 to 5
 * wood, stone or copper tools (worn), logs and saplings of its biome, supercooled waterskins, and in the offhand a
 * copper or rarely iron shield (or the torches or food); a tool may be in the main hand. It rises once only its worn
 * armor and held items are left, wearing and holding those (Compat's FrozenCorpses.riseReady; ruling R3, row
 * temperature #114).</li>
 * <li>Forge persistent data {@code creativeloot:corpse_loot} = {@code creativeloot:corpse/frozen}: Creative Loot rolls
 * the cold equipment loot, and at 65% 2 to 8 items of the igloo chest's main pool (CS-158, CS-192), into the
 * corpse's free slots when it is first opened.</li>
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

	/** Warm clothing (Creative Atmosphere's clothing families that warm, CS-52; renamed in temperature #106) joins the armor pool (CS-100). */
	static final List<TagKey<Item>> WARMING = List.of(
			ItemTags.create(new ResourceLocation("creativeatmosphere", "clothing/warm_cold")),
			ItemTags.create(new ResourceLocation("creativeatmosphere", "clothing/warm_chilly")));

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

	// ── the kit (CS-101, CS-158) ───────────────────────────────────────────

	/** Poor vanilla food, weighted: bread most of all. */
	static final String[] FOOD = {"minecraft:bread", "minecraft:bread", "minecraft:bread", "minecraft:potato",
			"minecraft:potato", "minecraft:beetroot", "minecraft:dried_kelp", "minecraft:apple"};
	static final String[] TOOLS = {"pickaxe", "axe", "shovel", "sword", "hoe"};
	/** Tool count weights for 1 to 5 tools: each more tool half as likely. */
	static final int[] TOOL_COUNT_WEIGHTS = {16, 8, 4, 2, 1};
	/** Woods read from the biome id (CS-158); none found -> spruce. Longer names first (dark_oak before oak). */
	static final String[] WOODS = {"dark_oak", "mangrove", "jungle", "acacia", "birch", "cherry", "spruce", "oak"};
	/** Offhand: shield, torches, food (weights; shield 20%, CS-158, was 70%); an iron shield (minecraft:shield) at
	 * {@link #IRON_SHIELD}. */
	static final int SHIELD_W = 20, TORCH_W = 40, FOOD_W = 40;
	static final double IRON_SHIELD = 0.15, TOOL_IN_HAND = 0.5;
	/** A supercooled skin: Creative Atmosphere's water mark and Cold Sweat's temperature for about -6 C (the fridge's
	 * water, Supercooled#FRIDGE_WATER 17.5 -> 17.5 - 50). */
	static final double SKIN_TEMP = 17.5 - 50;

	/** The kit: main inventory stacks (a held tool first) and the offhand stack. */
	record Kit(List<ItemStack> main, ItemStack mainHand, ItemStack offhand) {}

	static Kit kit(RandomSource r, String biomePath) {
		List<ItemStack> main = new ArrayList<>();
		ItemStack food = stack(FOOD[r.nextInt(FOOD.length)], 1 + r.nextInt(3));
		ItemStack torches = stack("minecraft:torch", 2 + r.nextInt(5));

		List<ItemStack> tools = new ArrayList<>();
		int n = weighted(r, TOOL_COUNT_WEIGHTS) + 1;
		List<String> kinds = new ArrayList<>(List.of(TOOLS));
		for (int i = 0; i < n && !kinds.isEmpty(); i++) {
			String kind = kinds.remove(r.nextInt(kinds.size()));
			ItemStack t = tool(kind, r);
			if (!t.isEmpty()) tools.add(t);
		}

		String wood = wood(biomePath);
		ItemStack logs = stack("minecraft:" + wood + "_log", 2 + r.nextInt(5));
		ItemStack saplings = stack(wood.equals("mangrove") ? "minecraft:mangrove_propagule" : "minecraft:" + wood + "_sapling", 1 + r.nextInt(3));
		if (saplings.isEmpty()) saplings = stack("minecraft:spruce_sapling", 1 + r.nextInt(3));
		if (logs.isEmpty()) logs = stack("minecraft:spruce_log", 2 + r.nextInt(5));

		ItemStack skins = stack("cold_sweat:filled_waterskin", 1);
		if (!skins.isEmpty()) {
			CompoundTag tag = skins.getOrCreateTag();
			tag.putDouble("Temperature", SKIN_TEMP);
			tag.putBoolean("creativeatmosphere:water", true);
		}

		ItemStack offhand;
		int o = weighted(r, new int[] {SHIELD_W, TORCH_W, FOOD_W});
		if (o == 0) {
			ItemStack copper = stack("creativeequipment:copper_shield", 1);
			offhand = r.nextDouble() < IRON_SHIELD || copper.isEmpty() ? new ItemStack(Items.SHIELD) : copper;
			wear(offhand, r);
		} else if (o == 1) {
			offhand = torches;
			torches = ItemStack.EMPTY;
		} else {
			offhand = food;
			food = ItemStack.EMPTY;
		}

		ItemStack held = ItemStack.EMPTY;
		if (!tools.isEmpty() && r.nextDouble() < TOOL_IN_HAND) held = tools.remove(0);
		if (!held.isEmpty()) main.add(held);
		for (ItemStack s : List.of(food, torches)) if (!s.isEmpty()) main.add(s);
		main.addAll(tools);
		for (ItemStack s : List.of(logs, saplings, skins)) if (!s.isEmpty()) main.add(s);
		return new Kit(main, held, offhand);
	}

	/** The wood named in the biome id, else spruce. */
	static String wood(String biomePath) {
		for (String w : WOODS) if (biomePath.contains(w)) return w;
		return "spruce";
	}

	private static ItemStack tool(String kind, RandomSource r) {
		List<String> mats = new ArrayList<>(List.of("minecraft:wooden_", "minecraft:stone_", "everythingcopper:copper_"));
		while (!mats.isEmpty()) {
			ItemStack s = stack(mats.remove(r.nextInt(mats.size())) + kind, 1);
			if (!s.isEmpty()) {
				wear(s, r);
				return s;
			}
		}
		return ItemStack.EMPTY;
	}

	/** Random durability: 10 to 90 percent worn. */
	private static void wear(ItemStack s, RandomSource r) {
		int max = s.getMaxDamage();
		if (max > 0) s.setDamageValue((int) Math.round(max * (0.1 + 0.8 * r.nextDouble())));
	}

	private static int weighted(RandomSource r, int[] w) {
		int total = 0;
		for (int x : w) total += x;
		int roll = r.nextInt(total);
		for (int i = 0; i < w.length; i++) {
			if (roll < w[i]) return i;
			roll -= w[i];
		}
		return w.length - 1;
	}

	private static ItemStack stack(String id, int count) {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, count);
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
		String biome = level.getBiome(pos).unwrapKey().map(k -> k.location().getPath()).orElse("");
		Kit kit = kit(r, biome);
		ListTag main = new ListTag();
		for (int i = 0; i < kit.main().size(); i++) main.add(slotted(kit.main().get(i), i));
		death.put("MainInventory", main);
		ListTag off = new ListTag();
		if (!kit.offhand().isEmpty()) off.add(slotted(kit.offhand(), 0));
		death.put("OffHandInventory", off);
		ListTag equipment = new ListTag();
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack shown = switch (slot) {
				case FEET -> boots;
				case CHEST -> chest;
				case MAINHAND -> kit.mainHand();
				case OFFHAND -> kit.offhand();
				default -> ItemStack.EMPTY;
			};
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
