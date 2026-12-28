// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempSync;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ScreenEvent;

import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * A mob's temperature on the client: asked from the server for the mob looked at (TempSync messages 7 and 8). Minecraft
 * Comes Alive's interact screen always shows the villager's level icon under its text lines; hovering it names the
 * level, and with a Thermometer held or worn the degrees and what moves them (CA-3, row temperature #123). The WTHIT line
 * is {@code WthitMobTemperature}.
 */
public final class MobTempInfo {

	private MobTempInfo() {}

	private static final int X = 12, Y = 102, ICON = 16;
	private static final String SCREEN = "InteractScreen", MCA = "mca.client.gui.";
	@Nullable private static Field villager;
	@Nullable private static Class<?> looked;

	/** What the server last said about {@code entity}, asked again at most once a second; null until it answered. */
	@Nullable
	public static TempSync.MobInfo info(Entity entity) {
		long now = entity.level.getGameTime();
		if (TempClientState.mobAsked != entity.getId() || now - TempClientState.mobAskedAt >= 20 || now < TempClientState.mobAskedAt) {
			if (TempClientState.MOBS.size() > 64) TempClientState.MOBS.clear();
			TempClientState.mobAsked = entity.getId();
			TempClientState.mobAskedAt = now;
			var net = Minecraft.getInstance().getConnection();
			if (net != null && TempSync.CHANNEL.isRemotePresent(net.getConnection())) TempSync.CHANNEL.sendToServer(new TempSync.MobAsk(entity.getId()));
		}
		return TempClientState.MOBS.get(entity.getId());
	}

	/** ScreenEvent.Render.Post: the icon on the interact screen. */
	public static void onScreenRender(ScreenEvent.Render.Post event) {
		Screen screen = event.getScreen();
		Entity mob = villager(screen);
		if (mob == null || !WorldTemperature.enabled()) return;
		TempSync.MobInfo info = info(mob);
		if (info == null) return;
		PoseStack pose = event.getPoseStack();
		pose.pushPose();
		pose.translate(X, Y, 400);
		TempHud.drawLevel(pose, info.at(), ICON);
		pose.popPose();
		int mx = event.getMouseX(), my = event.getMouseY();
		if (mx >= X && mx < X + ICON && my >= Y && my < Y + ICON) screen.renderComponentTooltip(pose, lines(info), mx, my);
	}

	private static List<Component> lines(TempSync.MobInfo info) {
		List<Component> out = new ArrayList<>();
		boolean exact = TempClientState.thermometer;
		TempScale.Unit unit = TempClientConfig.UNIT.get();
		var p = WorldTemperature.params();
		out.add(Component.translatable("creativeatmosphere.temperature.title"));
		out.add(TempHud.line("creativeatmosphere.temperature.body", info.at(), info.felt(), exact, unit));
		if (!exact) {
			out.add(Component.translatable("creativeatmosphere.temperature.thermometer_hint").withStyle(ChatFormatting.DARK_GRAY));
			return out;
		}
		out.add(TempHud.line("creativeatmosphere.temperature.world", TempScale.levelOf(info.world(), p), info.world(), true, unit));
		if (info.warm() > 0) out.add(Component.translatable("creativeatmosphere.temperature.mob.warm", info.warm()).withStyle(ChatFormatting.GRAY));
		if (info.cool() > 0) out.add(Component.translatable("creativeatmosphere.temperature.mob.cool", info.cool()).withStyle(ChatFormatting.GRAY));
		if (Math.abs(info.shift()) >= 0.05) {
			out.add(Component.translatable("creativeatmosphere.temperature.mob.acclimation", TempScale.formatDelta(info.shift(), unit, p))
					.withStyle(ChatFormatting.GRAY));
		}
		return out;
	}

	/** The villager of Minecraft Comes Alive's interact screen, by its field; null on any other screen. */
	@Nullable
	private static Entity villager(Screen screen) {
		Class<?> type = screen.getClass();
		if (!type.getSimpleName().equals(SCREEN) || !type.getName().contains(MCA)) return null;
		try {
			if (looked != type) {
				looked = type;
				villager = type.getDeclaredField("villager");
				villager.setAccessible(true);
			}
			return villager != null && villager.get(screen) instanceof Entity e ? e : null;
		} catch (ReflectiveOperationException changed) {
			villager = null;
			return null;
		}
	}
}
