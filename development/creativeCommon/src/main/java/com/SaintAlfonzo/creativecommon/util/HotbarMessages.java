// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sends a line to the message slot above the hotbar (the jukebox "Now playing" line), tagged with its source and type
 * so that Creative Compat's handler (client/HotbarLines) shows lines from different senders one at a time, by priority.
 *
 * <p>The tag travels in the component's style insertion ({@code cehotbar:<source>/<type>}), which is not drawn. Without
 * a handler the line shows as any vanilla overlay message does. A handler reads it on the client from the overlay
 * system message ({@code ClientChatReceivedEvent.System} with {@code isOverlay()}) through {@link #tagOf}.
 */
public final class HotbarMessages {
	private static final String PREFIX = "cehotbar:";

	private HotbarMessages() {
	}

	/** Shows {@code text} to the player; {@code source} names the feature ("pet"), {@code type} the event ("death"). */
	public static void send(ServerPlayer player, String source, String type, Component text) {
		player.displayClientMessage(text.copy().withStyle(style -> style.withInsertion(PREFIX + source + '/' + type)), true);
	}

	/** {@code "<source>/<type>"} of a line sent with {@link #send}, or {@code null} for any other component. */
	public static String tagOf(Component message) {
		String insertion = message.getStyle().getInsertion();
		return insertion != null && insertion.startsWith(PREFIX) ? insertion.substring(PREFIX.length()) : null;
	}
}
