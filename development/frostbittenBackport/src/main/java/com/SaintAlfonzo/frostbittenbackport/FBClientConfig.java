// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.ForgeConfigSpec;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** {@code config/frostbittenbackport-client.toml}: where the Minecraft 26.4 assets come from. */
public final class FBClientConfig {
	private FBClientConfig() {}

	private static final String FILE = FrostbittenBackport.MOD_ID + "-client.toml";

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.ConfigValue<String> LOCAL_JAR;
	public static final ForgeConfigSpec.BooleanValue OFFLINE;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.push("assets");
		LOCAL_JAR = b.comment("Path (absolute, or relative to the game folder) to a Minecraft 26.4 client jar to read the textures, sounds and models from first. Empty: look in",
						"the launcher's folders, then download from Mojang. The assets are built once into frostbittenbackport_assets/",
						"in the game folder; delete that folder to rebuild them.")
				.define("localJar", "");
		OFFLINE = b.comment("Use nothing but localJar: no launcher folders and no download. With no cache yet, the 26.4 sounds",
						"(which are not in the jar) stay missing, so this mostly tests the missing-assets warning.")
				.define("offline", false);
		b.pop();
		SPEC = b.build();
	}

	/** The two settings as the file has them; see {@link #readEarly}. */
	public record Early(String localJar, boolean offline) {}

	/**
	 * Reads the settings from the file itself. Forge gathers the resource packs (when the assets are built) before it loads
	 * the client configs, and an unloaded spec value silently returns its default. No file yet, or a missing or wrong
	 * value: the default.
	 */
	public static Early readEarly(Path configDir) {
		Path file = configDir.resolve(FILE);
		if (Files.isRegularFile(file)) {
			try (Reader in = Files.newBufferedReader(file)) {
				Config toml = new TomlParser().parse(in);
				Object jar = toml.get("assets.localJar");
				Object offline = toml.get("assets.offline");
				return new Early(jar instanceof String text ? text : "", Boolean.TRUE.equals(offline));
			} catch (Exception e) {
				LogUtils.getLogger().warn("FrostbittenAssets: {} is unreadable, using the defaults ({})", FILE, e.toString());
			}
		}
		return new Early("", false);
	}
}
