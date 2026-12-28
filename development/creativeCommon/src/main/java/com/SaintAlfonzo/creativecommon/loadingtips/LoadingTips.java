package com.SaintAlfonzo.creativecommon.loadingtips;

import com.SaintAlfonzo.creativecommon.CreativeCommon;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * The loading screens' tip list, from every resource pack: {@code assets/<namespace>/loading_tips/<name>.json}
 * ({@link TipFiles} has the format).
 */
public final class LoadingTips extends SimpleJsonResourceReloadListener {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static volatile List<Tip> tips = List.of();

	private LoadingTips() {
		super(new Gson(), TipSources.FOLDER);
	}

	public static List<Tip> tips() {
		return tips;
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
		TipFiles.Result read = TipFiles.read(files);
		tips = read.tips();
		LoadingTipBar.reset();
		LOGGER.info("Loading tips: {}", read);
	}

	@Mod.EventBusSubscriber(modid = CreativeCommon.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Reload {
		private Reload() {}

		@SubscribeEvent
		public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
			event.registerReloadListener(new LoadingTips());
		}
	}
}
