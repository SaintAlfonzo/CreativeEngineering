// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;

import javax.annotation.Nullable;

/** A loaded Forge config's value by {@code file:key.path} (the file without .toml), for tips that depend on one. */
final class TipConfig {
	private TipConfig() {}

	/** Null when the file is not loaded (another side's config, or its mod is absent) or has no such key. */
	@Nullable
	static Object value(String key) {
		int colon = key.indexOf(':');
		ModConfig config = ConfigTracker.INSTANCE.fileMap().get(key.substring(0, colon) + ".toml");
		CommentedConfig data = config == null ? null : config.getConfigData();
		return data == null ? null : data.get(key.substring(colon + 1));
	}
}
