// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativecommon.swap.ConfigRename;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.mojang.logging.LogUtils;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * One-time carry-over of the config sections that moved into this jar, so a player's values survive the update. Runs at
 * construction, before this jar registers its config (Forge reads the COMMON configs after every constructor, so
 * Creative Compat has not yet dropped the moved sections from its file):
 * <ul>
 * <li>The split from Creative Compat (row creative-split #1): {@code [fleet_footed]}, {@code [boat_friction]},
 * {@code [shrapnel]}, {@code [item_physics]}, {@code [surface]}, {@code [melting]}, {@code [debug]} and {@code [mixins]}
 * from {@code creativecompat-common.toml}, copied whole when this jar's file has none of them yet
 * ({@link ConfigRename#carrySections} for a new file, {@link ConfigRename#mergeSections} for an existing one). Forge drops
 * the keys of {@code [mixins]} that are Compat's when it corrects this file, and Compat drops the moved sections from
 * its own.</li>
 * <li>The older carries Compat made in the wave 2 carve (plan_wave2_publish.md W2-8, W2-3), kept for a world last
 * played before that carve: {@code [melting]} from {@code creativecommon-common.toml}, and Raspberry Pie's
 * {@code [effects] fleetFootedFov} from {@code solraspberrypie-client.toml} into {@code [fleet_footed] fov}. Each only
 * when this file still has no such section after the first step.</li>
 * </ul>
 */
final class MovedKeys {

	private static final Logger LOGGER = LogUtils.getLogger();

	static final String COMPAT_FILE = "creativecompat-common.toml";
	static final List<String> COMPAT_SECTIONS = List.of("fleet_footed", "boat_friction", "shrapnel", "item_physics",
			"surface", "melting", "debug", "mixins");
	static final String COMMON_FILE = "creativecommon-common.toml";
	static final List<String> COMMON_SECTIONS = List.of("melting");
	static final String RP_FILE = "solraspberrypie-client.toml";

	private MovedKeys() {}

	static void carryOver(String file) {
		carry(COMPAT_FILE, file, COMPAT_SECTIONS);
		carry(COMMON_FILE, file, COMMON_SECTIONS);
		carryFleetFooted(file);
	}

	/** Copy the sections of {@code from} that {@code file} lacks: whole into a new file, else one by one. */
	private static void carry(String from, String file, List<String> sections) {
		try {
			if (ConfigRename.carrySections(from, file, sections)) {
				LOGGER.info("[swaps] config {} carried over from {} to {}", sections, from, file);
				return;
			}
			List<String> merged = ConfigRename.mergeSections(from, file, sections);
			if (!merged.isEmpty()) LOGGER.info("[swaps] config {} carried over from {} to {}", merged, from, file);
		} catch (Exception e) {
			LOGGER.error("[creativeelements] could not carry config sections over from config/{}: {}", from, e.toString());
		}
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
			LOGGER.error("[creativeelements] could not carry fleetFootedFov over from config/{}: {}", RP_FILE, e.toString());
		}
	}
}
