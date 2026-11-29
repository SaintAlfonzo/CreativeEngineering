// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.logging.LogUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import org.slf4j.Logger;

/**
 * Client API: Java tooltip handlers for every item, run where KubeJS runs its {@code addAdvancedToAll} handlers
 * (mixin.KubeJSAllItemTooltipsMixin, just before KubeJS's own all-item handlers and its per-item lines). They replace
 * the script handlers that ran script code for every item in JEI's ingredient filter build (plan_load_tick_perf.md
 * Phase 2, row P4). Handlers run in {@code order} (lowest first; ties in registration order), so the old script order
 * stays: Creative Common's plantable line is 100 (it loaded first, from {@code kubejs/client_scripts/}), Creative
 * Delight's placeable lines 200.
 *
 * <p>A handler that throws is logged once and skipped for that tooltip, as KubeJS does for a failing script handler.
 */
public final class AllItemTooltips {
	private static final Logger LOG = LogUtils.getLogger();

	/** One tooltip handler: add lines to (or strip lines from) {@code lines}; {@code advanced} is F3+H. */
	@FunctionalInterface
	public interface Handler {
		void tooltip(ItemStack stack, boolean advanced, List<Component> lines);
	}

	private record Entry(int order, String name, Handler handler) {}

	private static volatile Entry[] entries = new Entry[0];
	private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();

	static {
		register(100, "creativecommon:plantable", PlantableTooltip::tooltip);
	}

	private AllItemTooltips() {}

	/** Adds a handler; call from client setup. {@code name} only labels the error log. */
	public static synchronized void register(int order, String name, Handler handler) {
		List<Entry> list = new ArrayList<>(List.of(entries));
		int at = list.size();
		while (at > 0 && list.get(at - 1).order() > order) at--;
		list.add(at, new Entry(order, name, handler));
		entries = list.toArray(new Entry[0]);
	}

	/** Called from the KubeJS tooltip hook for a non-empty stack. */
	public static void run(ItemStack stack, boolean advanced, List<Component> lines) {
		for (Entry e : entries) {
			try {
				e.handler().tooltip(stack, advanced, lines);
			} catch (Throwable t) {
				if (FAILED.add(e.name())) LOG.error("[tooltips] all-item tooltip handler {} failed on {}", e.name(), stack, t);
			}
		}
	}
}
