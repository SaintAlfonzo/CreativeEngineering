// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.gear;

import com.SaintAlfonzo.creativeequipment.CreativeEquipment;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Rose gold armor, weapons and tools (rows gear-tuning #9 and #11, plan_scratchpad_1214.md R58, R62). Every stat is the better one
 * of the pack's copper gear and vanilla gold: copper's damage, durability (180), mining level (1), armor and
 * knockback resistance; gold's mining speed (12) and enchantability (22, armor 25). Piglins treat the armor as gold. It
 * never ages. Recipes: kubejs/data/creativeequipment/kubejs/equipment/rose_gold_gear.js.
 */
public final class RoseGoldGear {

	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeEquipment.NS);

	private static Ingredient repair() {
		return Ingredient.of(ItemTags.create(new ResourceLocation("forge", "ingots/rose_gold")));
	}

	/** Not in the TierSortingRegistry, like copper's (CEQTiers): the mining level decides. */
	private static final ForgeTier TIER = new ForgeTier(1, 180, 12.0F, 1.5F, 22, BlockTags.NEEDS_STONE_TOOL, RoseGoldGear::repair);
	/** Gold's hoe hits for 1, copper's for 0.5. */
	private static final ForgeTier HOE_TIER = new ForgeTier(1, 180, 12.0F, 2.0F, 22, BlockTags.NEEDS_STONE_TOOL, RoseGoldGear::repair);

	private static final ArmorMaterial ARMOR = new ArmorMaterial() {
		// feet, legs, chest, head
		private final int[] durability = {144, 168, 180, 120};
		private final int[] defense = {2, 4, 5, 2};

		@Override
		public int getDurabilityForSlot(EquipmentSlot slot) {
			return durability[slot.getIndex()];
		}

		@Override
		public int getDefenseForSlot(EquipmentSlot slot) {
			return defense[slot.getIndex()];
		}

		@Override
		public int getEnchantmentValue() {
			return 25;
		}

		@Override
		public SoundEvent getEquipSound() {
			return SoundEvents.ARMOR_EQUIP_GOLD;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return repair();
		}

		@Override
		public String getName() {
			return CreativeEquipment.NS + ":rose_gold";
		}

		@Override
		public float getToughness() {
			return 0.0F;
		}

		@Override
		public float getKnockbackResistance() {
			return 0.1F;
		}
	};

	private RoseGoldGear() {}

	public static void register(IEventBus modEventBus) {
		ITEMS.register("rose_gold_sword", () -> new SwordItem(TIER, 3, -2.4F, combat()));
		ITEMS.register("rose_gold_pickaxe", () -> new PickaxeItem(TIER, 1, -2.8F, tools()));
		ITEMS.register("rose_gold_axe", () -> new AxeItem(TIER, 6.0F, -3.0F, tools()));
		ITEMS.register("rose_gold_shovel", () -> new ShovelItem(TIER, 1.5F, -3.0F, tools()));
		ITEMS.register("rose_gold_hoe", () -> new HoeItem(HOE_TIER, -2, -1.0F, tools()));
		ITEMS.register("rose_gold_helmet", () -> new Armor(EquipmentSlot.HEAD));
		ITEMS.register("rose_gold_chestplate", () -> new Armor(EquipmentSlot.CHEST));
		ITEMS.register("rose_gold_leggings", () -> new Armor(EquipmentSlot.LEGS));
		ITEMS.register("rose_gold_boots", () -> new Armor(EquipmentSlot.FEET));
		ITEMS.register(modEventBus);
	}

	private static Item.Properties tools() {
		return new Item.Properties().tab(CreativeModeTab.TAB_TOOLS);
	}

	private static Item.Properties combat() {
		return new Item.Properties().tab(CreativeModeTab.TAB_COMBAT);
	}

	private static final class Armor extends ArmorItem {

		private Armor(EquipmentSlot slot) {
			super(ARMOR, slot, combat());
		}

		@Override
		public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
			return true;
		}
	}
}
