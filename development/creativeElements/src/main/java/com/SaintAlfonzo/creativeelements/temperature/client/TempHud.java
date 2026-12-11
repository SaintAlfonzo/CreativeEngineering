// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature.client;

import java.util.ArrayList;
import java.util.List;

import com.SaintAlfonzo.creativeelements.temperature.LevelEffect;
import com.SaintAlfonzo.creativeelements.temperature.TempClientConfig;
import com.SaintAlfonzo.creativeelements.temperature.TempClientState;
import com.SaintAlfonzo.creativeelements.temperature.TempEffects;
import com.SaintAlfonzo.creativeelements.temperature.TempParams;
import com.SaintAlfonzo.creativeelements.temperature.TempScale;
import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;
import com.SaintAlfonzo.creativeelements.temperature.WorldTemperature;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
 * Art (EX-3, row temperature #26 skipped): interim icons from existing textures, drawn by code: the vanilla HUD
 * effect frame, the level effect's own icon (Cold Sweat's Ice Resistance snowflake or vanilla's Fire Resistance
 * flame, copied) sized by how far from comfortable the level is, vanilla's frozen heart as the freezing badge, and
 * vanilla's sun for comfortable. The globe is Supplementaries' globe item (a compass without it).
 */
public final class TempHud {

	private TempHud() {}

	private static final ResourceLocation FRAME = new ResourceLocation("textures/gui/container/inventory.png");
	private static final ResourceLocation SUN = new ResourceLocation("textures/environment/sun.png");
	/** The art is drawn at 24 px (the vanilla effect frame) and scaled to ICON on screen. */
	private static final int SIZE = 24, ICON = 16, GAP = 1;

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
		lines.add(Component.translatable("creativeelements.temperature.title"));
		lines.add(line("creativeelements.temperature.body", TempClientState.bodyLevel(), TempClientState.body, exact, unit));
		lines.add(line("creativeelements.temperature.world", TempClientState.worldLevel(), TempClientState.world, exact, unit));
		// what affects the temperature now (row temperature #53, CS-106): the level effect is not in the vanilla lists
		Component causes = causes();
		if (causes != null) lines.add(Component.translatable("creativeelements.temperature.causes", causes).withStyle(ChatFormatting.GRAY));
		if (exact) {
			TempParams p = WorldTemperature.params();
			// clothing, insulation and the Hearth (row temperature #8): what the body drifts to, when it differs
			double moved = TempClientState.target - TempClientState.world;
			if (Math.abs(moved) >= 0.5) {
				lines.add(Component.translatable("creativeelements.temperature.clothing",
						TempScale.formatDelta(moved, unit, p)).withStyle(ChatFormatting.GRAY));
			}
			// acclimation (CS-59): the level edges moved toward where the player lives
			double shift = TempClientState.shift;
			if (Math.abs(shift) >= 0.05) {
				lines.add(Component.translatable(shift > 0 ? "creativeelements.temperature.acclimation.heat"
						: "creativeelements.temperature.acclimation.cold", TempScale.formatDelta(shift, unit, p))
						.withStyle(ChatFormatting.GRAY));
			} else {
				lines.add(Component.translatable("creativeelements.temperature.acclimation.none").withStyle(ChatFormatting.GRAY));
			}
			lines.add(Component.translatable("creativeelements.temperature.drift",
					Math.round(TempClientState.factor * 100)).withStyle(ChatFormatting.GRAY));
			lines.add(Component.translatable("creativeelements.temperature.acclimation.hint").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			lines.add(Component.translatable("creativeelements.temperature.thermometer_hint").withStyle(ChatFormatting.DARK_GRAY));
		}
		if (TempClientState.graceTicks > 0) {
			lines.add(Component.translatable("creativeelements.temperature.grace_left",
					Math.max(1, (TempClientState.graceTicks + 1199) / 1200)).withStyle(ChatFormatting.GREEN));
		}
		return lines;
	}

	private static final ResourceLocation[] CAUSE_EFFECTS = {
			new ResourceLocation("creativeelements", "warmed"), new ResourceLocation("creativeelements", "chilled"),
			new ResourceLocation("creativeelements", "spicy"), new ResourceLocation("cold_sweat", "warmth"),
			new ResourceLocation("cold_sweat", "frigidness")};

	/** The things moving the local player's temperature: armor, insulation, food and Hearth effects, acclimation. */
	@javax.annotation.Nullable
	static Component causes() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return null;
		List<Component> parts = new ArrayList<>();
		boolean armor = false, insulated = false;
		for (ItemStack stack : mc.player.getArmorSlots()) {
			com.SaintAlfonzo.creativeelements.temperature.ClothingRules.Family f =
					com.SaintAlfonzo.creativeelements.temperature.Clothing.familyOf(stack);
			if (f.worn() && f != com.SaintAlfonzo.creativeelements.temperature.ClothingRules.Family.PLAIN && !f.noEffect()) armor = true;
			if (com.SaintAlfonzo.creativeelements.temperature.sewing.Sewing.insulation(stack) != null) insulated = true;
		}
		if (armor) parts.add(Component.translatable("creativeelements.temperature.cause.armor"));
		if (insulated) parts.add(Component.translatable("creativeelements.temperature.cause.insulation"));
		for (ResourceLocation id : CAUSE_EFFECTS) {
			net.minecraft.world.effect.MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
			if (effect != null && mc.player.hasEffect(effect)) parts.add(effect.getDisplayName());
		}
		if (Math.abs(TempClientState.target - TempClientState.world) >= 0.5 && !armor && !insulated) {
			parts.add(Component.translatable("creativeelements.temperature.cause.sources"));
		}
		if (Math.abs(TempClientState.shift) >= 0.05) parts.add(Component.translatable("creativeelements.temperature.cause.acclimation"));
		if (parts.isEmpty()) return null;
		MutableComponent out = Component.empty();
		for (int i = 0; i < parts.size(); i++) {
			if (i > 0) out.append(", ");
			out.append(parts.get(i));
		}
		return out;
	}

	private static Component line(String key, Level level, double value, boolean exact, TempScale.Unit unit) {
		MutableComponent name = levelName(level);
		if (exact) name = name.append(" (" + TempScale.format(value, unit, WorldTemperature.params()) + ")");
		return Component.translatable(key, name);
	}

	public static MutableComponent levelName(Level level) {
		ChatFormatting color = switch (level) {
			case FREEZING -> ChatFormatting.AQUA;
			case COLD, CHILLY -> ChatFormatting.BLUE;
			case COMFORTABLE -> ChatFormatting.GREEN;
			case WARM -> ChatFormatting.YELLOW;
			case HOT -> ChatFormatting.GOLD;
			case BURNING -> ChatFormatting.RED;
		};
		return Component.translatable("creativeelements.temperature.level." + level.id()).withStyle(color);
	}

	// ── drawing ──

	static void draw(PoseStack pose, int x, int y, Icon icon) {
		RenderSystem.enableBlend();
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, FRAME);
		GuiComponent.blit(pose, x, y, 141, 166, SIZE, SIZE, 256, 256);
		Level level = icon.level();
		if (level == Level.COMFORTABLE) {
			RenderSystem.setShaderTexture(0, SUN);
			// the sun's disc is the middle 16 px of its 32 px texture
			GuiComponent.blit(pose, x + 4, y + 4, 16, 16, 8, 8, 16, 16, 32, 32);
		} else {
			LevelEffect effect = TempEffects.effect(level);
			if (effect != null) {
				TextureAtlasSprite sprite = Minecraft.getInstance().getMobEffectTextures().get(effect);
				int s = 6 + 4 * Math.abs(level.steps()); // 10, 14, 18 px: further from comfortable, bigger
				RenderSystem.setShaderTexture(0, sprite.atlas().location());
				GuiComponent.blit(pose, x + (SIZE - s) / 2, y + (SIZE - s) / 2, 0, s, s, sprite);
			}
			if (level == Level.FREEZING) {
				// vanilla frozen heart (gui/icons.png, Gui.HeartType FROZEN full) as the badge, top left
				RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
				GuiComponent.blit(pose, x + 1, y + 1, 178, 0, 9, 9, 256, 256);
			}
		}
		switch (icon.mark()) {
			case HEAD -> drawHead(pose, x + SIZE - 8, y + SIZE - 8, 10);
			case GLOBE -> drawGlobe(pose, x + SIZE - 9, y + SIZE - 9);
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

	private static ItemStack globe;

	private static void drawGlobe(PoseStack pose, int x, int y) {
		if (globe == null) {
			Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("supplementaries", "globe"));
			globe = new ItemStack(item == null || item == Items.AIR ? Items.COMPASS : item);
		}
		PoseStack mv = RenderSystem.getModelViewStack();
		mv.pushPose();
		mv.mulPoseMatrix(pose.last().pose()); // the icon's scale and place
		mv.translate(x, y, 0);
		mv.scale(0.75f, 0.75f, 1f);
		RenderSystem.applyModelViewMatrix();
		Minecraft.getInstance().getItemRenderer().renderGuiItem(globe, 0, 0);
		mv.popPose();
		RenderSystem.applyModelViewMatrix();
	}
}
