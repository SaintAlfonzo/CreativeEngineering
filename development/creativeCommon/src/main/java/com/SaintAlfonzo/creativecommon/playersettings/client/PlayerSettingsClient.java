// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.playersettings.client;

import com.SaintAlfonzo.creativecommon.packversion.PackVersion;
import com.SaintAlfonzo.creativecommon.playersettings.PlayerSettings;
import com.SaintAlfonzo.creativecommon.playersettings.SettingsBundle;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * The client half of {@link PlayerSettings} (plan_update_pipeline.md R15): asks once per server whether to keep the
 * settings there, sends them on later joins when they changed, and after a pack update or on a fresh install offers the
 * stored ones back. The answers are in {@link #STATE}, one line per server id.
 */
public final class PlayerSettingsClient {
	private static final Logger LOG = LogUtils.getLogger();
	private static final String STATE = "config/creativecommon/player_settings.csv";

	/** @param keep false: never ask or send again on this server; {@code version}: the pack version of the last join */
	private record Answer(boolean keep, String version) {
	}

	private static PlayerSettings.Offer offer;
	private static PlayerSettings.Parts receiving = new PlayerSettings.Parts();
	/** A screen waiting for the world to be shown. */
	private static Screen waiting;

	private PlayerSettingsClient() {
	}

	private static Path game() {
		return FMLPaths.GAMEDIR.get();
	}

	private static String version() {
		String v = PackVersion.local();
		return v == null ? "" : v;
	}

	public static void onOffer(PlayerSettings.Offer o) {
		offer = o;
		receiving = new PlayerSettings.Parts();
		waiting = null;
		Answer answer = answers().get(o.server());
		if (answer != null && !answer.keep) return;
		boolean updated = answer != null && !answer.version.equals(version());
		if (o.stored() && (answer == null || updated)) {
			if (o.sha().equals(sha())) remember(true); // nothing to bring back
			else askRestore();
		} else if (answer == null) {
			waiting = PlayerSettingsScreen.askSave();
		} else {
			remember(true);
			if (!o.sha().equals(sha())) upload();
		}
	}

	public static void onCommand(PlayerSettings.Action action) {
		switch (action) {
			case SAVE -> save();
			case RESTORE -> askRestore();
			case FORGET -> remember(false);
			default -> {
			}
		}
	}

	private static void askRestore() {
		String when = offer == null || offer.savedAt() == 0 ? "?" : DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
				.withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(offer.savedAt()));
		waiting = PlayerSettingsScreen.askRestore(when);
	}

	/** "Save", "Keep the current ones" and {@code /playersettings save}. */
	static void save() {
		remember(true);
		upload();
	}

	static void never() {
		remember(false);
	}

	static void restore() {
		receiving = new PlayerSettings.Parts();
		PlayerSettings.CHANNEL.sendToServer(new PlayerSettings.Ask(PlayerSettings.Action.FETCH));
	}

	private static String sha() {
		try {
			return SettingsBundle.collect(game()).sha();
		} catch (IOException e) {
			LOG.warn("[player_settings] could not read the settings: {}", e.toString());
			return "";
		}
	}

	private static void upload() {
		try {
			SettingsBundle.Bundle b = SettingsBundle.collect(game());
			if (b.zip().length > SettingsBundle.MAX_ZIP) {
				LOG.warn("[player_settings] not sent: {} bytes, more than {}", b.zip().length, SettingsBundle.MAX_ZIP);
				return;
			}
			for (PlayerSettings.Part p : PlayerSettings.split(b.sha(), b.zip())) PlayerSettings.CHANNEL.sendToServer(p);
			LOG.info("[player_settings] sent {} files", b.files().size());
			// the login offer is from before this copy
			if (offer != null) offer = new PlayerSettings.Offer(offer.server(), true, System.currentTimeMillis(), b.sha());
		} catch (IOException e) {
			LOG.warn("[player_settings] could not read the settings: {}", e.toString());
		}
	}

	/** A piece of the stored copy: the last one stages the files for the next start and asks for it. */
	public static void onPart(PlayerSettings.Part part) {
		byte[] zip = receiving.add(part);
		if (zip == null) return;
		try {
			List<String> files = SettingsBundle.stage(game(), zip);
			LOG.info("[player_settings] {} files wait for the next start: {}", files.size(), files);
			remember(true);
			waiting = PlayerSettingsScreen.restart(files.size());
		} catch (IOException e) {
			LOG.warn("[player_settings] the stored settings could not be read: {}", e.toString());
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null) mc.player.displayClientMessage(Component.translatable("creativecommon.player_settings.broken"), false);
		}
	}

	/** Shows the waiting screen once the player stands in the world with no other screen open. */
	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || waiting == null) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			waiting = null;
		} else if (mc.screen == null && mc.getOverlay() == null && mc.player != null && mc.player.tickCount > 40) {
			Screen s = waiting;
			waiting = null;
			mc.setScreen(s);
		}
	}

	private static Map<UUID, Answer> answers() {
		Map<UUID, Answer> out = new TreeMap<>();
		Path file = game().resolve(STATE);
		if (!Files.isRegularFile(file)) return out;
		try {
			for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
				String[] c = line.split(",", -1);
				if (c.length < 3 || c[0].equals("server")) continue;
				try {
					out.put(UUID.fromString(c[0]), new Answer(c[1].equals("keep"), c[2]));
				} catch (IllegalArgumentException e) {
					LOG.warn("[player_settings] unreadable line in {}", STATE);
				}
			}
		} catch (IOException e) {
			LOG.warn("[player_settings] could not read {}: {}", STATE, e.toString());
		}
		return out;
	}

	private static void remember(boolean keep) {
		if (offer == null) return;
		Map<UUID, Answer> all = answers();
		Answer now = new Answer(keep, version());
		if (now.equals(all.put(offer.server(), now))) return;
		StringBuilder out = new StringBuilder("server,answer,pack_version\n");
		all.forEach((id, a) -> out.append(id).append(',').append(a.keep ? "keep" : "never").append(',').append(a.version).append('\n'));
		try {
			Path file = game().resolve(STATE);
			Files.createDirectories(file.getParent());
			Files.writeString(file, out, StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOG.warn("[player_settings] could not write {}: {}", STATE, e.toString());
		}
	}
}
