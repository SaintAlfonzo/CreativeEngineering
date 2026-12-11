// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.itemphysic;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.SaintAlfonzo.creativeelements.CreativeElements;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Unruled item warning (item_physics.md 9.6.2 R50, row item-physics #26): at server start, one WARN line per item that
 * no physics rule reaches, so a mod added without a rerun of {@code tools/item_physics_audit.py} shows up in the log.
 *
 * <p>An item is unruled when it is in no generated family tag ({@code creativecompat:physics/family/*}) or only in
 * {@code physics/family/unclassified}, and not in {@code creativecompat:physics/unruled_exclude} (the pack's removed
 * items and {@code tools/item_physics_unruled_exclude.csv}). The dev-side twin is check_all {@code item_physics_unruled}.
 */
@Mod.EventBusSubscriber(modid = CreativeElements.MOD_ID)
public final class UnruledItems {

	private static final Logger LOGGER = LoggerFactory.getLogger("creativeelements/itemphysic");
	private static final String NS = "creativecompat";
	private static final String FAMILY = "physics/family/";
	private static final String UNCLASSIFIED = FAMILY + "unclassified";
	public static final TagKey<Item> EXCLUDE = ItemTags.create(new ResourceLocation(NS, "physics/unruled_exclude"));

	private UnruledItems() {}

	@SubscribeEvent
	public static void onServerStarted(ServerStartedEvent event) {
		List<ResourceLocation> unruled = unruled();
		if (unruled.size() > ForgeRegistries.ITEMS.getValues().size() / 2) {
			// the family tags did not load (data pack missing or broken): one line, not thousands
			LOGGER.warn("[itemphysic-unruled] {} of {} items in no physics family tag: are the creativecompat:physics/family "
				+ "tags loaded?", unruled.size(), ForgeRegistries.ITEMS.getValues().size());
			return;
		}
		for (ResourceLocation id : unruled) {
			LOGGER.warn("[itemphysic-unruled] {}: no item physics rule reaches this item (sinks and burns); add an override "
				+ "or exclude row and rerun tools/item_physics_audit.py", id);
		}
		LOGGER.info("[itemphysic-unruled] {} unruled items", unruled.size());
	}

	public static List<ResourceLocation> unruled() {
		List<ResourceLocation> out = new ArrayList<>();
		for (Item item : ForgeRegistries.ITEMS) {
			if (item == Items.AIR) {
				continue;
			}
			@SuppressWarnings("deprecation")
			Holder.Reference<Item> holder = item.builtInRegistryHolder();
			if (holder.is(EXCLUDE) || ruled(holder)) {
				continue;
			}
			out.add(ForgeRegistries.ITEMS.getKey(item));
		}
		out.sort(null);
		return out;
	}

	private static boolean ruled(Holder.Reference<Item> holder) {
		return holder.tags().anyMatch(t -> NS.equals(t.location().getNamespace())
			&& t.location().getPath().startsWith(FAMILY) && !UNCLASSIFIED.equals(t.location().getPath()));
	}
}
