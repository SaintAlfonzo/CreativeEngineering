// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecommon.util.HotbarMessages;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.Entry;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.State;
import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * Pet lines above the hotbar (PET-5 to PET-8, PET-48). The slot shows one line at a time: the client's
 * {@code client/HotbarLines} puts the lines of every sender in order, so they go out as they come, from 3 seconds after a
 * login on. Lines for an offline owner wait in {@link PetRecords}.
 */
public final class PetLines {

	enum Line {
		DEATH(0xFF5555),
		DEATH_BED(0xFF5555),
		BED_BACK(0x55FF55),
		LANTERN_BACK(0x55AAFF),
		LOST(0xFFFF55),
		BED_LOST(0xFFFF55),
		RELEASED(0xFFFF55);

		private final int color;

		Line(int color) {
			this.color = color;
		}
	}

	private record Waiting(Line line, Component name) {}

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int GAP = 60;
	/** Reminders at a login or a change of dimension. */
	private static final int REMINDERS = 5;
	private static final Map<UUID, Deque<Waiting>> QUEUE = new HashMap<>();
	private static final Map<UUID, Integer> NEXT = new HashMap<>();

	private PetLines() {}

	static Component name(Entry entry) {
		return name(entry.name);
	}

	private static Component name(String json) {
		try {
			MutableComponent name = Component.Serializer.fromJson(json);
			if (name != null) return name;
		} catch (RuntimeException ignored) {
			// not a component: shown as it is
		}
		return Component.literal(json);
	}

	static void send(MinecraftServer server, UUID owner, Line line, Component name) {
		if (owner == null) return;
		if (server.getPlayerList().getPlayer(owner) == null) {
			PetRecords.get(server).keepLine(owner, line.name() + '|' + Component.Serializer.toJson(name));
		} else {
			queue(owner, line, name);
		}
	}

	private static void queue(UUID owner, Line line, Component name) {
		QUEUE.computeIfAbsent(owner, id -> new ArrayDeque<>()).add(new Waiting(line, name));
	}

	static void tick(MinecraftServer server) {
		if (QUEUE.isEmpty()) return;
		int now = server.getTickCount();
		for (Iterator<Map.Entry<UUID, Deque<Waiting>>> it = QUEUE.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Deque<Waiting>> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null) {
				// left before they were shown
				for (Waiting waiting : entry.getValue()) send(server, entry.getKey(), waiting.line(), waiting.name());
				it.remove();
				continue;
			}
			if (now < NEXT.getOrDefault(entry.getKey(), 0)) continue;
			for (Waiting next; (next = entry.getValue().poll()) != null; ) {
				Line line = next.line();
				LOGGER.info("[creativecompat] pet line {} for {}: {}", line, player.getGameProfile().getName(), next.name().getString());
				String type = line.name().toLowerCase(Locale.ROOT);
				HotbarMessages.send(player, "pet", type, Component.translatable("message.creativecompat.pet." + type, next.name())
						.withStyle(style -> style.withColor(line.color)));
			}
			it.remove();
			NEXT.remove(entry.getKey());
		}
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		Player player = event.getEntity();
		if (!(player instanceof ServerPlayer) || player.getServer() == null) return;
		MinecraftServer server = player.getServer();
		UUID owner = player.getUUID();
		NEXT.put(owner, server.getTickCount() + GAP);
		for (String saved : PetRecords.get(server).takeLines(owner)) {
			int cut = saved.indexOf('|');
			try {
				Line line = Line.valueOf(saved.substring(0, cut));
				// told below, from what still waits
				if (line != Line.LOST && line != Line.BED_LOST) queue(owner, line, name(saved.substring(cut + 1)));
			} catch (RuntimeException ignored) {
				// a line type this version does not know
			}
		}
		remind(server, player, true);
	}

	@SubscribeEvent
	public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player && player.getServer() != null) remind(player.getServer(), player, false);
	}

	/** Pets still lost in the dimension the player joined or entered (PET-21), and on joining those without a bed (PET-8). */
	private static void remind(MinecraftServer server, Player player, boolean joined) {
		String dimension = player.level.dimension().location().toString();
		PetRecords.get(server).pool(player.getUUID()).stream()
				.filter(entry -> entry.state == State.LOST ? entry.level.equals(dimension) : joined)
				.limit(REMINDERS)
				.forEach(entry -> queue(player.getUUID(), entry.state == State.LOST ? Line.LOST : Line.BED_LOST, name(entry)));
	}

	static void clear() {
		QUEUE.clear();
		NEXT.clear();
	}
}
