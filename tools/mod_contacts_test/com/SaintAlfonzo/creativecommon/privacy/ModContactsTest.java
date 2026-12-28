// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.privacy;

import com.SaintAlfonzo.creativecommon.util.EarlyConfig;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/** Blocked addresses fail like an offline lookup in both HTTP clients; everything else still connects. No outside traffic. */
public final class ModContactsTest {

	private static int bad;
	private static int n;

	private static void check(String what, boolean ok) {
		n++;
		if (!ok) {
			bad++;
			System.out.println("FAIL " + what);
		}
	}

	private static boolean refusedOld(String url) throws Exception {
		HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
		c.setConnectTimeout(3000);
		try {
			c.getInputStream().close();
			return false;
		} catch (IOException e) {
			return !(e instanceof java.net.UnknownHostException);
		}
	}

	private static boolean refusedNew(String url) throws Exception {
		try {
			HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString());
			return false;
		} catch (IOException e) {
			return true;
		}
	}

	public static void main(String[] a) throws Exception {
		for (String u : List.of(
				"https://v.kubejs.com/update-check",
				"http://data.chocolateminecraft.com/Versions_",
				"http://checkip.amazonaws.com/",
				"http://checkip.amazonaws.com",
				"https://raw.githubusercontent.com/VazkiiMods/Quark/master/contributors.properties",
				"https://raw.githubusercontent.com/Vazkii/Botania/master/contributors.properties",
				"https://raw.githubusercontent.com/mortuusars/resources/refs/heads/main/supporters/uuids/gilded.json")) {
			check("blocked " + u, ModContacts.blocked(URI.create(u)));
		}
		for (String u : List.of(
				"https://sessionserver.mojang.com/session/minecraft/profile/",
				"https://resources.download.minecraft.net/ab/abcd",
				"https://cdn.modrinth.com/data/1DWmBJVA/versions/PDi0T5xs/letsdo-vinery-fabric-1.5.5.jar",
				"https://mediafilez.forgecdn.net/files/4793/221/letsdo-vinery-forge-1.3.10.jar",
				"https://raw.githubusercontent.com/someone/pictures/main/a.png",
				"https://api-v2.soundcloud.com/resolve",
				"file:/tmp/x")) {
			check("allowed " + u, !ModContacts.blocked(URI.create(u)));
		}
		check("no address", !ModContacts.blocked(null));
		check("switch off", !EarlyConfig.parse(List.of("[privacy]", "\tblockModContacts = false"), "privacy", ModContacts.KEY));
		check("switch absent", EarlyConfig.parse(List.of("[privacy]", "\tacceptUnsignedChat = false"), "privacy", ModContacts.KEY));
		check("other key unchanged", !EarlyConfig.parse(List.of("[privacy]", "blockMojangReporting = false"), "privacy", MojangReporting.KEY));

		ProxySelector.setDefault(new ModContacts(ProxySelector.getDefault()));
		check("old client http refused", refusedOld("http://checkip.amazonaws.com/"));
		check("old client https refused", refusedOld("https://v.kubejs.com/update-check"));
		check("new client https refused", refusedNew("https://raw.githubusercontent.com/mortuusars/x"));
		HttpServer s = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		s.createContext("/", x -> {
			x.sendResponseHeaders(204, -1);
			x.close();
		});
		s.start();
		String local = "http://127.0.0.1:" + s.getAddress().getPort() + "/";
		check("old client still connects", !refusedOld(local));
		check("new client still connects", !refusedNew(local));
		s.stop(0);
		System.out.println(bad == 0 ? "ALL " + n + " OK" : bad + " FAILED");
		System.exit(bad == 0 ? 0 : 1);
	}
}
