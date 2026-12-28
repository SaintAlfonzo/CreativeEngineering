package com.SaintAlfonzo.creativecommon.swap;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The registry-free half of {@link ItemMerges}: rewriting saved item stacks by id, and the merge list's fingerprint.
 * Works on NBT so a stack keeps everything it carries (tag, Forge capabilities, nested contents); kept apart from the
 * Forge wiring so a plain javac/java harness can test it (feature_writeup/item_merges.md 6).
 */
public final class ItemMergeCore {
	private ItemMergeCore() {}

	/**
	 * A change of a saved stack that is more than a new id (Creative Frames: the inner block in {@code BlockEntityTag}, two
	 * slabs for a double slab). Registered with {@link ItemMerges#addRules}.
	 */
	public interface StackRule {
		/** The new saved stack (its {@code Count} is not read), or null to leave this one. Must not change {@code stack}. */
		CompoundTag convert(CompoundTag stack);

		/** New items per old item. */
		default int factor() {
			return 1;
		}
	}

	/**
	 * Applies the rule of the stack's id in place. {@code nested}: the stack lies in another item, where the new count
	 * must fit one stack, else it stays until it is taken out; otherwise the caller multiplies the count.
	 */
	public static boolean applyRule(CompoundTag stack, Map<String, StackRule> rules, boolean nested) {
		StackRule rule = rules.get(stack.getString("id"));
		if (rule == null) return false;
		int count = stack.getInt("Count");
		if (nested && rule.factor() > 1 && count * rule.factor() > 64) return false;
		CompoundTag out = rule.convert(stack.copy());
		if (out == null) return false;
		Tag saved = stack.get("Count");
		for (String key : List.copyOf(stack.getAllKeys())) stack.remove(key);
		for (String key : out.getAllKeys()) stack.put(key, out.get(key));
		if (nested && rule.factor() > 1) stack.putByte("Count", (byte) (count * rule.factor()));
		else stack.put("Count", saved);
		return true;
	}

	/** {@link #rewriteNested(Tag, Map)} for the stack rules, over everything inside {@code tag} but not {@code tag} itself. */
	public static int rulesInside(Tag tag, Map<String, StackRule> rules) {
		int n = 0;
		if (tag instanceof CompoundTag c) {
			for (String key : List.copyOf(c.getAllKeys())) n += rule(c.get(key), rules);
		} else if (tag instanceof ListTag list && (list.getElementType() == Tag.TAG_COMPOUND || list.getElementType() == Tag.TAG_LIST)) {
			for (Tag child : list) n += rule(child, rules);
		}
		return n;
	}

	private static int rule(Tag tag, Map<String, StackRule> rules) {
		int n = 0;
		if (tag instanceof CompoundTag c && c.contains("id", Tag.TAG_STRING) && c.contains("Count", Tag.TAG_ANY_NUMERIC) && applyRule(c, rules, true)) n++;
		return n + rulesInside(tag, rules);
	}

	/**
	 * Rewrites, in place, the id of every saved item stack in {@code tag}: any compound with a string {@code id} and a
	 * {@code Count} whose id is a key of {@code ids} gets the mapped id. Walks every nested compound and list, so the
	 * stack itself (when {@code tag} is a saved stack) and the contents of shulker boxes, bundles, backpacks and other
	 * stack-holding items are covered. Entity and block entity tags (an {@code id} without a {@code Count}) are left alone.
	 * Counts and every other key are untouched. Returns the number of ids rewritten.
	 */
	public static int rewriteNested(Tag tag, Map<String, String> ids) {
		if (tag instanceof CompoundTag c) {
			int n = 0;
			if (c.contains("id", Tag.TAG_STRING) && c.contains("Count", Tag.TAG_ANY_NUMERIC)) {
				String to = ids.get(c.getString("id"));
				if (to != null) {
					c.putString("id", to);
					n++;
				}
			}
			for (String key : c.getAllKeys()) {
				Tag child = c.get(key);
				if (child instanceof CompoundTag || child instanceof ListTag) n += rewriteNested(child, ids);
			}
			return n;
		}
		if (tag instanceof ListTag list) {
			byte type = list.getElementType();
			if (type != Tag.TAG_COMPOUND && type != Tag.TAG_LIST) return 0;
			int n = 0;
			for (Tag child : list) n += rewriteNested(child, ids);
			return n;
		}
		return 0;
	}

	/**
	 * How a stack of {@code count} splits into stacks of at most {@code max}: the first entry stays in the slot, the rest
	 * are overflow. A count that fits gives one entry. Never loses items: the entries add up to {@code count}.
	 */
	public static int[] split(int count, int max) {
		if (max <= 0 || count <= max) return new int[] {count};
		int parts = (count + max - 1) / max;
		int[] out = new int[parts];
		for (int i = 0; i < parts; i++) out[i] = Math.min(max, count - i * max);
		return out;
	}

	/** A short stable hash of the merge pairs (order-free), stored in chunks and players by the once-when-updated trigger. */
	public static String fingerprint(Map<String, String> ids) {
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, String> e : new TreeMap<>(ids).entrySet()) sb.append(e.getKey()).append('>').append(e.getValue()).append(';');
		try {
			byte[] d = MessageDigest.getInstance("SHA-1").digest(sb.toString().getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder();
			for (int i = 0; i < 8; i++) hex.append(String.format("%02x", d[i]));
			return hex.toString();
		} catch (Exception e) {
			return Integer.toHexString(sb.toString().hashCode());
		}
	}
}
