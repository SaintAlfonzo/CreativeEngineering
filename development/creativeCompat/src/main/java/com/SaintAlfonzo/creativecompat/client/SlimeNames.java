// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import java.nio.file.Files;
import java.nio.file.Path;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.electronwill.nightconfig.toml.TomlParser;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Which pair of names slimes and magma cubes have ([names] slimes), for the lang script (kubejs/names.js). Read from the
 * file: the first language load can come before Forge has loaded the config.
 */
public final class SlimeNames {

	private SlimeNames() {}

	/** {@code CUBES} or {@code SLIMES}. */
	public static String pair() {
		return pair(FMLPaths.CONFIGDIR.get().resolve(CreativeCompat.MOD_ID + "-common.toml"));
	}

	static String pair(Path file) {
		try (var reader = Files.isRegularFile(file) ? Files.newBufferedReader(file) : null) {
			Object value = reader == null ? null : new TomlParser().parse(reader).get("names.slimes");
			if (value != null) return CompatConfig.Names.Slimes.valueOf(value.toString()).name();
		} catch (Exception e) {
			CreativeCompat.LOGGER.warn("[creativecompat] [names] slimes could not be read, using the default: {}", e.toString());
		}
		return CompatConfig.Names.Slimes.CUBES.name();
	}
}
