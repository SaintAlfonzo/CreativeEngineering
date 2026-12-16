// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import java.util.ArrayList;
import java.util.List;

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
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The temperature icon (plan_cold_sweat.md 2.6 HUD; row temperature #7; placed by 11.1, row temperature #68): 16 px,
 * the body icon centered in the gap between the hearts and the food bar, the surroundings icon one icon row above it
 * when the two differ. The pair is fixed to the hotbar, so more heart rows push the armor and air rows up but never
 * part the icons. No number on them (the Thermometer widget, {@link TempGauge}, and the hover give numbers). Shown whenever body or
 * surroundings are not comfortable: one blank icon when both are in the same level; when they differ, one icon each,
 * the body's with the player's head (face and hat layer drawn from the loaded skin; Steve's when it is not loaded) and
 * the surroundings' with a globe; a comfortable side then shows the comfortable icon. Nothing when both are
 * comfortable. In the inventory the icons are drawn again over the screen, and hovering them lists the levels; with a
 * Thermometer carried or worn, the exact numbers (in the player's display unit), what clothing and heat sources move
 * the surroundings to, the acclimation shift (CS-59) and the body's drift speed.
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
		if (body == Level.COMFORTABLE && world == Level.COMFORTABLE) return out;
		if (body == world) {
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
		drawAll(pose, width, height);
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
		if (mc.player == null || !TempClientConfig.HUD.get()) return;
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

	static List<Component> tooltip() {
		List<Component> lines = new ArrayList<>();
		boolean exact = TempClientState.thermometer;
		TempScale.Unit unit = TempClientConfig.UNIT.get();
		lines.add(Component.translatable("creativeatmosphere.temperature.title"));
		lines.add(line("creativeatmosphere.temperature.body", TempClientState.bodyLevel(), TempClientState.body, exact, unit));
		lines.add(line("creativeatmosphere.temperature.world", TempClientState.worldLevel(), TempClientState.world, exact, unit));
		// what affects the temperature now (row temperature #53, CS-106): the level effect is not in the vanilla lists
		Component causes = causes();
		if (causes != null) lines.add(Component.translatable("creativeatmosphere.temperature.causes", causes).withStyle(ChatFormatting.GRAY));
		if (exact) {
			TempParams p = WorldTemperature.params();
			// clothing, insulation and the Hearth (row temperature #8): what the body drifts to, when it differs
			double moved = TempClientState.target - TempClientState.world;
			if (Math.abs(moved) >= 0.5) {
				lines.add(Component.translatable("creativeatmosphere.temperature.clothing",
						TempScale.formatDelta(moved, unit, p)).withStyle(ChatFormatting.GRAY));
			}
			// acclimation (CS-59): the level edges moved toward where the player lives
			double shift = TempClientState.shift;
			if (Math.abs(shift) >= 0.05) {
				lines.add(Component.translatable(shift > 0 ? "creativeatmosphere.temperature.acclimation.heat"
						: "creativeatmosphere.temperature.acclimation.cold", TempScale.formatDelta(shift, unit, p))
						.withStyle(ChatFormatting.GRAY));
			} else {
				lines.add(Component.translatable("creativeatmosphere.temperature.acclimation.none").withStyle(ChatFormatting.GRAY));
			}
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

	private static final ResourceLocation[] CAUSE_EFFECTS = {
			new ResourceLocation("creativeatmosphere", "warmed"), new ResourceLocation("creativeatmosphere", "chilled"),
			new ResourceLocation("creativeatmosphere", "spicy")}; // Warmth and Frigidness are Warmed and Chilled II (row temperature #102)

	/** The things moving the local player's temperature: armor, insulation, food and Hearth effects, acclimation. */
	@javax.annotation.Nullable
	static Component causes() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return null;
		List<Component> parts = new ArrayList<>();
		boolean armor = false, insulated = false;
		for (ItemStack stack : mc.player.getArmorSlots()) {
			com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family f =
					com.SaintAlfonzo.creativeatmosphere.temperature.Clothing.familyOf(stack);
			if (f.worn() && f != com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family.PLAIN && !f.noEffect()) armor = true;
			if (com.SaintAlfonzo.creativeatmosphere.temperature.sewing.Sewing.insulation(stack) != null) insulated = true;
		}
		if (armor) parts.add(Component.translatable("creativeatmosphere.temperature.cause.armor"));
		if (insulated) parts.add(Component.translatable("creativeatmosphere.temperature.cause.insulation"));
		// wetness and sticky fluids when they act (CS-137, row temperature #53); detail stays in the Thermometer
		if (com.SaintAlfonzo.creativeatmosphere.temperature.CueRules.wet(TempClientState.CUES.getOrDefault(mc.player.getId(), 0)) > 0) {
			parts.add(Component.translatable("creativeatmosphere.temperature.cause.wet"));
		}
		// sticky (CS-164): the Sticky effect outside the fluid (its slime warming); in the fluid its heat counts
		if (com.SaintAlfonzo.creativeatmosphere.temperature.Sticky.level(mc.player) > 0
				&& !com.SaintAlfonzo.creativeatmosphere.temperature.Sticky.inFluid(mc.player)) {
			parts.add(Component.translatable("creativeatmosphere.temperature.cause.sticky"));
		}
		for (ResourceLocation id : CAUSE_EFFECTS) {
			net.minecraft.world.effect.MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
			if (effect != null && mc.player.hasEffect(effect)) parts.add(effect.getDisplayName());
		}
		if (Math.abs(TempClientState.target - TempClientState.world) >= 0.5 && !armor && !insulated) {
			parts.add(Component.translatable("creativeatmosphere.temperature.cause.sources"));
		}
		if (Math.abs(TempClientState.shift) >= 0.05) parts.add(Component.translatable("creativeatmosphere.temperature.cause.acclimation"));
		if (parts.isEmpty()) return null;
		MutableComponent out = Component.empty();
		for (int i = 0; i < parts.size(); i++) {
			if (i > 0) out.append(", ");
			out.append(parts.get(i));
		}
		return out;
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
