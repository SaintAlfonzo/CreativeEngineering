// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.packversion.client;

import com.SaintAlfonzo.creativecommon.packversion.PackVersion;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/** The client half of {@link PackVersion}: what happens when the server's version arrives. */
public final class PackVersionClient {
	private static final Logger LOG = LogUtils.getLogger();

	private PackVersionClient() {
	}

	public static void onServerVersion(String server) {
		Minecraft mc = Minecraft.getInstance();
		String client = PackVersion.local();
		Integer cmp = PackVersion.compare(client, server);
		if (cmp == null || cmp == 0) return;
		if (cmp > 0) {
			LOG.info("[creativecommon] this client runs pack {}, the server runs the older {}", client, server);
			if (mc.player != null) {
				mc.player.displayClientMessage(Component.translatable("creativecommon.pack_version.newer", server, client)
						.withStyle(ChatFormatting.YELLOW), false);
			}
			return;
		}
		LOG.warn("[creativecommon] this client runs pack {}, the server runs {}: disconnecting, the pack needs an update", client, server);
		// after the packet handler returns, the way the pause menu's Disconnect button leaves a server
		mc.tell(() -> {
			if (mc.level != null) {
				mc.level.disconnect();
			}
			mc.clearLevel();
			mc.setScreen(new PackOutdatedScreen(server, client));
		});
	}
}
