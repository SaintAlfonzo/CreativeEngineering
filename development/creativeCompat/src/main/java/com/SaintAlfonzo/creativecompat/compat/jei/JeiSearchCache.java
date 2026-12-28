// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.mojang.logging.LogUtils;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.gui.ingredients.IListElementInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Keeps JEI's tooltip search text ({@code #}) and colors ({@code ^}) between joins (row performance-and-server #13).
 * JEI asks every item for both at each join, about two thirds of "Building ingredient filter"; the search tree itself is
 * still built each time. The stored texts are used while the game folder is the same ({@link FolderState}, language and
 * tooltip settings). After such a join the tooltips are made again, {@link #BUDGET_NANOS} per client tick, and a changed
 * one is stored for the next join. Only the {@code #} and {@code ^} searches use the texts: a tooltip on screen is
 * always the live one. Switch: {@code [jei] searchCache}; off deletes the file. Client thread only.
 */
public final class JeiSearchCache {
	private static final Logger LOG = LogUtils.getLogger();
	private static final long BUDGET_NANOS = 1_000_000;

	private record Check(IListElementInfo<?> info, String key, IIngredientFilterConfig config, IIngredientManager manager) {
	}

	/** Between JEI's start and its finished ingredient filter. */
	private static boolean building;
	private static SearchTextStore stored, next;
	private static boolean tooltipsUsable, colorsUsable, ticking;
	private static int used, made, changed;
	private static final ArrayDeque<Check> CHECKS = new ArrayDeque<>();

	private JeiSearchCache() {
	}

	private static Path file() {
		return FMLPaths.GAMEDIR.get().resolve("config/creativecompat/jei_search_cache.gz");
	}

	public static void onJeiStarting() {
		CHECKS.clear();
		stored = next = null;
		building = CompatConfig.JEI.searchCache.get();
		if (building) return;
		try {
			Files.deleteIfExists(file());
		} catch (IOException e) {
			LOG.warn("[jei cache] could not delete the file: {}", e.toString());
		}
	}

	/** The world is left before the recheck ended: what it found so far is kept. */
	public static void onJeiStopped() {
		if (changed > 0 && next != null) save(next);
		CHECKS.clear();
		next = null;
		building = false;
	}

	private static void open(IIngredientFilterConfig config) {
		if (next != null) return;
		long start = System.nanoTime();
		next = new SearchTextStore();
		used = made = changed = 0;
		tooltipsUsable = colorsUsable = false;
		Minecraft mc = Minecraft.getInstance();
		next.parts.put("language", mc.getLanguageManager().getSelected().getCode());
		next.parts.put("advanced tooltips", mc.options.advancedItemTooltips + "/" + config.getSearchAdvancedTooltips());
		next.parts.put("packs", String.join(", ", mc.getResourcePackRepository().getSelectedIds()));
		try {
			FolderState.read(FMLPaths.GAMEDIR.get(), next.parts);
			stored = SearchTextStore.load(file());
		} catch (IOException e) {
			LOG.warn("[jei cache] not used: {}", e.toString());
			stored = null;
		}
		if (stored == null) return;
		List<String> text = SearchTextStore.changed(stored.parts, next.parts, n -> true);
		List<String> color = SearchTextStore.changed(stored.parts, next.parts, JeiSearchCache::colorDependsOn);
		tooltipsUsable = text.isEmpty();
		colorsUsable = color.isEmpty();
		LOG.info("[jei cache] {} tooltips, {} colors stored, read in {} ms{}", stored.tooltips.size(), stored.colors.size(),
				(System.nanoTime() - start) / 1_000_000, text.isEmpty() ? "" : "; " + (colorsUsable ? "tooltips" : "both")
						+ " made again, changed: " + text.subList(0, Math.min(5, text.size())) + (text.size() > 5 ? " and " + (text.size() - 5) + " more" : ""));
	}

	private static boolean colorDependsOn(String part) {
		return part.startsWith("mods/") || part.startsWith("resourcepacks/") || part.equals("packs") || part.equals("kubejs/assets")
				|| part.equals("kubejs/startup_scripts");
	}

	/** The stored strings, or null: JEI makes them. */
	public static Set<String> tooltip(IListElementInfo<?> info, IIngredientFilterConfig config, IIngredientManager manager) {
		if (!building) return null;
		open(config);
		if (!tooltipsUsable) return null;
		String key = key(info.getTypedIngredient(), manager);
		String[] strings = key == null ? null : stored.tooltips.get(key);
		if (strings == null) return null;
		used++;
		next.tooltips.put(key, strings);
		CHECKS.add(new Check(info, key, config, manager));
		Set<String> out = new LinkedHashSet<>(strings.length * 2);
		Collections.addAll(out, strings);
		return out;
	}

	public static void tooltipMade(IListElementInfo<?> info, IIngredientManager manager, Set<String> strings) {
		if (!building || next == null || strings == null) return;
		String key = key(info.getTypedIngredient(), manager);
		if (key == null) return;
		made++;
		next.tooltips.put(key, strings.toArray(new String[0]));
	}

	/** The stored colors, or null. The file is read at the first tooltip. */
	public static Iterable<Integer> colors(IListElementInfo<?> info, IIngredientManager manager) {
		if (!building || next == null || !colorsUsable) return null;
		String key = key(info.getTypedIngredient(), manager);
		int[] c = key == null ? null : stored.colors.get(key);
		if (c == null) return null;
		next.colors.put(key, c);
		return Arrays.stream(c).boxed().toList();
	}

	public static void colorsMade(IListElementInfo<?> info, IIngredientManager manager, Iterable<Integer> colors) {
		if (!building || next == null || colors == null) return;
		String key = key(info.getTypedIngredient(), manager);
		if (key == null) return;
		made++;
		List<Integer> list = new ArrayList<>();
		colors.forEach(list::add);
		next.colors.put(key, list.stream().mapToInt(Integer::intValue).toArray());
	}

	private static <V> String key(ITypedIngredient<V> typed, IIngredientManager manager) {
		V v = typed.getIngredient();
		if (v instanceof ItemStack stack) {
			return ForgeRegistries.ITEMS.getKey(stack.getItem()) + (stack.hasTag() ? stack.getTag().toString() : "");
		}
		try {
			IIngredientHelper<V> helper = manager.getIngredientHelper(typed.getType());
			return typed.getType().getIngredientClass().getName() + " " + helper.getUniqueId(v, UidContext.Ingredient);
		} catch (RuntimeException e) {
			return null;
		}
	}

	public static void onFilterCreated() {
		if (!building) return;
		building = false;
		stored = null;
		if (next == null) return;
		LOG.info("[jei cache] {} tooltips taken from the file, {} texts made", used, made);
		if (made > 0) save(next);
		if (CHECKS.isEmpty()) next = null;
		else if (!ticking) {
			ticking = true;
			MinecraftForge.EVENT_BUS.addListener(JeiSearchCache::tick);
		}
	}

	private static void tick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || building || CHECKS.isEmpty() || next == null) return;
		if (Minecraft.getInstance().level == null) return;
		long end = System.nanoTime() + BUDGET_NANOS;
		do {
			Check c = CHECKS.poll();
			if (c == null) break;
			try {
				Set<String> live = c.info.getTooltipStrings(c.config, c.manager);
				if (!live.equals(new HashSet<>(Arrays.asList(next.tooltips.get(c.key))))) {
					changed++;
					if (changed <= 5) LOG.info("[jei cache] changed since it was stored: {}", c.key);
					next.tooltips.put(c.key, live.toArray(new String[0]));
				}
			} catch (RuntimeException e) {
				LOG.debug("[jei cache] {}", c.key, e);
			}
		} while (System.nanoTime() < end);
		if (!CHECKS.isEmpty()) return;
		LOG.info("[jei cache] recheck done: {} of {} tooltips changed", changed, used);
		if (changed > 0) save(next);
		changed = 0;
		next = null;
	}

	/** On its own thread, with its own copy: the recheck goes on changing the maps. */
	private static void save(SearchTextStore from) {
		SearchTextStore copy = new SearchTextStore();
		copy.parts.putAll(from.parts);
		copy.tooltips.putAll(from.tooltips);
		copy.colors.putAll(from.colors);
		new Thread(() -> {
			synchronized (JeiSearchCache.class) {
				try {
					copy.save(file());
				} catch (IOException | RuntimeException e) {
					LOG.warn("[jei cache] not saved: {}", e.toString());
				}
			}
		}, "Creative Compat JEI cache").start();
	}
}
