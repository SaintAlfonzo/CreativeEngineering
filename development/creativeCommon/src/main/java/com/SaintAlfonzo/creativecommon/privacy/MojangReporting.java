// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.privacy;

import com.SaintAlfonzo.creativecommon.util.EarlyConfig;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * The client switch {@code [privacy] blockMojangReporting} of {@code creativecommon-client.toml}
 * (feature_writeup/privacy.md 4.2, TODO privacy #2). When on, the game talks to Mojang's user API through authlib's
 * offline service ({@code mixin/MojangUserApiOfflineMixin}), never holds a chat signing key
 * ({@code mixin/ProfileKeyNoSigningMixin}), and hides the markers vanilla adds for unsigned chat
 * ({@code mixin/ChatNotSecureTagMixin}, {@code mixin/UnsecureServerToastMixin}).
 *
 * <p>Read straight from the file, once: the user API service is built in {@code Minecraft}'s constructor, before Forge
 * loads mod configs, so {@link com.SaintAlfonzo.creativecommon.CommonClientConfig} has no value yet. The spec entry
 * there writes the key and its comment into the file; a change applies on the next game start.
 */
public final class MojangReporting {

	private static final Logger LOGGER = LogUtils.getLogger();
	static final String FILE = "creativecommon-client.toml";
	static final String TABLE = "privacy";
	static final String KEY = "blockMojangReporting";

	private static Boolean blocked;

	private MojangReporting() {}

	/** True unless the player's client config sets the switch to false. */
	public static boolean blocked() {
		if (blocked == null) {
			blocked = EarlyConfig.on(FILE, TABLE, KEY);
		}
		return blocked;
	}

	/** One startup line saying which way the switch is set (no player data). */
	public static void logState() {
		if (blocked()) {
			LOGGER.info("Mojang user API offline ([{}] {} = true): no chat signing key, no abuse reports, no telemetry",
					TABLE, KEY);
		} else {
			LOGGER.info("Mojang user API online ([{}] {} = false): vanilla chat signing and reporting", TABLE, KEY);
		}
	}
}
