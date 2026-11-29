package com.SaintAlfonzo.creativelabels.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The donor mods' own items, out of play while their jars stay as art donors (sticky_notes.md 3.13): Sticky It's
 * note and eraser and Labels' label are hidden from every creative tab and the creative search through
 * {@code ItemHiddenMixin} ({@code Item.allowedIn} answers false), and the pack hides them from JEI and removes
 * their recipes (kubejs removed_items.js, server_scripts/other/creative_labels.js). Leftover stacks stay inert
 * and vanish with the jars in phase 5.
 * <p>
 * Until {@link #resolve()} runs (common setup, after every item has registered) the check reads the registry name at
 * call time, so this class is safe to touch from a mixin before the donors have registered anything. After it, the
 * check compares item references only: it runs for every item on every creative tab and JEI build, and the name
 * lookup was about 15% of JEI registration samples (plan_load_tick_perf.md Phase 2, row P4).
 */
public final class DonorItems {

	public static final ResourceLocation STICKY_IT_NOTE = new ResourceLocation("sticky_it", "sticky_note");
	public static final ResourceLocation STICKY_IT_ERASER = new ResourceLocation("sticky_it", "eraser");
	public static final ResourceLocation LABELS_LABEL = new ResourceLocation("labels", "label");

	/** Every donor item hidden from the creative tabs. */
	public static final Set<ResourceLocation> HIDDEN = Set.of(STICKY_IT_NOTE, STICKY_IT_ERASER, LABELS_LABEL);

	/** The registered donor items (absent donors left out), or null before {@link #resolve()}. */
	private static volatile Item[] resolved;

	private DonorItems() {}

	/** Resolves {@link #HIDDEN} to items once; call after registration (common setup). */
	public static void resolve() {
		List<Item> items = new ArrayList<>();
		for (ResourceLocation id : HIDDEN) {
			// containsKey first: the item registry answers air for a missing id
			if (ForgeRegistries.ITEMS.containsKey(id)) {
				Item item = ForgeRegistries.ITEMS.getValue(id);
				if (item != null) items.add(item);
			}
		}
		resolved = items.toArray(new Item[0]);
	}

	/** True when {@code item} is one of the donor items in {@link #HIDDEN}. */
	public static boolean isHidden(Item item) {
		if (item == null) return false;
		Item[] r = resolved;
		if (r != null) {
			for (Item hidden : r) if (hidden == item) return true;
			return false;
		}
		ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
		return key != null && HIDDEN.contains(key);
	}
}
