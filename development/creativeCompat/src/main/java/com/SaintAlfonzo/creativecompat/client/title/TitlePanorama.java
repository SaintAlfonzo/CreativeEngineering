// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client.title;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The title screen's panorama: one of {@link PanoramaSets}, picked at random once per game start, on the first resource
 * load. {@code mixin.TitleCubeMapMixin} puts it into every cube map made for the vanilla title pictures, the Panorama
 * mod's copy included. The vanilla pictures stay when no set is found, or when a resource pack the player added brings
 * its own title panorama.
 */
@Mod.EventBusSubscriber(modid = "creativecompat", value = Dist.CLIENT)
public final class TitlePanorama {

	private static final Logger LOGGER = LoggerFactory.getLogger("creativecompat");
	private static final ResourceLocation VANILLA = new ResourceLocation("textures/gui/title/background/panorama");
	private static final String FILE = "local/creativecompat/title_panorama.json";

	private static VisitRecord record;
	private static boolean picked;
	private static PanoramaSets.Entry shown;
	private static String world;
	private static ResourceKey<Level> lastDimension;

	private TitlePanorama() {}

	public static boolean isTitle(ResourceLocation base) {
		return VANILLA.equals(base);
	}

	/** Called as the title pictures are preloaded, on every resource load; picks on the first. Null: vanilla's pictures. */
	public static synchronized void pick(ResourceManager resources) {
		try {
			List<PanoramaSets.Entry> sets = PanoramaSets.read(resources.listResources(PanoramaSets.FOLDER, file -> file.getPath().endsWith(".png")).keySet());
			// a pack switched off since the pick takes its pictures with it
			if (picked && (shown == null || sets.contains(shown))) return;
			picked = true;
			shown = null;
			Optional<Resource> own = resources.getResource(new ResourceLocation(VANILLA.getNamespace(), VANILLA.getPath() + "_0.png"));
			if (own.isPresent() && own.get().sourcePackId().startsWith("file/")) return;
			VisitRecord visits = record();
			shown = PanoramaSets.pick(sets, visits.visitedOnLast(), visits.shown(), ThreadLocalRandom.current());
			if (shown == null) return;
			visits.show(shown.base().toString());
			LOGGER.info("[title panorama] {} of {} sets: {}", shown.base(), sets.size(), shown.when());
		} catch (RuntimeException e) {
			// never keep the game from starting for a picture
			LOGGER.warn("[title panorama] no pick, the vanilla pictures stay", e);
			shown = null;
		}
	}

	/** Puts the picked set into a title cube map's six pictures. */
	public static void apply(ResourceLocation[] images) {
		PanoramaSets.Entry set = shown;
		for (int n = 0; n < images.length; n++) {
			images[n] = set != null ? set.side(n) : new ResourceLocation(VANILLA.getNamespace(), VANILLA.getPath() + "_" + n + ".png");
		}
	}

	private static synchronized VisitRecord record() {
		if (record == null) record = VisitRecord.load(FMLPaths.GAMEDIR.get().resolve(FILE));
		return record;
	}

	// ── the dimensions entered ──

	@SubscribeEvent
	public static void onJoin(ClientPlayerNetworkEvent.LoggingIn event) {
		Minecraft mc = Minecraft.getInstance();
		String id = null;
		if (mc.getSingleplayerServer() != null) {
			id = "world:" + mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
		} else {
			ServerData server = mc.getCurrentServer();
			if (server != null && server.ip != null) id = "server:" + server.ip.toLowerCase(java.util.Locale.ROOT);
		}
		world = id == null ? null : VisitRecord.key(id);
		lastDimension = null;
		// large pictures: their graphics memory is free while a world is open, the title loads them again
		mc.execute(() -> release(mc.getTextureManager()));
	}

	@SubscribeEvent
	public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
		world = null;
		lastDimension = null;
	}

	/** By tick, not by a dimension event: walking through an Immersive Portal sends none. */
	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || world == null) return;
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || player.level.dimension() == lastDimension) return;
		lastDimension = player.level.dimension();
		record().enter(world, lastDimension.location().toString());
	}

	private static void release(TextureManager textures) {
		PanoramaSets.Entry set = shown;
		if (set == null) return;
		for (int n = 0; n < 6; n++) textures.release(set.side(n));
	}
}
