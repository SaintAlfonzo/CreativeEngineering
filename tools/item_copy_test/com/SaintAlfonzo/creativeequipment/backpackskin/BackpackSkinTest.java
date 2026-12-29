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
import net.minecraftforge.items.ItemStackHandler;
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

	static String shown(SkinContents contents) {
		StringBuilder out = new StringBuilder();
		for (SkinContents.Layer l : contents.layers()) {
			out.append(out.length() == 0 ? "" : " ").append(l.slot()).append(':').append(l.seed()).append(':').append(l.stack().getCount()).append(l.stack().getItem());
		}
		return out.toString();
	}

	/** What the storage pot backpack shows (plan_1.4.0_build.md B124). */
	static void contents() {
		ItemStackHandler slots = new ItemStackHandler(81);
		SkinContents pot = new SkinContents();
		check(!pot.update(slots) && pot.layers().isEmpty(), "an empty backpack shows nothing");
		slots.setStackInSlot(5, new ItemStack(Items.APPLE, 32));
		check(pot.update(slots) && !pot.update(slots), "a change is reported once");
		slots.setStackInSlot(2, new ItemStack(Items.STICK, 3));
		pot.update(slots);
		check(shown(pot).equals("5:0:1apple 2:1:1stick"), "one item a slot, the first filled at the bottom: " + shown(pot));
		slots.setStackInSlot(5, new ItemStack(Items.APPLE, 1));
		check(!pot.update(slots), "another count changes nothing");
		slots.setStackInSlot(2, new ItemStack(Items.BOWL));
		check(pot.update(slots) && shown(pot).equals("5:0:1apple 2:1:1bowl"), "another item keeps its place: " + shown(pot));
		slots.setStackInSlot(5, ItemStack.EMPTY);
		slots.setStackInSlot(0, new ItemStack(Items.CAKE));
		check(pot.update(slots) && shown(pot).equals("2:1:1bowl 0:2:1cake"), "an emptied slot leaves, a new one lies on top: " + shown(pot));

		SkinContents client = new SkinContents();
		client.read(pot.write(true));
		check(shown(client).equals(shown(pot)), "sent to the client with the items");
		SkinContents loaded = new SkinContents();
		CompoundTag saved = pot.write(false);
		check(!saved.toString().contains("cake"), "the world save holds the order, not the items");
		loaded.read(saved);
		check(loaded.update(slots) && shown(loaded).equals(shown(pot)), "order and places are the same after a reload: " + shown(loaded));
		slots.setStackInSlot(1, new ItemStack(Items.EGG));
		loaded.update(slots);
		check(shown(loaded).endsWith("1:3:1egg"), "a new item after a reload lies on top: " + shown(loaded));

		ItemStack box = new ItemStack(Items.SHULKER_BOX);
		box.getOrCreateTagElement("BlockEntityTag").put("Items", new net.minecraft.nbt.ListTag());
		slots.setStackInSlot(3, box);
		loaded.update(slots);
		check(loaded.layers().stream().noneMatch(l -> l.stack().hasTag()) && box.hasTag(), "a box is shown without its contents and keeps them");
		check(!loaded.update(slots), "and is not sent again");
		for (int i = 0; i < 81; i++) slots.setStackInSlot(i, new ItemStack(Items.APPLE));
		loaded.update(slots);
		check(loaded.layers().size() == SkinContents.MAX_LAYERS, "at most " + SkinContents.MAX_LAYERS + " items");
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

		contents();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
