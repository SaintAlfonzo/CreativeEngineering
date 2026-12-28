// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.share;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import vazkii.quark.base.module.ModuleLoader;
import vazkii.quark.content.management.module.ItemSharingModule;

/** What {@link ShareChat} puts in chat for an item or a mob: short, and without anything a player could put in a name. */
final class ShareText {

	private static final int NAME = 64;
	/** What is left of a stack whose tag is too long. */
	private static final String[] SHORT_TAG = {"display", "Enchantments", "StoredEnchantments", "Damage", "Potion"};

	private ShareText() {}

	/**
	 * {@code [name]} with the item's tooltip on hover, at most {@code limit} characters of JSON: a longer tag is cut to
	 * what a tooltip needs most, then left out. The tag is the one the game shows clients, not the server's full one.
	 */
	static Component item(ItemStack stack, int limit) {
		MutableComponent name = plain(stack.getHoverName());
		if (stack.hasCustomHoverName()) name.withStyle(ChatFormatting.ITALIC);
		CompoundTag tag = stack.getShareTag();
		Component piece = itemPiece(stack, name, tag);
		if (length(piece) <= limit) return piece;
		CompoundTag less = new CompoundTag();
		for (String key : SHORT_TAG) {
			if (tag != null && tag.contains(key)) less.put(key, tag.get(key));
		}
		piece = itemPiece(stack, name, less);
		return length(piece) <= limit ? piece : ComponentUtils.wrapInSquareBrackets(name).withStyle(stack.getRarity().getStyleModifier());
	}

	private static Component itemPiece(ItemStack stack, MutableComponent name, CompoundTag tag) {
		ItemStack shown = new ItemStack(stack.getItem(), Math.min(stack.getCount(), 64));
		shown.setTag(tag == null || tag.isEmpty() ? null : tag.copy());
		MutableComponent text = ComponentUtils.wrapInSquareBrackets(name.copy());
		// the gap Quark draws the item into; its mark is the hover event on what follows
		if (Quark.icons()) text = Component.literal("   ").append(text);
		return text.withStyle(stack.getRarity().getStyleModifier())
				.withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(shown))));
	}

	static Component mob(Mob mob) {
		MutableComponent name = plain(mob.getName());
		return ComponentUtils.wrapInSquareBrackets(name.copy()).withStyle(style -> style.withHoverEvent(new HoverEvent(
				HoverEvent.Action.SHOW_ENTITY, new HoverEvent.EntityTooltipInfo(mob.getType(), mob.getUUID(), name))));
	}

	/**
	 * The name without its style, click events and the like, at most {@link #NAME} characters. A plain item or mob name
	 * stays translatable, so everyone reads it in their own language.
	 */
	private static MutableComponent plain(Component name) {
		if (name.getContents() instanceof TranslatableContents t && t.getArgs().length == 0 && name.getSiblings().isEmpty()
				&& t.getKey().length() <= 256) {
			return Component.translatable(t.getKey());
		}
		return Component.literal(cut(name.getString(), NAME));
	}

	static String cut(String text, int most) {
		if (text.length() <= most) return text;
		// not through the middle of a character of two halves
		return text.substring(0, Character.isHighSurrogate(text.charAt(most - 1)) ? most - 1 : most);
	}

	private static int length(Component piece) {
		return Component.Serializer.toJson(piece).length();
	}

	/** Quark's item icons in chat, with its sharing module on. */
	private static final class Quark {

		private static final boolean LOADED = ModList.get() != null && ModList.get().isLoaded("quark");

		static boolean icons() {
			return LOADED && Module.on();
		}

		private static final class Module {
			static boolean on() {
				return ModuleLoader.INSTANCE.isModuleEnabled(ItemSharingModule.class) && ItemSharingModule.renderItemsInChat;
			}
		}
	}
}
