// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.gear;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.List;

/** Grindstone click repair and renaming, dragon weapon numbers, magic weapon hits. Run by tools/test_gear.sh. */
public final class GearTest {

	private static int checks;
	private static int fails;

	private static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	private static void same(double got, double want, String what) {
		check(Math.abs(got - want) < 1.0E-4, what + ": " + got + " (want " + want + ")");
	}

	/** Durability left after each click until nothing changes. */
	private static List<Integer> clicks(int left, int max, boolean material) {
		List<Integer> out = new ArrayList<>();
		for (int i = 0; i < 50; i++) {
			int next = GrindstoneRepair.repaired(left, max, material);
			if (next == left) break;
			out.add(left = next);
		}
		return out;
	}

	private static ItemStack worn(net.minecraft.world.item.Item item, int left) {
		ItemStack stack = new ItemStack(item);
		stack.setDamageValue(stack.getMaxDamage() - left);
		return stack;
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		repairMath();
		repairClick();
		rename();
		room();
		weapons();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}

	private static void repairMath() {
		check(clicks(1, 250, false).equals(List.of(26, 51, 76, 83)), "250 durability from 1, free: " + clicks(1, 250, false));
		check(clicks(1, 250, true).equals(List.of(108, 133, 158, 166)), "250 durability from 1, material: " + clicks(1, 250, true));
		check(clicks(125, 250, false).isEmpty(), "50 %, free: nothing");
		check(GrindstoneRepair.repaired(125, 250, true) == 150, "50 %, material: 60 %");
		check(GrindstoneRepair.repaired(83, 250, true) == 108, "at the free cap, material: 108");
		boolean under = true, rising = true;
		for (int max = 1; max <= 5000; max++) {
			for (int left : new int[] {1, max / 4, max / 3, max / 2, max}) {
				int free = GrindstoneRepair.repaired(left, max, false), paid = GrindstoneRepair.repaired(left, max, true);
				// A burned tool gives a whole ingot from left / max >= 1/3 up.
				under &= free == left || free / (double) max < 1.0 / 3.0;
				under &= paid == left || paid / (double) max <= 2.0 / 3.0;
				rising &= free >= left && paid >= left;
			}
		}
		check(under, "free repair ends under 1/3 and material repair at most at 2/3, for 1 to 5000 durability");
		check(rising, "a click never lowers the durability");
	}

	private static void repairClick() {
		ItemStack sword = worn(Items.IRON_SWORD, 1);
		check(GrindstoneRepair.click(sword, true, false) == GrindstoneRepair.Click.REPAIR, "worn sword: repair");
		check(GrindstoneRepair.click(sword, false, true) == GrindstoneRepair.Click.PASS, "item not allowed: pass");
		check(GrindstoneRepair.click(new ItemStack(Items.IRON_SWORD), true, true) == GrindstoneRepair.Click.PASS, "unworn sword: pass");
		check(GrindstoneRepair.click(new ItemStack(Items.STICK), true, true) == GrindstoneRepair.Click.PASS, "stick: pass");
		check(GrindstoneRepair.click(worn(Items.IRON_SWORD, 83), true, false) == GrindstoneRepair.Click.HOLD, "at the free cap: hold");
		check(GrindstoneRepair.click(worn(Items.IRON_SWORD, 166), true, true) == GrindstoneRepair.Click.HOLD, "at the material cap: hold");

		ItemStack sharp = worn(Items.IRON_SWORD, 1);
		sharp.enchant(Enchantments.SHARPNESS, 3);
		check(GrindstoneRepair.click(sharp, true, true) == GrindstoneRepair.Click.ENCHANTED, "enchanted: refused");
		ItemStack sharpCapped = worn(Items.IRON_SWORD, 100);
		sharpCapped.enchant(Enchantments.SHARPNESS, 3);
		check(GrindstoneRepair.click(sharpCapped, true, false) == GrindstoneRepair.Click.HOLD, "enchanted and over the cap: no message");

		ItemStack cursed = worn(Items.IRON_SWORD, 1);
		cursed.enchant(Enchantments.VANISHING_CURSE, 1);
		cursed.setRepairCost(7);
		cursed.setHoverName(Component.literal("Old"));
		CompoundTag rune = new CompoundTag();
		rune.putString("id", "quark:blue_rune");
		cursed.getOrCreateTag().putBoolean("quark:RuneAttached", true);
		cursed.getOrCreateTag().put("quark:RuneColor", rune);
		cursed.getOrCreateTag().putString("Trim", "kept");
		check(GrindstoneRepair.click(cursed, true, false) == GrindstoneRepair.Click.REPAIR, "only a curse: repair");
		GrindstoneRepair.repair(cursed, false);
		check(cursed.getMaxDamage() - cursed.getDamageValue() == 26, "repaired to 26");
		check(cursed.getBaseRepairCost() == 0, "anvil cost reset");
		check(!cursed.getTag().contains("quark:RuneAttached") && !cursed.getTag().contains("quark:RuneColor"), "rune color removed");
		check(cursed.getEnchantmentTags().size() == 1 && cursed.getHoverName().getString().equals("Old")
				&& cursed.getTag().getString("Trim").equals("kept"), "curse, name and other data kept");
	}

	private static void rename() {
		ItemStack none = ItemStack.EMPTY;
		ItemStack sharp = worn(Items.IRON_SWORD, 40);
		sharp.enchant(Enchantments.SHARPNESS, 3);
		sharp.setRepairCost(3);
		check(GrindstoneRename.result(sharp, none, null).isEmpty(), "nothing typed: no rename");
		check(GrindstoneRename.result(sharp, none, "").isEmpty(), "blank, no custom name: no rename");
		ItemStack named = GrindstoneRename.result(none, sharp, "Biter");
		check(named.getHoverName().getString().equals("Biter") && !sharp.hasCustomHoverName(), "renamed copy, input untouched");
		ItemStack back = named.copy();
		back.resetHoverName();
		check(ItemStack.matches(back, sharp), "only the name differs: enchantments, wear and anvil cost kept");
		check(GrindstoneRename.result(named, none, "Biter").isEmpty(), "same custom name: no rename");
		check(ItemStack.matches(GrindstoneRename.result(named, none, " "), sharp), "blank: custom name removed");
		check(GrindstoneRename.result(sharp, sharp.copy(), "Biter").isEmpty(), "two items: no rename");
		ItemStack stones = new ItemStack(Items.STONE, 64);
		check(GrindstoneRename.result(stones, none, "Rock").getCount() == 64, "a whole stack is renamed");
		check(GrindstoneRename.sameItem(stones, new ItemStack(Items.STONE, 3)), "same item, other count: the typed name stays");
		check(!GrindstoneRename.sameItem(stones, new ItemStack(Items.DIRT)) && !GrindstoneRename.sameItem(stones, none)
				&& !GrindstoneRename.sameItem(none, stones) && GrindstoneRename.sameItem(none, none), "another item: the typed name goes");
		check("ab".equals(GrindstoneRename.clean("a\u00a7b")) && GrindstoneRename.clean("x".repeat(51)) == null, "name filtered, 50 characters at most");
	}

	private static void room() {
		SimpleContainer inventory = new SimpleContainer(3);
		List<Slot> slots = new ArrayList<>();
		for (int i = 0; i < 3; i++) slots.add(new Slot(inventory, i, 0, 0));
		ItemStack stones = new ItemStack(Items.STONE, 64);
		inventory.setItem(0, new ItemStack(Items.DIRT, 64));
		inventory.setItem(1, new ItemStack(Items.STONE, 60));
		inventory.setItem(2, new ItemStack(Items.STONE, 5));
		check(!GrindstoneRename.fits(slots, 0, 3, stones), "4 + 59 room for 64: does not fit");
		inventory.setItem(2, new ItemStack(Items.STONE, 4));
		check(GrindstoneRename.fits(slots, 0, 3, stones), "4 + 60 room for 64: fits");
		inventory.setItem(1, ItemStack.EMPTY);
		check(GrindstoneRename.fits(slots, 0, 3, new ItemStack(Items.IRON_SWORD)), "an empty slot: a sword fits");
		inventory.setItem(1, new ItemStack(Items.IRON_SWORD));
		check(!GrindstoneRename.fits(slots, 0, 3, new ItemStack(Items.IRON_SWORD)), "unstackable, no empty slot: does not fit");
	}

	private static void weapons() throws Exception {
		same(DragonSpecials.crossbowBase(3.5, 2.0), 4.0, "dragon crossbow arrow base 3.5 at factor 2");
		same(DragonSpecials.meleeBonus(18.0), 9.0, "trident attribute for 18 damage in the tooltip");

		java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
		f.setAccessible(true);
		Zombie zombie = (Zombie) ((sun.misc.Unsafe) f.get(null)).allocateInstance(Zombie.class);
		DamageSource hit = DamageSource.mobAttack(zombie);
		check(MagicWeapons.isMelee(hit), "mob hit is a melee hit");
		check(!MagicWeapons.isMelee(DamageSource.thorns(zombie)), "thorns are not");
		check(!MagicWeapons.isMelee(DamageSource.indirectMagic(zombie, zombie)), "a spell is not");
		check(!MagicWeapons.isMelee(DamageSource.GENERIC), "a source without an attacker is not");
		MagicWeapons.makeMagic(hit);
		check(hit.isMagic() && hit.isBypassArmor() && !hit.isBypassInvul(), "magic weapon hit: magic, ignores armor");
	}
}
