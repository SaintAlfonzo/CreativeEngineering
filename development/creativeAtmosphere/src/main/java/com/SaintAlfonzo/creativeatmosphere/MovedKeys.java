// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativecommon.swap.ConfigRename;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.mojang.logging.LogUtils;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * One-time carry-over of config from the files this jar's sections were in before, so a player's values survive an
 * update from any version. Runs at construction, before the config registers (Forge reads the COMMON configs after every
 * constructor, so no other jar has dropped a moved section yet). Each source only fills sections the file does not have:
 * <ol>
 * <li>{@code creativeelements-common.toml} and {@code creativecalendar-common.toml}, the two jars merged into this one
 * (plan_creative_atmosphere.md 14); {@code creativeelements-client.toml} is renamed.</li>
 * <li>{@code creativecompat-common.toml}, which held the Elements sections until the split (creative-split #1; a player
 * coming from 1.3.0 has only this one).</li>
 * <li>{@code creativeengineering-common.toml} (the calendar's sections before its carve), {@code creativecommon-common.toml}
 * ({@code [melting]}) and Raspberry Pie's {@code [effects] fleetFootedFov}.</li>
 * </ol>
 * Then tag and block ids in the values get their new namespace ({@link #renameIds}).
 */
final class MovedKeys {

	private static final Logger LOGGER = LogUtils.getLogger();

	static final List<String> ELEMENTS_SECTIONS = List.of("fleet_footed", "boat_friction", "shrapnel", "item_physics",
			"surface", "melting", "snow", "temperature", "debug", "mixins");
	static final List<String> CALENDAR_SECTIONS = List.of("seasons", "crop_seasons", "time", "perf", "wthit");
	static final List<String> COMPAT_SECTIONS = List.of("fleet_footed", "boat_friction", "shrapnel", "item_physics",
			"surface", "melting", "debug", "mixins");
	static final String RP_FILE = "solraspberrypie-client.toml";

	/** Ids in config values whose namespace moved here. */
	private static final Pattern OLD_ID = Pattern.compile("(?:creativeelements|creativecalendar):"
			+ "|creativecompat:(?=(?:passthrough|melting/|physics/|snow_height/|falling_layers|surface_layers|bamboo_leaves_full|shrapnel))");

	private MovedKeys() {}

	static void carryOver(String file, String clientFile) {
		boolean isNew = !Files.exists(FMLPaths.CONFIGDIR.get().resolve(file));
		carry("creativeelements-common.toml", file, ELEMENTS_SECTIONS);
		carry("creativecalendar-common.toml", file, CALENDAR_SECTIONS);
		carry("creativecompat-common.toml", file, COMPAT_SECTIONS);
		carry("creativeengineering-common.toml", file, CALENDAR_SECTIONS);
		carry("creativecommon-common.toml", file, List.of("melting"));
		carryFleetFooted(file);
		ConfigRename.carryOver("creativeelements-client.toml", clientFile);
		if (isNew) renameIds(file);
	}

	/** Copy the sections of {@code from} that {@code file} lacks: whole into a new file, else one by one. */
	private static void carry(String from, String file, List<String> sections) {
		try {
			if (ConfigRename.carrySections(from, file, sections)) return;
			ConfigRename.mergeSections(from, file, sections);
		} catch (Exception e) {
			LOGGER.error("[creativeatmosphere] could not carry config sections over from config/{}: {}", from, e.toString());
		}
	}

	private static void renameIds(String file) {
		Path to = FMLPaths.CONFIGDIR.get().resolve(file);
		if (!Files.isRegularFile(to)) return;
		try (CommentedFileConfig c = CommentedFileConfig.builder(to, TomlFormat.instance()).build()) {
			c.load();
			int n = renameIds(c);
			if (n == 0) return;
			c.save();
			LOGGER.info("[swaps] config {}: {} value(s) with ids of the old namespaces renamed", file, n);
		} catch (Exception e) {
			LOGGER.error("[creativeatmosphere] could not rename ids in config/{}: {}", file, e.toString());
		}
	}

	private static int renameIds(Config table) {
		int n = 0;
		for (Config.Entry e : table.entrySet()) {
			Object v = e.getValue();
			if (v instanceof Config sub) {
				n += renameIds(sub);
			} else if (v instanceof String s) {
				String r = OLD_ID.matcher(s).replaceAll("creativeatmosphere:");
				if (!r.equals(s)) {
					e.setValue(r);
					n++;
				}
			} else if (v instanceof List<?> list) {
				List<Object> out = new ArrayList<>();
				boolean changed = false;
				for (Object o : list) {
					Object r = o instanceof String s ? OLD_ID.matcher(s).replaceAll("creativeatmosphere:") : o;
					changed |= !r.equals(o);
					out.add(r);
				}
				if (changed) {
					e.setValue(out);
					n++;
				}
			}
		}
		return n;
	}

	private static void carryFleetFooted(String file) {
		Path dir = FMLPaths.CONFIGDIR.get();
		Path from = dir.resolve(RP_FILE);
		Path to = dir.resolve(file);
		if (!Files.isRegularFile(from)) return;
		try (CommentedFileConfig src = CommentedFileConfig.builder(from, TomlFormat.instance()).build()) {
			src.load();
			Object value = src.get(List.of("effects", "fleetFootedFov"));
			if (!(value instanceof Number number)) return;
			try (CommentedFileConfig dst = CommentedFileConfig.builder(to, TomlFormat.instance()).build()) {
				if (Files.isRegularFile(to)) dst.load();
				if (dst.contains("fleet_footed")) return;
				dst.set(List.of("fleet_footed", "fov"), number.doubleValue());
				dst.save();
			}
			LOGGER.info("[swaps] config [effects] fleetFootedFov = {} carried over from {} to {} [fleet_footed] fov", number, RP_FILE, file);
		} catch (Exception e) {
			LOGGER.error("[creativeatmosphere] could not carry fleetFootedFov over from config/{}: {}", RP_FILE, e.toString());
		}
	}
}
