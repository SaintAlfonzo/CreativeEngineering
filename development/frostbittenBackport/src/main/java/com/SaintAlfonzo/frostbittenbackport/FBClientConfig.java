// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/frostbittenbackport-client.toml}: where the Minecraft 26.4 assets come from. */
public final class FBClientConfig {
	private FBClientConfig() {}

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
}
