// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import java.util.ArrayList;
import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.temperature.Influences;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempParams;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempColors;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/**
 * The temperature icon (plan_cold_sweat.md 2.6 HUD; row temperature #7; placed by 11.1, row temperature #68): 16 px,
 * the body icon centered in the gap between the hearts and the food bar, the surroundings icon one icon row above it
 * when the two differ. The pair is fixed to the hotbar, so more heart rows push the armor and air rows up but never
 * part the icons. No number on them (the Thermometer widget, {@link TempGauge}, and the hover give numbers). Shown whenever body or
 * surroundings are not comfortable: one blank icon when both are in the same level; when they differ, one icon each,
 * the body's with the player's head (face and hat layer drawn from the loaded skin; Steve's when it is not loaded) and
 * the surroundings' with a globe; a comfortable side then shows the comfortable icon. Nothing when both are
 * comfortable, and in creative only with a Thermometer carried or worn (CA-4, row temperature #125). In the inventory
 * the icons are drawn again over the screen, and hovering them lists the levels and what moves them ({@link Influences});
 * with a Thermometer the exact numbers (in the player's display unit) and the body's drift speed too.
 *
 * Art (row temperature #26, plan 2.6 and 11.10): the owner-confirmed seven-level set of
 * feature_writeup/cold_sweat/final_preview.png, copied into {@code textures/gui/temperature/}: one 112 px icon per
 * level ({@code level_<id>.png}, the freezing and burning heart badges baked in), the globe mark (50 px) and the
 * player head (40 px, drawn from the loaded skin, Steve's until it loads), both at the bottom right pushed 8 px past
 * the icon corner, all on the 112 px grid and scaled to {@link #ICON} on screen.
 */
public final class TempHud {

	private TempHud() {}

	private static final ResourceLocation[] LEVEL_ICONS = new ResourceLocation[Level.values().length];
	static {
		for (Level l : Level.values()) {
			LEVEL_ICONS[l.ordinal()] = new ResourceLocation("creativeatmosphere", "textures/gui/temperature/level_" + l.id() + ".png");
		}
	}
	private static final ResourceLocation GLOBE = new ResourceLocation("creativeatmosphere", "textures/gui/temperature/mark_globe.png");
	/** The art is 112 px (the 28 px round frame at 4x) and scaled to ICON on screen; marks are 50 (globe) and 40 (head). */
	private static final int SIZE = 112, ICON = 16, GAP = 1, GLOBE_PX = 50, HEAD_PX = 40, MARK_PUSH = 8;

	enum Mark { NONE, HEAD, GLOBE }

	record Icon(Level level, Mark mark) {}

	public static void registerOverlay(RegisterGuiOverlaysEvent event) {
		event.registerAboveAll("temperature", TempHud::renderHud);
	}

	static List<Icon> icons() {
		List<Icon> out = new ArrayList<>(2);
		if (!TempClientState.known) return out;
		Level body = TempClientState.bodyLevel(), world = TempClientState.worldLevel();
		// the option, or the F3 screen: both at all times (row temperature #160)
		boolean both = TempClientConfig.BOTH_ICONS.get() || Minecraft.getInstance().options.renderDebug;
		if (!both && body == Level.COMFORTABLE && world == Level.COMFORTABLE) return out;
		if (!both && body == world) {
			out.add(new Icon(body, Mark.NONE));
		} else {
			out.add(new Icon(body, Mark.HEAD));
			out.add(new Icon(world, Mark.GLOBE));
		}
		return out;
	}

	/** Left x of the icons: centered in the 20 px gap between the hearts and the food bar, plus the player's offset. */
	static int x0(int width) {
		return width / 2 - ICON / 2 + TempClientConfig.HUD_X.get();
	}

	/** Top y of the body icon (index 0), centered on the hearts row; the surroundings icon (index 1) one icon row up. */
	static int y(int height, int index) {
		return height - 39 + 9 / 2 - ICON / 2 - index * (ICON + GAP) + TempClientConfig.HUD_Y.get();
	}

	private static void renderHud(ForgeGui gui, PoseStack pose, float partial, int width, int height) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.player == null || mc.player.isSpectator() || !TempClientConfig.HUD.get()) return;
		if (mc.screen instanceof EffectRenderingInventoryScreen) return; // drawn over the screen instead
		if (creativeOff(mc)) return;
		drawAll(pose, width, height);
	}

	/** Creative shows icons and gauge only with a Thermometer (CA-4, row temperature #125). */
	static boolean creativeOff(Minecraft mc) {
		return mc.player != null && mc.player.isCreative() && !TempClientState.thermometer;
	}

	private static List<Icon> drawAll(PoseStack pose, int width, int height) {
		List<Icon> icons = icons();
		int x = x0(width);
		for (int i = 0; i < icons.size(); i++) {
			pose.pushPose();
			pose.translate(x, y(height, i), 0);
			pose.scale(ICON / (float) SIZE, ICON / (float) SIZE, 1f);
			draw(pose, 0, 0, icons.get(i));
			pose.popPose();
		}
		return icons;
	}

	/** ScreenEvent.Render.Post: the icons over the inventory, and their hover text. */
	public static void onScreenRender(ScreenEvent.Render.Post event) {
		if (!(event.getScreen() instanceof EffectRenderingInventoryScreen<?> screen)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !TempClientConfig.HUD.get() || creativeOff(mc)) return;
		PoseStack pose = event.getPoseStack();
		pose.pushPose();
		pose.translate(0, 0, 300);
		List<Icon> icons = drawAll(pose, screen.width, screen.height);
		pose.popPose();
		if (icons.isEmpty()) return;
		int x = x0(screen.width), top = y(screen.height, icons.size() - 1), bottom = y(screen.height, 0) + ICON;
		int mx = event.getMouseX(), my = event.getMouseY();
		if (mx >= x && mx < x + ICON && my >= top && my < bottom) {
			screen.renderComponentTooltip(pose, tooltip(), mx, my);
		}
	}

	/**
	 * Surroundings on top and body below, as the icons stand (rows temperature #126, #135): under each the things that
	 * move it, with their numbers when a Thermometer is carried, and what the body's level does.
	 */
	static List<Component> tooltip() {
		List<Component> lines = new ArrayList<>();
		boolean exact = TempClientState.thermometer;
		TempScale.Unit unit = TempClientConfig.UNIT.get();
		TempParams p = WorldTemperature.params();
		Level body = TempClientState.bodyLevel();
		lines.add(Component.translatable("creativeatmosphere.temperature.title"));
		lines.add(line("creativeatmosphere.temperature.world", TempClientState.worldLevel(), TempClientState.world, exact, unit));
		influences(lines, true, exact, unit, p);
		if (body != TempClientState.worldLevel()) lines.add(Component.empty());
		lines.add(line("creativeatmosphere.temperature.body", body, TempClientState.body, exact, unit));
		influences(lines, false, exact, unit, p);
		if (body != Level.COMFORTABLE) {
			for (String part : new String[]{"bad", "good"}) {
				lines.add(Component.translatable("creativeatmosphere.temperature.does." + body.id() + "." + part)
						.withStyle(part.equals("bad") ? ChatFormatting.RED : ChatFormatting.BLUE));
			}
		}
		if (exact) {
			lines.add(Component.translatable("creativeatmosphere.temperature.drift",
					Math.round(TempClientState.factor * 100)).withStyle(ChatFormatting.GRAY));
			lines.add(Component.translatable("creativeatmosphere.temperature.acclimation.hint").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			lines.add(Component.translatable("creativeatmosphere.temperature.thermometer_hint").withStyle(ChatFormatting.DARK_GRAY));
		}
		if (TempClientState.graceTicks > 0) {
			lines.add(Component.translatable("creativeatmosphere.temperature.grace_left",
					Math.max(1, (TempClientState.graceTicks + 1199) / 1200)).withStyle(ChatFormatting.GREEN));
		}
		return lines;
	}

	/** The things that move the surroundings or the body: one line of names, or with a Thermometer one line each. */
	private static void influences(List<Component> lines, boolean world, boolean exact, TempScale.Unit unit, TempParams p) {
		float[] v = TempClientState.influences;
		MutableComponent names = null;
		for (Influences.Kind k : Influences.Kind.values()) {
			if (k.world() != world || !Influences.shown(v, k)) continue;
			Component name = Component.translatable(k.key());
			if (exact) {
				double step = v[k.ordinal()];
				String value = k.base() ? TempScale.format(step, unit, p) : TempScale.formatDelta(step, unit, p);
				lines.add(Component.translatable("creativeatmosphere.temperature.influence", name, value).withStyle(ChatFormatting.GRAY));
			} else {
				names = names == null ? Component.empty().append(name) : names.append(", ").append(name);
			}
		}
		if (names != null) lines.add(Component.translatable("creativeatmosphere.temperature.causes", names).withStyle(ChatFormatting.GRAY));
	}

	static Component line(String key, Level level, double value, boolean exact, TempScale.Unit unit) {
		MutableComponent name = levelName(level);
		if (exact) name = name.append(" (" + TempScale.format(value, unit, WorldTemperature.params()) + ")");
		return Component.translatable(key, name);
	}

	public static MutableComponent levelName(Level level) {
		return Component.translatable("creativeatmosphere.temperature.level." + level.id())
				.withStyle(s -> s.withColor(TempColors.rgb(level)));
	}

	// ── drawing ──

	/** One level icon, {@code size} pixels wide, at the pose's origin. */
	static void drawLevel(PoseStack pose, Level level, int size) {
		pose.pushPose();
		pose.scale(size / (float) SIZE, size / (float) SIZE, 1f);
		draw(pose, 0, 0, new Icon(level, Mark.NONE));
		pose.popPose();
	}

	static void draw(PoseStack pose, int x, int y, Icon icon) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, LEVEL_ICONS[icon.level().ordinal()]);
		GuiComponent.blit(pose, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE);
		switch (icon.mark()) {
			case HEAD -> drawHead(pose, x + SIZE - HEAD_PX + MARK_PUSH, y + SIZE - HEAD_PX + MARK_PUSH, HEAD_PX);
			case GLOBE -> {
				RenderSystem.setShaderTexture(0, GLOBE);
				int g = SIZE - GLOBE_PX + MARK_PUSH;
				GuiComponent.blit(pose, x + g, y + g, 0, 0, GLOBE_PX, GLOBE_PX, GLOBE_PX, GLOBE_PX);
			}
			default -> {}
		}
	}

	/** The player's face and hat layer from the loaded skin (no texture shipped; Steve's skin until it loads). */
	private static void drawHead(PoseStack pose, int x, int y, int size) {
		Minecraft mc = Minecraft.getInstance();
		AbstractClientPlayer player = mc.player;
		if (player == null) return;
		RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
		GuiComponent.blit(pose, x, y, size, size, 8, 8, 8, 8, 64, 64);
		GuiComponent.blit(pose, x, y, size, size, 40, 8, 8, 8, 64, 64);
	}
}
