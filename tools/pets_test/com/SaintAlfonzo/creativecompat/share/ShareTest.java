// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.share;

import java.util.UUID;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Headless checks of sharing in chat (mod-integration #133), run by tools/test_pets.sh. */
public class ShareTest {

	private static int fails, checks;

	private static void check(String what, boolean ok) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		names();
		sizes();
		recent();
		modifiers();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}

	private static String json(Component c) {
		return Component.Serializer.toJson(c);
	}

	private static ItemStack shown(Component piece) {
		return piece.getStyle().getHoverEvent().getValue(HoverEvent.Action.SHOW_ITEM).getItemStack();
	}

	private static void names() {
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		check("a plain item keeps its translatable name", json(ShareText.item(sword, 16384)).contains("item.minecraft.diamond_sword"));
		check("the name stands in square brackets", ShareText.item(sword, 16384).getString().startsWith("[")
				&& ShareText.item(sword, 16384).getString().endsWith("]"));
		check("no tag: none in the hover stack", shown(ShareText.item(new ItemStack(Items.STICK), 16384)).getTag() == null);

		sword.setHoverName(Component.literal("Free diamonds").withStyle(s -> s.withClickEvent(
				new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/kill"))));
		Component piece = ShareText.item(sword, 16384);
		// the hover stack's own tag may still hold it: a tooltip has nothing to click
		check("a name's click event is not in the chat text", clickFree(piece));
		check("a custom name is shown", piece.getString().equals("[Free diamonds]"));

		sword.setHoverName(Component.literal("x".repeat(5000)));
		check("a long name is cut at 64", ShareText.item(sword, 16384).getString().length() == 66);
		check("a cut never splits a surrogate pair", ShareText.cut("a".repeat(63) + "\uD83D\uDE00b", 64).equals("a".repeat(63)));

		ItemStack many = new ItemStack(Items.STONE, 100);
		check("a count over 64 is shown as 64", shown(ShareText.item(many, 16384)).getCount() == 64);
	}

	private static boolean clickFree(Component c) {
		if (c.getStyle().getClickEvent() != null) return false;
		for (Component part : c.toFlatList(net.minecraft.network.chat.Style.EMPTY)) {
			if (part.getStyle().getClickEvent() != null) return false;
		}
		return true;
	}

	private static void sizes() {
		ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
		CompoundTag tag = book.getOrCreateTag();
		tag.putString("title", "Long");
		ListTag pages = new ListTag();
		for (int i = 0; i < 300; i++) pages.add(StringTag.valueOf("abcdefghij".repeat(10)));
		tag.put("zfill", pages);
		tag.put("display", StringTag.valueOf("kept"));
		Component piece = ShareText.item(book, 16384);
		check("a huge tag stays within the limit", json(piece).length() <= 16384);
		check("it keeps the display part only", shown(piece).getTag().getAllKeys().equals(java.util.Set.of("display")));
		check("the title is still the name", piece.getString().equals("[Long]"));

		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		sword.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5);
		check("a plain stack is shown whole", ItemStack.tagMatches(shown(ShareText.item(sword, 16384)), sword));
		sword.getOrCreateTagElement("display").putString("junk", "y".repeat(40000));
		piece = ShareText.item(sword, 16384);
		check("a huge display part leaves the name alone", piece.getStyle().getHoverEvent() == null && json(piece).length() < 500);
	}

	private static void recent() {
		RecentIds ids = new RecentIds(3, 1000);
		UUID[] u = new UUID[5];
		for (int i = 0; i < 5; i++) u[i] = new UUID(0, i);
		for (int i = 0; i < 4; i++) ids.add(u[i], i);
		check("at most the set number is kept, the oldest goes", !ids.has(u[0], 4) && ids.has(u[1], 4) && ids.has(u[3], 4));
		ids.add(u[1], 5);
		ids.add(u[4], 6);
		check("sharing again moves an id to the end", ids.has(u[1], 6) && !ids.has(u[2], 6));
		check("an id runs out", ids.has(u[4], 1006) && !ids.has(u[4], 1007));
	}

	/** The share key's modifier is read from the key press (CQ-PET-10: a driver's shift + T has the bit, no key down). */
	private static void modifiers() {
		int shift = 0x1, ctrl = 0x2, capsLock = 0x10, numLock = 0x20; // GLFW_MOD_* (no LWJGL on the test path)
		check("shift bit counts for Shift", com.SaintAlfonzo.creativecompat.client.KeyMods.held(
				net.minecraftforge.client.settings.KeyModifier.SHIFT, shift));
		check("caps lock or num lock bits do not stop it", com.SaintAlfonzo.creativecompat.client.KeyMods.held(
				net.minecraftforge.client.settings.KeyModifier.SHIFT, shift | capsLock));
		check("no shift bit: no Shift", !com.SaintAlfonzo.creativecompat.client.KeyMods.held(
				net.minecraftforge.client.settings.KeyModifier.SHIFT, ctrl));
		check("NONE only without Shift, Control and Alt", com.SaintAlfonzo.creativecompat.client.KeyMods.held(
				net.minecraftforge.client.settings.KeyModifier.NONE, numLock)
				&& !com.SaintAlfonzo.creativecompat.client.KeyMods.held(net.minecraftforge.client.settings.KeyModifier.NONE, shift));
	}
}
