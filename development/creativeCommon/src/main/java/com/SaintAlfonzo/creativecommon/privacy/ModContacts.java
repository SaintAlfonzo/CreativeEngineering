// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.privacy;

import com.SaintAlfonzo.creativecommon.util.EarlyConfig;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.List;
import java.util.Locale;

/**
 * Stops the lookups other mods make by themselves (feature_writeup/privacy.md 4.2, TODO privacy #3): update checks,
 * supporter lists and Mystical Oak Tree's IP and weather queries. Each one hands the player's address to an outside
 * host. Mods with a switch are set in their own config; these have none.
 *
 * <p>A {@link ProxySelector} in front of the JVM's own: an address on {@link #BLOCKED} is sent to a closed local port,
 * so the mod sees the same refused connection as a player who is offline. Everything else keeps the proxy it had.
 * Lookups a player starts (Etched music, Pastebin, WorldEdit paste), Mojang's session and asset servers, and the
 * donor jar downloads are not on the list.
 *
 * <p>Installed from the mixin plugin, before any mod is constructed: some of these run in a constructor. The switch is
 * read straight from the file for the same reason ({@link EarlyConfig}).
 */
public final class ModContacts extends ProxySelector {

	private static final Logger LOGGER = LogUtils.getLogger();
	static final String FILE = "creativecommon-common.toml";
	static final String KEY = "blockModContacts";

	/** Host plus path prefix. Written as they stand in the jars ({@code tools/outbound_scan.py} lists them). */
	static final List<String> BLOCKED = List.of(
			// update checks
			"v.kubejs.com/",
			"data.chocolateminecraft.com/",
			// Mystical Oak Tree: public IP, location, weather, facts, names, quotes
			"checkip.amazonaws.com/",
			"api.api-ninjas.com/",
			"api.weatherunlocked.com/",
			"www.fantasynamegenerators.com/",
			// ApexCore's download site list
			"api.stopmodreposts.org/",
			// supporter and contributor lists
			"raw.githubusercontent.com/vazkii/",
			"raw.githubusercontent.com/vazkiimods/",
			"raw.githubusercontent.com/blusunrize/",
			"raw.githubusercontent.com/shadows-of-fire/",
			"raw.githubusercontent.com/layers-of-railways/",
			"raw.githubusercontent.com/mehvahdjukaar/",
			"raw.githubusercontent.com/mortuusars/",
			"raw.githubusercontent.com/teammidnightdust/",
			"raw.githubusercontent.com/fonnymunkey/",
			"gist.githubusercontent.com/bl4ckscor3/");

	private static final Proxy CLOSED =
			new Proxy(Proxy.Type.HTTP, new InetSocketAddress(InetAddress.getLoopbackAddress(), 9));

	private static boolean installed;
	private final ProxySelector next;

	ModContacts(ProxySelector next) {
		this.next = next;
	}

	/** Puts the block in place once; false when the switch is off. */
	public static synchronized boolean install() {
		if (installed) {
			return true;
		}
		if (!EarlyConfig.on(FILE, MojangReporting.TABLE, KEY)) {
			LOGGER.info("Outside lookups of other mods allowed ([{}] {} = false)", MojangReporting.TABLE, KEY);
			return false;
		}
		ProxySelector.setDefault(new ModContacts(ProxySelector.getDefault()));
		installed = true;
		LOGGER.info("Outside lookups of other mods blocked ([{}] {} = true): update checks, supporter lists, IP lookups",
				MojangReporting.TABLE, KEY);
		return true;
	}

	static boolean blocked(URI uri) {
		String host = uri == null ? null : uri.getHost();
		if (host == null) {
			return false;
		}
		String path = uri.getPath() == null || uri.getPath().isEmpty() ? "/" : uri.getPath();
		// an https request through java.net.http asks for the proxy with the full address; the older client may pass
		// the host only, so a list entry that is a whole host also matches without a path
		String at = (host + path).toLowerCase(Locale.ROOT);
		for (String b : BLOCKED) {
			if (at.startsWith(b)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public List<Proxy> select(URI uri) {
		if (blocked(uri)) {
			LOGGER.debug("Blocked an outside lookup to {}", uri.getHost());
			return List.of(CLOSED);
		}
		return next == null ? List.of(Proxy.NO_PROXY) : next.select(uri);
	}

	@Override
	public void connectFailed(URI uri, SocketAddress address, IOException e) {
		if (next != null && !blocked(uri)) {
			next.connectFailed(uri, address, e);
		}
	}
}
