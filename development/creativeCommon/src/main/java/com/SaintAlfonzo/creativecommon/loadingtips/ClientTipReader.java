// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import com.SaintAlfonzo.creativecommon.CreativeCommon;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * The reader of the loading screens' tips. A loading screen shows before the game knows the server's config, the
 * player's level there or where they have been, so this answers from this game folder's configs and from what earlier
 * worlds showed, kept in {@link #STATE}: every dimension this player was in, and whether they were an operator (or had
 * cheats) when they last left a world.
 */
@Mod.EventBusSubscriber(modid = CreativeCommon.MODID, value = Dist.CLIENT)
public final class ClientTipReader implements Tip.Reader {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String STATE = "config/creativecommon/loading_tips_seen.csv";
	private static final int OPERATOR_LEVEL = 2;
	static final ClientTipReader INSTANCE = new ClientTipReader();

	private final Set<String> visited = new TreeSet<>();
	private boolean operator;

	private ClientTipReader() {
		Path file = file();
		if (!Files.isRegularFile(file)) return;
		try {
			for (String line : Files.readAllLines(file)) {
				if (line.startsWith("dimension,")) visited.add(line.substring("dimension,".length()));
				else if (line.equals("operator,true")) operator = true;
			}
		} catch (IOException e) {
			LOGGER.warn("Loading tips: could not read {}: {}", STATE, e.toString());
		}
	}

	/** This player, for the Book of Tips (Creative Compat), which hides the same tips as the loading screens. */
	public static Tip.Reader get() {
		return INSTANCE;
	}

	private static Path file() {
		return FMLPaths.GAMEDIR.get().resolve(STATE);
	}

	private void save() {
		List<String> lines = new ArrayList<>(List.of("kind,value", "operator," + operator));
		for (String dimension : visited) lines.add("dimension," + dimension);
		try {
			Files.createDirectories(file().getParent());
			Files.write(file(), lines);
		} catch (IOException e) {
			LOGGER.warn("Loading tips: could not write {}: {}", STATE, e.toString());
		}
	}

	@Override
	public Object config(String key) {
		return TipConfig.value(key);
	}

	@Override
	public boolean operator() {
		LocalPlayer player = Minecraft.getInstance().player;
		return operator || player != null && player.hasPermissions(OPERATOR_LEVEL);
	}

	@Override
	public boolean visited(String dimension) {
		return visited.contains(dimension);
	}

	/** The key bound to an action; the action's own name when it has none. */
	static Component key(String action) {
		for (KeyMapping key : Minecraft.getInstance().options.keyMappings) {
			if (key.getName().equals(action) && !key.isUnbound()) return key.getTranslatedKeyMessage();
		}
		return Component.translatable(action);
	}

	@SubscribeEvent
	public static void onJoinLevel(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide && event.getEntity() instanceof LocalPlayer
				&& INSTANCE.visited.add(event.getLevel().dimension().location().toString())) {
			INSTANCE.save();
		}
	}

	@SubscribeEvent
	public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
		LocalPlayer player = event.getPlayer();
		if (player == null || player.hasPermissions(OPERATOR_LEVEL) == INSTANCE.operator) return;
		INSTANCE.operator = !INSTANCE.operator;
		INSTANCE.save();
	}
}
