// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.donor;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.shared.BuiltInPacks;
import com.SaintAlfonzo.creativeengineering.shared.DonorJars;
import com.SaintAlfonzo.creativeengineering.shared.DonorWarning;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Create 6's looks on Create 0.5.1's blocks and items (R87, R90; mod-integration #235 to #241, feature_writeup/create_6.md).
 * Create 6's art is All Rights Reserved, so none of it is in our jars: an unmodified Create 6 jar sits in
 * {@code <game dir>/upstream/}, pinned by sha1 ({@link UpstreamJars}), and the files of {@link #exposed} go into an
 * in-memory resource pack under their own names. Client only.
 *
 * <p>The pack sits on top: at the bottom Create's own files would win. A jar that is missing is downloaded (19 MB) in the
 * background from the mod constructor on; one that cannot be had is a warning, and the 0.5.1 looks stay (D22).
 *
 * <p>The same pack holds the four sprites of the industrial iron window ({@code windows/}, #234) and the two sheets of the train map
 * ({@code create6/trainmap/}, #218).
 */
public final class Create6Looks {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String PACK_ID = "creativeengineering_create6_looks";
	private static final String CREATE = "assets/create/";
	private static final String PALETTES = CREATE + "textures/block/palettes/";
	private static final List<String> WINDOW_PARTS = List.of("", "_connected", "_end", "_pane_top");
	/** The item hatch's models (#223); they go over our plain ones (D22) and ask for Create's sprites. */
	/** Its parent is the closed model, under Create's name: renamed to ours on the copy. */
	private static final String OPEN_HATCH = "assets/" + CreativeEngineering.MODID + "/models/block/item_hatch/block_open.json";
	private static final List<String> HATCH_MODELS = List.of("block/item_hatch/block_closed.json", "block/item_hatch/block_open.json");
	/** The train map (#218) takes its trains from a sheet of its own and its small sprites from the widget sheet, which 0.5.1 also has. */
	public static final ResourceLocation TRAIN_MAP = new ResourceLocation(CreativeEngineering.MODID, "textures/gui/train_map.png");
	public static final ResourceLocation WIDGETS = new ResourceLocation(CreativeEngineering.MODID, "textures/gui/create6_widgets.png");
	/** How long the first resource load waits for the download; it goes on in the background for the next start. */
	private static final long WAIT_MINUTES = 5;

	/** The chat line of a missing donor jar (missing-upstream-warning.md): once per world joined. */
	private static final DonorWarning WARNING = new DonorWarning("message." + CreativeEngineering.MODID + ".donor_missing",
			UpstreamJars.FOLDER, UpstreamJars.CREATE_6);
	/** Set once the pack was read and the donor jar was not usable (missing, wrong file, still downloading, unreadable). */
	private static volatile boolean jarMissing;

	private static CompletableFuture<String> jarProblems = CompletableFuture.completedFuture("");
	@Nullable private static Map<String, byte[]> files;
	private static volatile boolean windowBorrowed;
	private static volatile boolean trainMap;

	private Create6Looks() {
	}

	/** From the mod constructor, on a client with Create. */
	public static void register(IEventBus modBus) {
		jarProblems = new CompletableFuture<>();
		Thread fetch = new Thread(() -> {
			try {
				jarProblems.complete(DonorJars.fetchMissing(UpstreamJars.FOLDER, UpstreamJars.CREATE_6));
			} catch (Throwable t) {
				jarProblems.completeExceptionally(t);
			}
		}, "Create 6 donor jar");
		fetch.setDaemon(true);
		fetch.start();
		modBus.addListener(Create6Looks::onAddPackFinders);
		MinecraftForge.EVENT_BUS.addListener(Create6Looks::onLoggingIn);
		MinecraftForge.EVENT_BUS.addListener(Create6Looks::onLoggingOut);
	}

	/** One yellow chat line per world joined when the Create 6 looks are off for want of the donor jar. */
	private static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
		if (jarMissing && event.getPlayer() != null) {
			WARNING.tell(event.getPlayer().getUUID(), DonorWarning.where(false), event.getPlayer()::sendSystemMessage);
		}
	}

	private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		WARNING.reset();
	}

	private static void onAddPackFinders(AddPackFindersEvent event) {
		BuiltInPacks.addMemory(event, PackType.CLIENT_RESOURCES, PACK_ID, "Create 6 looks, read from the donor jar",
				Pack.Position.TOP, Create6Looks::files);
	}

	/** Built once per game start, on the first read. */
	private static synchronized Map<String, byte[]> files() {
		if (files == null) files = build();
		return files;
	}

	private static Map<String, byte[]> build() {
		Map<String, byte[]> out = new HashMap<>();
		String problems;
		try {
			problems = jarProblems.get(WAIT_MINUTES, TimeUnit.MINUTES);
		} catch (TimeoutException e) {
			problems = "\n  " + UpstreamJars.CREATE_6.file() + " is still downloading after " + WAIT_MINUTES + " minutes, it is used at the next start";
		} catch (ExecutionException e) {
			problems = "\n  " + UpstreamJars.CREATE_6.file() + ": " + e.getCause();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			problems = "\n  interrupted";
		}
		if (!problems.isEmpty()) {
			jarMissing = true;
			LOGGER.warn("[creativeengineering] Create 6 looks are off, Create keeps its own: the donor jar is not usable:{}", problems);
			borrowWindow(out);
			return out;
		}
		try {
			// path in the donor jar -> path in the pack
			Map<String, String> wanted = new LinkedHashMap<>();
			for (String name : exposed()) wanted.put(name, name);
			for (String part : WINDOW_PARTS) wanted.put(PALETTES + "industrial_iron_window" + part + ".png", windowSprite(part));
			for (String door : HATCH_MODELS) wanted.put(CREATE + "models/" + door, "assets/" + CreativeEngineering.MODID + "/models/" + door);
			wanted.put(CREATE + "textures/gui/trainmap_sprite_sheet.png", packPath(TRAIN_MAP));
			wanted.put(CREATE + "textures/gui/widgets.png", packPath(WIDGETS));
			Map<String, byte[]> donor = DonorJars.read(DonorJars.path(UpstreamJars.FOLDER, UpstreamJars.CREATE_6), wanted.keySet().toArray(new String[0]));
			wanted.forEach((from, to) -> {
				byte[] bytes = donor.get(from);
				if (bytes == null) LOGGER.warn("[creativeengineering] Create 6 donor jar has no {}", from);
				else out.put(to, OPEN_HATCH.equals(to) ? new String(bytes, StandardCharsets.UTF_8)
						.replace("\"create:block/item_hatch/block_closed\"", "\"" + CreativeEngineering.MODID + ":block/item_hatch/block_closed\"")
						.getBytes(StandardCharsets.UTF_8) : bytes);
			});
			keepDreamsAndDesires(out);
			trainMap = out.containsKey(packPath(TRAIN_MAP)) && out.containsKey(packPath(WIDGETS));
			LOGGER.info("[creativeengineering] Create 6 looks: {} files from {}", out.size(), UpstreamJars.CREATE_6.file());
		} catch (IOException | RuntimeException e) {
			LOGGER.error("[creativeengineering] Create 6 looks are off, {} could not be read", UpstreamJars.CREATE_6.file(), e);
			jarMissing = true;
			out.clear();
			trainMap = false;
			borrowWindow(out);
		}
		return out;
	}

	/** Whether the industrial iron window wears the ornate iron window's sprites; settled once the pack was read. */
	public static boolean windowIsBorrowed() {
		return windowBorrowed;
	}

	/** Whether the train map has its sprites; without the donor it stays off (D22). */
	public static boolean hasTrainMap() {
		return trainMap;
	}

	private static String packPath(ResourceLocation file) {
		return "assets/" + file.getNamespace() + "/" + file.getPath();
	}

	/** The industrial iron window's sprites (#234) under the names our models ask for. */
	private static String windowSprite(String part) {
		return "assets/" + CreativeEngineering.MODID + "/textures/block/industrial_iron_window" + part + ".png";
	}

	/** Without the donor the window wears Create 0.5.1's ornate iron window (D22). */
	private static void borrowWindow(Map<String, byte[]> out) {
		windowBorrowed = true;
		for (String part : WINDOW_PARTS) {
			try {
				byte[] bytes = modFile("create", PALETTES + "ornate_iron_window" + part + ".png");
				if (bytes != null) out.put(windowSprite(part), bytes);
			} catch (IOException e) {
				LOGGER.error("[creativeengineering] Create's ornate iron window could not be read", e);
			}
		}
	}

	/**
	 * Every donor file the pack shows under its own name, by its path in the jar. A file kubejs/assets/create already replaces must not be
	 * here: this pack can sit above it.
	 */
	private static List<String> exposed() {
		List<String> out = new ArrayList<>();
		// #235 the two obsidian plates (D21)
		textures(out, "item/", "sturdy_sheet", "unprocessed_obsidian_sheet");
		// #236 contraption controls
		models(out, "block/contraption_controls/", "block", "button", "item", "indicator_0", "indicator_1", "indicator_2",
				"indicator_3", "indicator_4", "indicator_5", "indicator_6", "indicator_7");
		textures(out, "block/", "contraption_controls", "contraption_controls_frame");
		// #237 train controls
		models(out, "block/controls/", "block_closed", "block_open", "block_virtual", "item", "train/cover", "train/lever");
		textures(out, "block/", "controls", "controls_frame", "train_controller_base");
		// #238 rope pulley
		models(out, "block/rope_pulley/", "block", "item", "pulley_magnet", "rope_coil", "rope_half_magnet");
		textures(out, "block/", "rope_pulley", "rope_pulley_coil", "pulley_magnet");
		// #239 wood windows: flat pane items (R91); four woods have new sprites, the others are the same in both versions
		for (String wood : List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "crimson", "warped")) {
			models(out, "item/", wood + "_window_pane");
		}
		for (String wood : List.of("dark_oak", "jungle", "oak", "spruce")) {
			textures(out, "block/palettes/", wood + "_window", wood + "_window_connected");
		}
		// #240 potato cannon
		models(out, "item/potato_cannon/", "item", "cog");
		textures(out, "item/", "potato_cannon");
		// #241 linked controller
		models(out, "item/linked_controller/", "item", "powered", "button");
		textures(out, "item/", "linked_controller", "linked_controller_powered");
		// #223 item hatch: new sprites, Create 0.5.1 has none of these names
		textures(out, "block/", "hatch", "hatch_closed", "hatch_open");
		return out;
	}

	private static void models(List<String> out, String folder, String... names) {
		for (String name : names) out.add(CREATE + "models/" + folder + name + ".json");
	}

	private static void textures(List<String> out, String folder, String... names) {
		for (String name : names) out.add(CREATE + "textures/" + folder + name + ".png");
	}

	/** Dreams and Desires draws these models with Create's own sprites, cut for the 0.5.1 layout. */
	private static final List<String> DD_MODELS = List.of("block/helm/block", "block/helm/item", "item/excavation_drill/gear",
			"item/excavation_drill/head", "item/excavation_drill/item", "item/excavation_drill/model", "item/handheld_nozzle/gear",
			"item/handheld_nozzle/item");
	private static final List<String> DD_SPRITES = List.of("block/contraption_controls_frame", "block/contraption_controls", "item/potato_cannon");

	/**
	 * Keeps the helm, excavation drill and handheld nozzle of Dreams and Desires as they were: the 0.5.1 sprites go on
	 * under a name of ours, and the copies of those models in this pack ask for that name.
	 */
	private static void keepDreamsAndDesires(Map<String, byte[]> out) throws IOException {
		if (!ModList.get().isLoaded("create_dd")) return;
		for (String sprite : DD_SPRITES) {
			byte[] bytes = modFile("create", CREATE + "textures/" + sprite + ".png");
			if (bytes == null) return;
			out.put("assets/" + CreativeEngineering.MODID + "/textures/create_0_5/" + sprite + ".png", bytes);
		}
		for (String model : DD_MODELS) {
			String path = "assets/create_dd/models/" + model + ".json";
			byte[] bytes = modFile("create_dd", path);
			if (bytes == null) continue;
			String json = new String(bytes, StandardCharsets.UTF_8);
			for (String sprite : DD_SPRITES) {
				json = json.replace("\"create:" + sprite + "\"", "\"" + CreativeEngineering.MODID + ":create_0_5/" + sprite + "\"");
			}
			out.put(path, json.getBytes(StandardCharsets.UTF_8));
		}
	}

	/** One file of an installed mod's jar, or null. */
	@Nullable
	private static byte[] modFile(String modId, String path) throws IOException {
		IModFileInfo info = ModList.get().getModFileById(modId);
		Path file = info == null ? null : info.getFile().findResource(path);
		return file != null && Files.isRegularFile(file) ? Files.readAllBytes(file) : null;
	}
}
