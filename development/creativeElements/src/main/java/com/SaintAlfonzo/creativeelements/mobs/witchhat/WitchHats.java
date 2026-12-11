// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.mobs.witchhat;

import com.SaintAlfonzo.creativeelements.CreativeElements;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.util.function.Supplier;

/**
 * Witch hats (row {@code temperature #81}, plan_cold_sweat.md 11.4, CS-75): Witch Mobility's four hats, ported when the
 * mod left the pack (old worlds swap {@code witchmobility:*} into these ids, {@code swaps/witch_hats.json}). Apprentice
 * and master tiers ({@link WitchHatRules}); smithing, witch drops and chest loot are Creative Elements' scripts
 * ({@code kubejs/data/creativeelements/kubejs/witch_hats.js}); temperature counts them as hats (temperature_tags.js).
 */
public final class WitchHats {
	private WitchHats() {}

	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeElements.MOD_ID);

	static final ArmorMaterial APPRENTICE = new Material("apprentice_witch_hat", WitchHatRules.APPRENTICE_DURABILITY_MULT,
			WitchHatRules.APPRENTICE_DEFENSE, WitchHatRules.APPRENTICE_ENCHANTABILITY, () -> Ingredient.of(Items.LEATHER));
	static final ArmorMaterial GOLD = master("gold_witch_hat", () -> Ingredient.of(Items.GOLD_INGOT));
	static final ArmorMaterial AMETHYST = master("amethyst_witch_hat", () -> Ingredient.of(Items.AMETHYST_SHARD));
	static final ArmorMaterial DIAMOND = master("diamond_witch_hat", () -> Ingredient.of(Items.DIAMOND));

	public static final RegistryObject<Item> APPRENTICE_WITCH_HAT = hat("apprentice", APPRENTICE, WitchHatRules.APPRENTICE_MAGIC_CUT);
	public static final RegistryObject<Item> GOLD_WITCH_HAT = hat("gold", GOLD, WitchHatRules.MASTER_MAGIC_CUT);
	public static final RegistryObject<Item> AMETHYST_WITCH_HAT = hat("amethyst", AMETHYST, WitchHatRules.MASTER_MAGIC_CUT);
	public static final RegistryObject<Item> DIAMOND_WITCH_HAT = hat("diamond", DIAMOND, WitchHatRules.MASTER_MAGIC_CUT);

	private static ArmorMaterial master(String name, Supplier<Ingredient> repair) {
		return new Material(name, WitchHatRules.MASTER_DURABILITY_MULT, WitchHatRules.MASTER_DEFENSE,
				WitchHatRules.MASTER_ENCHANTABILITY, repair);
	}

	private static RegistryObject<Item> hat(String variant, ArmorMaterial material, float cut) {
		return ITEMS.register(variant + "_witch_hat",
				() -> new WitchHatItem(variant, material, cut, new Item.Properties().tab(CreativeModeTab.TAB_COMBAT)));
	}

	public static void register(IEventBus modBus) {
		software.bernie.geckolib3.GeckoLib.initialize();
		ITEMS.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(WitchHats::onHurt);
	}

	/** A worn witch hat cuts magic damage (potions, evoker fangs, Wither and Poison ticks: {@code isMagic}). */
	static void onHurt(LivingHurtEvent e) {
		if (!e.getSource().isMagic()) return;
		LivingEntity mob = e.getEntity();
		ItemStack head = mob.getItemBySlot(EquipmentSlot.HEAD);
		if (head.getItem() instanceof WitchHatItem hat) {
			e.setAmount(WitchHatRules.magicDamage(e.getAmount(), hat.magicCut()));
		}
	}

	/** One helmet's armor material; only the head slot is used. */
	private record Material(String name, int durabilityMult, int defense, int enchantability,
			Supplier<Ingredient> repair) implements ArmorMaterial {
		@Override
		public int getDurabilityForSlot(EquipmentSlot slot) {
			return 11 * durabilityMult;
		}

		@Override
		public int getDefenseForSlot(EquipmentSlot slot) {
			return slot == EquipmentSlot.HEAD ? defense : 0;
		}

		@Override
		public int getEnchantmentValue() {
			return enchantability;
		}

		@Override
		public SoundEvent getEquipSound() {
			return SoundEvents.ARMOR_EQUIP_LEATHER;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return repair.get();
		}

		@Override
		public String getName() {
			return CreativeElements.MOD_ID + ":" + name;
		}

		@Override
		public float getToughness() {
			return 0.0F;
		}

		@Override
		public float getKnockbackResistance() {
			return 0.0F;
		}
	}
}
