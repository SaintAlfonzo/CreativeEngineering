// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.client;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.donor.Donor;
import com.SaintAlfonzo.creativepaths.donor.UpstreamJars;
import com.SaintAlfonzo.creativepaths.graph.SignRules;
import com.SaintAlfonzo.creativepaths.shared.BuiltInPacks;
import com.SaintAlfonzo.creativepaths.shared.DonorJars;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Via Romana 2.2.3's art under our own names, in an in-memory resource pack read from the player's own copy of the jar
 * (Responsive Source License: read from the official file, never bundled). Without the file the pack is empty: the
 * Charting Map keeps the jar's own model (the vanilla map's sprite) and no screen opens (R78).
 */
public final class DonorLooks {

	private static final String PACK_ID = "creativepaths_donor_looks";
	private static final String VR = "assets/via_romana/";
	private static final String OWN = "assets/" + CreativePaths.MOD_ID + "/";
	/** How long the first resource load waits for the download. */
	private static final long WAIT_MILLIS = 120_000;

	public static final ResourceLocation BACKGROUND = gui("background_map");
	public static final ResourceLocation CHECK = gui("element_check");
	public static final ResourceLocation CANCEL = gui("element_cancel");

	private static Map<String, byte[]> files;

	private DonorLooks() {
	}

	public static ResourceLocation gui(String name) {
		return new ResourceLocation(CreativePaths.MOD_ID, "textures/gui/" + name + ".png");
	}

	public static ResourceLocation marker(String icon) {
		return gui("marker_" + (SignRules.validIcon(icon) ? icon : SignRules.ICONS.get(0)));
	}

	static void register(IEventBus modBus) {
		modBus.addListener(DonorLooks::onAddPackFinders);
	}

	private static void onAddPackFinders(AddPackFindersEvent event) {
		BuiltInPacks.addMemory(event, PackType.CLIENT_RESOURCES, PACK_ID, "Creative Paths: Via Romana 2.2.3 art, read from upstream/",
				Pack.Position.TOP, DonorLooks::files);
	}

	private static synchronized Map<String, byte[]> files() {
		if (files == null) files = build();
		return files;
	}

	private static Map<String, byte[]> build() {
		Map<String, byte[]> out = new HashMap<>();
		Donor.await(WAIT_MILLIS);
		if (!Donor.present()) {
			CreativePaths.LOGGER.warn("[creativepaths] no Via Romana 2.2.3 art: the donor jar is not usable:{}", Donor.problems());
			return out;
		}
		// path in the donor jar -> path in the pack
		Map<String, String> wanted = new LinkedHashMap<>();
		wanted.put(VR + "textures/item/charting_map.png", OWN + "textures/item/charting_map.png");
		wanted.put(VR + "models/item/charting_map.json", OWN + "models/item/charting_map.json");
		for (String name : new String[] {"background_map", "element_check", "element_cancel"}) {
			wanted.put(VR + "textures/screens/" + name + ".png", OWN + "textures/gui/" + name + ".png");
		}
		for (String icon : SignRules.ICONS) wanted.put(VR + "textures/screens/marker_" + icon + ".png", OWN + "textures/gui/marker_" + icon + ".png");
		try {
			Map<String, byte[]> donor = DonorJars.read(DonorJars.path(UpstreamJars.FOLDER, UpstreamJars.VIA_ROMANA_223),
					wanted.keySet().toArray(new String[0]));
			wanted.forEach((from, to) -> {
				byte[] bytes = donor.get(from);
				if (bytes == null) {
					CreativePaths.LOGGER.warn("[creativepaths] Via Romana 2.2.3 jar has no {}", from);
					return;
				}
				// The donor's model names its own sprite; ours lives under our namespace.
				if (to.endsWith(".json")) bytes = new String(bytes, StandardCharsets.UTF_8)
						.replace("via_romana:item/charting_map", CreativePaths.MOD_ID + ":item/charting_map").getBytes(StandardCharsets.UTF_8);
				out.put(to, bytes);
			});
			CreativePaths.LOGGER.info("[creativepaths] {} files of Via Romana 2.2.3 art from {}", out.size(), UpstreamJars.VIA_ROMANA_223.file());
		} catch (RuntimeException e) {
			CreativePaths.LOGGER.error("[creativepaths] Via Romana 2.2.3 jar could not be read", e);
			out.clear();
		}
		return out;
	}
}
