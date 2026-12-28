// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.backpackskin;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;

/**
 * FT07 (tooling/generators-and-tests #8): the skin and clear recipes give back the same backpack. Sophisticated Backpacks
 * keeps the contents by the {@code contentsUuid} tag and the two colors as tags, so every other tag must come through.
 */
public class BackpackSkinTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static CraftingContainer grid(ItemStack... stacks) {
		CraftingContainer inv = new CraftingContainer(new AbstractContainerMenu(null, 0) {
			@Override
			public ItemStack quickMoveStack(Player p, int i) {
				return ItemStack.EMPTY;
			}

			@Override
			public boolean stillValid(Player p) {
				return true;
			}

			@Override
			public void slotsChanged(Container c) {}
		}, 3, 3);
		for (int i = 0; i < stacks.length; i++) inv.setItem(i, stacks[i]);
		return inv;
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		((ForgeRegistry<?>) ForgeRegistries.ITEMS).unfreeze();
		((net.minecraft.core.MappedRegistry<?>) (Object) net.minecraft.core.Registry.ITEM).unfreeze();
		BackpackItem backpack = new BackpackItem();
		ForgeRegistries.ITEMS.register(new ResourceLocation("sophisticatedbackpacks", "backpack"), backpack);
		ResourceLocation id = new ResourceLocation("test", "recipe");

		ItemStack full = new ItemStack(backpack);
		CompoundTag tag = full.getOrCreateTag();
		tag.putUUID("contentsUuid", new java.util.UUID(12, 34));
		tag.putInt("clothColor", 0x112233);
		tag.putInt("borderColor", 0x445566);
		tag.putInt("inventorySlots", 81);
		full.setHoverName(Component.literal("Mine"));
		CompoundTag before = full.getTag().copy();

		BackpackSkinRecipe skin = new BackpackSkinRecipe(id, Ingredient.of(Items.BARREL, Items.STICK, Items.CHEST));
		SimpleContainer smith = new SimpleContainer(full, new ItemStack(Items.BARREL));
		check(skin.matches(smith, null), "backpack and a skin block match");
		ItemStack out = skin.assemble(smith);
		check(out.is(backpack) && out.getCount() == 1 && BackpackSkins.getSkin(out) == Blocks.BARREL, "skin set");
		CompoundTag rest = out.getTag().copy();
		rest.remove(BackpackSkins.TAG);
		check(rest.equals(before), "contents id, both colors, size and name kept");
		check(full.getTag().equals(before), "the source stack is not changed");
		ItemStack again = skin.assemble(new SimpleContainer(out, new ItemStack(Items.CHEST)));
		check(BackpackSkins.getSkin(again) == Blocks.CHEST && again.getTag().size() == out.getTag().size(), "a second skin replaces the first");
		check(!skin.matches(new SimpleContainer(full, new ItemStack(Items.STICK)), null), "an item that is no block is refused");
		check(!skin.matches(new SimpleContainer(full, new ItemStack(Items.DIRT)), null), "a block outside the list is refused");
		check(!skin.matches(new SimpleContainer(new ItemStack(Items.BARREL), new ItemStack(Items.BARREL)), null), "anything but a backpack is refused");

		BackpackSkinClearRecipe clear = new BackpackSkinClearRecipe(id);
		check(clear.matches(grid(out), null), "a skinned backpack alone matches");
		ItemStack bare = clear.assemble(grid(out));
		check(bare.is(backpack) && before.equals(bare.getTag()), "cleared: the exact data from before the skin");
		check(!clear.matches(grid(full), null) && !clear.matches(grid(out, new ItemStack(Items.STICK)), null) && !clear.matches(grid(), null),
				"no skin, a second item or an empty grid: refused");
		check(!clear.assemble(grid(BackpackSkins.withSkin(new ItemStack(backpack), Blocks.CHEST))).hasTag(), "an empty tag is dropped, so clean backpacks stay equal");
		ItemStack gone = full.copy();
		gone.getTag().putString(BackpackSkins.TAG, "removedmod:block");
		check(BackpackSkins.getSkin(gone) == null, "the skin of a removed mod reads as none");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
