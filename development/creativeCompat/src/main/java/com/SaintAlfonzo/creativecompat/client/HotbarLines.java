// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativecommon.util.HotbarMessages;
import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * The line above the hotbar, shared (row interface #41, plan_scratchpad_1214.md R51): lines tagged by
 * {@link HotbarMessages} wait here and are shown one at a time, by priority: death, lost, return, gain, info, and in the
 * order they came within one. Any other line (a jukebox, another mod) is never touched and never replaced: ours wait
 * until it is gone. One exception among ours: a more urgent line replaces a less urgent one at once, which then comes
 * back after it. A line that names a state (type "mode", as a cat's after each click) takes the place of an earlier one
 * with the same tag, shown or waiting.
 *
 * <p>Senders need nothing from this class: a server line arrives as a tagged overlay message, and client code may post
 * {@code ClientChatReceivedEvent.System} with a tagged line itself and show the line only when the event is not canceled
 * (Raspberry Pie's diet lines). Without this jar every line shows as vanilla shows it.
 */
public final class HotbarLines {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int MOST = 32;

	/** Event part of the tag to priority, 0 first; unknown events are info. */
	private static final Map<String, Integer> PRIORITY = Map.ofEntries(
			Map.entry("death", 0), Map.entry("death_bed", 0),
			Map.entry("lost", 1), Map.entry("bed_lost", 1),
			Map.entry("bed_back", 2), Map.entry("lantern_back", 2), Map.entry("return", 2),
			Map.entry("gain", 3));
	private static final int INFO = 4;

	private record Line(Component text, String tag, int priority) {
		/** Only the newest of these counts. */
		boolean replaces(Line other) {
			return other != null && tag.endsWith("/mode") && tag.equals(other.tag);
		}
	}

	private static final List<Line> WAITING = new ArrayList<>();
	/** Our line on screen, null when the slot is free or another mod's. */
	private static Line shown;

	private static final Field TEXT = ObfuscationReflectionHelper.findField(Gui.class, "f_92990_"); // overlayMessageString
	private static final Field TIME = ObfuscationReflectionHelper.findField(Gui.class, "f_92991_"); // overlayMessageTime

	private HotbarLines() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, false, ClientChatReceivedEvent.System.class, HotbarLines::onLine);
		MinecraftForge.EVENT_BUS.addListener(HotbarLines::onTick);
		MinecraftForge.EVENT_BUS.addListener(HotbarLines::onLogout);
	}

	static int priority(String tag) {
		return PRIORITY.getOrDefault(tag.substring(tag.indexOf('/') + 1), INFO);
	}

	private static void onLine(ClientChatReceivedEvent.System event) {
		if (!event.isOverlay()) return;
		String tag = HotbarMessages.tagOf(event.getMessage());
		if (tag == null) return;
		event.setCanceled(true);
		add(new Line(event.getMessage(), tag, priority(tag)));
		LOGGER.debug("[creativecompat] hotbar line {} waits ({} waiting)", tag, WAITING.size());
	}

	/** Behind the lines of its own priority. */
	private static void add(Line line) {
		WAITING.removeIf(line::replaces);
		if (WAITING.size() >= MOST) return;
		int at = 0;
		while (at < WAITING.size() && WAITING.get(at).priority <= line.priority) at++;
		WAITING.add(at, line);
	}

	private static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || (shown == null && WAITING.isEmpty())) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		try {
			boolean busy = TIME.getInt(mc.gui) > 0;
			// another mod wrote over our line, or it ran out
			if (shown != null && (!busy || TEXT.get(mc.gui) != shown.text)) shown = null;
			if (WAITING.isEmpty()) return;
			Line next = WAITING.get(0);
			if (busy) {
				Line newer = WAITING.stream().filter(line -> line.replaces(shown)).findFirst().orElse(null);
				if (newer != null) {
					next = newer;
					WAITING.remove(newer);
				} else {
					if (shown == null || next.priority >= shown.priority) return;
					Line back = shown;
					WAITING.remove(0);
					// first of its own priority again
					int at = 0;
					while (at < WAITING.size() && WAITING.get(at).priority < back.priority) at++;
					WAITING.add(at, back);
				}
			} else {
				WAITING.remove(0);
			}
			shown = next;
			mc.gui.setOverlayMessage(next.text, false);
		} catch (IllegalAccessException e) {
			// the fields are made accessible above
			throw new IllegalStateException(e);
		}
	}

	private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		WAITING.clear();
		shown = null;
	}
}
