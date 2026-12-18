// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.compat.guititle.TitlePlaqueLayout;
import com.SaintAlfonzo.creativecompat.compat.guititle.TitlePlaqueLayout.Plaque;
import com.SaintAlfonzo.creativecompat.compat.guititle.TitlePlaques;
import com.SaintAlfonzo.creativecompat.villagers.VillagerInventoryMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;

/**
 * The MCA villager inventory ({@link VillagerInventoryMenu}, mob-and-block-tweaks #11), drawn from the chest texture:
 * name, armor and clothing rows with the villager beside them, the armor setting button, the temperature level,
 * storage, and the player's inventory.
 *
 * <p>The worn area between the title band and storage has no counterpart in the chest texture, so it is filled from
 * regions that are plain in both vanilla and the pack's Engineers GUIs texture (which paints a title plaque at x 2..76,
 * rows 4..15): the band right of that plaque (rows 5..16, three whole planks) for the middle, and the frame columns
 * from inside the first slot row for the edges. A GUI pack's dark panels would swallow the labels, so each label gets
 * its own copy of the pack's title plaque ({@link TitlePlaqueLayout#copyFor}); vanilla has no plaque and gets none.
 * The headless preview {@code tools/villager_inventory_preview.py} composes the same blits.
 */
public class VillagerInventoryScreen extends AbstractContainerScreen<VillagerInventoryMenu> {

	private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
	/** Where the chest texture's title sits; a GUI pack's plaque is found on the row through it. */
	private static final int SRC_TITLE_Y = 6;
	/** The worn area between the title band and storage. */
	private static final int PANEL_TOP = 17, PANEL_BOTTOM = VillagerInventoryMenu.STORAGE_Y - 1;
	/** Worn-area fill: the band right of the title plaque, and the frame edges from inside the first slot row. */
	private static final int FILL_U = 78, FILL_V = 5, FILL_W = 91, FILL_H = 12, EDGE_V = 21, LEFT_W = 7, RIGHT_X = 169;
	private static final int LABEL_X = 8;
	/** Widest label (Font.width) that keeps its plaque (pad plus a 4px end-cap) clear of the worn slots. */
	private static final int LABEL_MAX = VillagerInventoryMenu.WORN_X - 2 - LABEL_X - 5;
	private static final int ARMOR_LABEL_Y = VillagerInventoryMenu.ARMOR_Y + 4, CLOTHES_LABEL_Y = VillagerInventoryMenu.CLOTHES_Y + 4;
	private static final int BUTTON_Y = VillagerInventoryMenu.CLOTHES_Y + 19, BUTTON_W = 110, BUTTON_H = 16;
	private static final int LEVEL_Y = BUTTON_Y + BUTTON_H + 4;
	/** The villager's box, right of the worn slots, framed like a slot. */
	private static final int BOX_LEFT = VillagerInventoryMenu.WORN_X - 1 + 4 * 18 + 2, BOX_RIGHT = RIGHT_X;
	private static final int BOX_TOP = PANEL_TOP, BOX_BOTTOM = PANEL_BOTTOM - 1;
	private static final int[] LEVEL_COLORS = {0x404040, 0x2060C0, 0x3070C0, 0x4080B0, 0x404040, 0xB07020, 0xC05010, 0xC02010};

	private Button armorButton;

	public VillagerInventoryScreen(VillagerInventoryMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = 176;
		this.imageHeight = VillagerInventoryMenu.PLAYER_Y + 82;
		this.inventoryLabelY = VillagerInventoryMenu.PLAYER_Y - 11;
	}

	@Override
	protected void init() {
		super.init();
		armorButton = addRenderableWidget(new Button(leftPos + LABEL_X, topPos + BUTTON_Y, BUTTON_W, BUTTON_H, armorText(),
				b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, VillagerInventoryMenu.SWITCH_ARMOR),
				(b, pose, x, y) -> renderTooltip(pose, Component.translatable("creativecompat.villager_inventory.armor_tip"), x, y)));
	}

	private Component armorText() {
		return Component.translatable(menu.armorAlways() ? "creativecompat.villager_inventory.armor_always"
				: "creativecompat.villager_inventory.armor_attacked");
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (armorButton != null) armorButton.setMessage(armorText());
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		renderBackground(pose);
		super.render(pose, mouseX, mouseY, partialTick);
		renderTooltip(pose, mouseX, mouseY);
	}

	private Component levelText() {
		int level = menu.temperature();
		return level >= 1 && level <= 7 ? Component.translatable("creativecompat.villager_inventory.temperature." + level) : null;
	}

	/** Widest title that stays inside the GUI with its plaque. */
	private int titleMax() {
		return imageWidth - 8 - LABEL_X - 5;
	}

	@Override
	protected void renderBg(PoseStack pose, float partialTick, int mouseX, int mouseY) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, CHEST);
		int x = leftPos, y = topPos;
		blit(pose, x, y, 0, 0, imageWidth, PANEL_TOP);
		for (int dy = PANEL_TOP; dy < PANEL_BOTTOM; dy += FILL_H) {
			int h = Math.min(FILL_H, PANEL_BOTTOM - dy);
			blit(pose, x, y + dy, 0, EDGE_V, LEFT_W, h);
			for (int dx = LEFT_W; dx < RIGHT_X; dx += FILL_W) blit(pose, x + dx, y + dy, FILL_U, FILL_V, Math.min(FILL_W, RIGHT_X - dx), h);
			blit(pose, x + RIGHT_X, y + dy, RIGHT_X, EDGE_V, imageWidth - RIGHT_X, h);
		}
		blit(pose, x, y + PANEL_BOTTOM, 0, 17, imageWidth, 54);
		blit(pose, x, y + PANEL_BOTTOM + 54, 0, 126, imageWidth, 96);
		for (int i = 0; i < 4; i++) {
			blit(pose, x + VillagerInventoryMenu.WORN_X + i * 18 - 1, y + VillagerInventoryMenu.ARMOR_Y - 1, 7, 17, 18, 18);
			blit(pose, x + VillagerInventoryMenu.WORN_X + i * 18 - 1, y + VillagerInventoryMenu.CLOTHES_Y - 1, 7, 17, 18, 18);
		}
		slotFrame(pose, x + BOX_LEFT, y + BOX_TOP, BOX_RIGHT - BOX_LEFT, BOX_BOTTOM - BOX_TOP);
		fill(pose, x + BOX_LEFT + 1, y + BOX_TOP + 1, x + BOX_RIGHT - 1, y + BOX_BOTTOM - 1, 0xFF000000);

		Plaque plaque = TitlePlaques.plaqueAt(CHEST, SRC_TITLE_Y + 3, LABEL_X);
		if (plaque != null) {
			int titleW = Math.min(font.width(title), titleMax());
			if (!TitlePlaqueLayout.fits(plaque, titleLabelX, titleW)) plaqueFor(pose, plaque, titleLabelX, titleLabelY, titleW);
			int labelW = Math.min(LABEL_MAX, Math.max(font.width(armorLabel()), font.width(clothesLabel())));
			plaqueFor(pose, plaque, LABEL_X, ARMOR_LABEL_Y, labelW);
			plaqueFor(pose, plaque, LABEL_X, CLOTHES_LABEL_Y, labelW);
			Component level = levelText();
			if (level != null) plaqueFor(pose, plaque, LABEL_X, LEVEL_Y, font.width(level));
		}

		LivingEntity villager = menu.villager();
		if (villager != null) {
			int scale = 26, cx = x + (BOX_LEFT + BOX_RIGHT) / 2, feet = y + BOX_BOTTOM - 4;
			InventoryScreen.renderEntityInInventory(cx, feet, scale, cx - mouseX, feet - scale * 3 / 2 - mouseY, villager);
		}
	}

	private void plaqueFor(PoseStack pose, Plaque plaque, int textX, int textY, int textW) {
		TitlePlaques.draw(pose, leftPos, topPos, CHEST, TitlePlaqueLayout.copyFor(plaque, SRC_TITLE_Y, textX, textY, textW));
		RenderSystem.setShaderTexture(0, CHEST);
	}

	/** A slot's frame stretched to a box: its 1px edges tiled, corners copied. Texture slot at (7, 17), 18 square. */
	private void slotFrame(PoseStack pose, int bx, int by, int w, int h) {
		for (int dx = 1; dx < w - 1; dx += 16) {
			int tw = Math.min(16, w - 1 - dx);
			blit(pose, bx + dx, by, 8, 17, tw, 1);
			blit(pose, bx + dx, by + h - 1, 8, 34, tw, 1);
		}
		for (int dy = 1; dy < h - 1; dy += 16) {
			int th = Math.min(16, h - 1 - dy);
			blit(pose, bx, by + dy, 7, 18, 1, th);
			blit(pose, bx + w - 1, by + dy, 24, 18, 1, th);
		}
		blit(pose, bx, by, 7, 17, 1, 1);
		blit(pose, bx + w - 1, by, 24, 17, 1, 1);
		blit(pose, bx, by + h - 1, 7, 34, 1, 1);
		blit(pose, bx + w - 1, by + h - 1, 24, 34, 1, 1);
	}

	private static Component armorLabel() {
		return Component.translatable("creativecompat.villager_inventory.armor");
	}

	private static Component clothesLabel() {
		return Component.translatable("creativecompat.villager_inventory.clothes");
	}

	@Override
	protected void renderLabels(PoseStack pose, int mouseX, int mouseY) {
		String name = title.getString();
		if (font.width(name) > titleMax()) name = font.plainSubstrByWidth(name, titleMax() - font.width("...")) + "...";
		font.draw(pose, name, titleLabelX, titleLabelY, 0x404040);
		font.draw(pose, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040);
		label(pose, armorLabel(), ARMOR_LABEL_Y, 0x404040);
		label(pose, clothesLabel(), CLOTHES_LABEL_Y, 0x404040);
		Component level = levelText();
		if (level != null) label(pose, level, LEVEL_Y, LEVEL_COLORS[menu.temperature()]);
	}

	/** A label at LABEL_X, shrunk when a translation is wider than the room left of the worn slots. */
	private void label(PoseStack pose, Component text, int ty, int color) {
		int w = font.width(text);
		if (w <= LABEL_MAX || ty == LEVEL_Y) {
			font.draw(pose, text, LABEL_X, ty, color);
			return;
		}
		float s = LABEL_MAX / (float) w;
		pose.pushPose();
		pose.translate(LABEL_X, ty + (1 - s) * 4, 0);
		pose.scale(s, s, 1);
		font.draw(pose, text, 0, 0, color);
		pose.popPose();
	}
}
