// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client.assets;

import com.SaintAlfonzo.frostbittenbackport.FBClientConfig;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.resource.PathPackResources;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Client only: builds the Minecraft 26.4 asset cache ({@link AssetCache}) when the resource packs are first gathered, and
 * serves it as a hidden, always-on resource pack just above vanilla. Without it the game still loads; the player gets
 * one chat warning per launch, and the next launch tries again.
 */
public final class FBAssets {
	private FBAssets() {}

	private static final Logger LOG = LogUtils.getLogger();
	public static final String PACK_ID = FrostbittenBackport.MOD_ID + "_assets";
	private static AssetCache.Result result;
	private static boolean warned;

	public static void addPack(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
		AssetCache.Result r = result;
		if (r == null) {
			r = result = build();
		}
		Path pack = r.pack();
		if (pack == null) return;
		event.addRepositorySource((consumer, constructor) -> {
			try (PathPackResources probe = new PathPackResources(PACK_ID, pack)) {
				PackMetadataSection meta = probe.getMetadataSection(PackMetadataSection.SERIALIZER);
				if (meta == null) throw new IOException("no pack.mcmeta");
				consumer.accept(constructor.create(PACK_ID, Component.literal("Frostbitten Backport: Minecraft " + AssetCache.VERSION + " assets"),
						true, () -> new PathPackResources(PACK_ID, pack), meta, Pack.Position.BOTTOM, PackSource.BUILT_IN, true));
			} catch (IOException e) {
				LOG.warn("FrostbittenAssets: cache pack unreadable ({}); delete {} to rebuild it", e.getMessage(), AssetCache.DIR);
			}
		});
	}

	private static AssetCache.Result build() {
		String version = ModList.get().getModContainerById(FrostbittenBackport.MOD_ID)
				.map(c -> c.getModInfo().getVersion().toString()).orElse("unknown");
		FBClientConfig.Early config = FBClientConfig.readEarly(FMLPaths.CONFIGDIR.get());
		AssetCache.Options options = new AssetCache.Options(config.localJar(), !config.offline(), !config.offline(),
				"FrostbittenBackport/" + version);
		AssetCache.Result r;
		try {
			AssetCache cache = new AssetCache(FMLPaths.GAMEDIR.get(), options, AssetManifest.load(), m -> LOG.info("FrostbittenAssets: {}", m));
			long t = System.nanoTime();
			r = cache.ensure();
			long ms = (System.nanoTime() - t) / 1_000_000;
			switch (r.status()) {
				case CACHED -> LOG.info("FrostbittenAssets: using the cache in {} ({} files)", AssetCache.DIR, r.files());
				case BUILT -> LOG.info("FrostbittenAssets: built {} files into {} in {} ms: {}", r.files(), AssetCache.DIR, ms, r.source());
				case FAILED -> LOG.warn("FrostbittenAssets: could not get the Minecraft {} assets ({}; {} files missing; found: {}){}",
						AssetCache.VERSION, r.message(), r.missing(), r.source(), r.pack() != null ? "; serving the older cache" : "");
			}
		} catch (IOException e) {
			r = new AssetCache.Result(AssetCache.Status.FAILED, null, "error", 0, -1, e.getMessage());
			LOG.warn("FrostbittenAssets: {}", e.getMessage());
		}
		return r;
	}

	/** One chat line per launch when the assets are missing. */
	public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
		AssetCache.Result r = result;
		if (warned || r == null || r.status() != AssetCache.Status.FAILED) return;
		warned = true;
		Minecraft.getInstance().gui.getChat().addMessage(Component.translatable("frostbittenbackport.assets.missing",
				AssetCache.VERSION, AssetCache.DIR).withStyle(ChatFormatting.YELLOW));
	}
}
