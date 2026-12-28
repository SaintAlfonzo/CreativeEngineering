// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.util;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * An on/off switch read straight from a config file, for code that runs before Forge loads mod configs. The spec entry
 * of the same key writes it and its comment into the file; a change applies on the next game start.
 */
public final class EarlyConfig {

	private static final Logger LOGGER = LogUtils.getLogger();

	private EarlyConfig() {}

	/** {@code [table] key} of {@code config/file}; true when the file or the key is absent or not a boolean. */
	public static boolean on(String file, String table, String key) {
		return read(FMLPaths.CONFIGDIR.get().resolve(file), table, key);
	}

	static boolean read(Path file, String table, String key) {
		if (!Files.isRegularFile(file)) {
			return true;
		}
		try {
			return parse(Files.readAllLines(file), table, key);
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Could not read {} ({}); [{}] {} stays on", file.getFileName(), e.toString(), table, key);
			return true;
		}
	}

	public static boolean parse(List<String> lines, String wantedTable, String key) {
		String table = "";
		for (String raw : lines) {
			String line = raw.strip();
			if (line.startsWith("[")) {
				table = line.replaceAll("^\\[+|\\]+$", "").strip();
				continue;
			}
			if (!wantedTable.equals(table) || !line.startsWith(key)) {
				continue;
			}
			String rest = line.substring(key.length()).strip();
			if (!rest.startsWith("=")) {
				continue;
			}
			String value = rest.substring(1).split("#", 2)[0].strip();
			if (value.equals("false")) {
				return false;
			}
			if (value.equals("true")) {
				return true;
			}
		}
		return true;
	}
}
