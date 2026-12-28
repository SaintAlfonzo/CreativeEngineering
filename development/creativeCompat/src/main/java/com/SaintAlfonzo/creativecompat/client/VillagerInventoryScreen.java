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
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

/**
 * The MCA villager inventory ({@link VillagerInventoryMenu}, mob-and-block-tweaks #11), drawn from the chest texture:
 * name, armor and clothing rows with the villager beside them, the armor setting button, the temperature level,
 * storage, and the player's inventory. An empty clothes slot shows the worn armor piece of that slot dimmed
 * ({@link #standIns}, R109).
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
	/** The level label one row under the clothes label, the armor button under it. */
	private static final int LEVEL_Y = CLOTHES_LABEL_Y + 18;
	private static final int BUTTON_Y = LEVEL_Y + 11, BUTTON_W = 110, BUTTON_H = 20;
	/** The armor button's label is drawn at this scale, centered. */
	private static final float BUTTON_TEXT_SCALE = 0.75f;
	/** Where the slots of the inventory's armor column sit in inventory.png (18 px square, as in InventoryMenu). */
	private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
	private static final int INV_SLOT_U = 7, INV_SLOT_V = 7;
	/** The villager's box, centered in the room right of the worn slots, from their top to the armor button's bottom. */
	private static final int BOX_W = 36, BOX_H = 60;
	private static final int BOX_LEFT = (VillagerInventoryMenu.WORN_X - 1 + 4 * 18 + 2 + RIGHT_X - BOX_W) / 2, BOX_RIGHT = BOX_LEFT + BOX_W;
	private static final int BOX_TOP = (VillagerInventoryMenu.ARMOR_Y - 2 + BUTTON_Y + BUTTON_H - BOX_H) / 2, BOX_BOTTOM = BOX_TOP + BOX_H;
	/** The box's outline: the gold of the frames in the Engineers GUIs' inventory.png. */
	private static final int BOX_BORDER = 0xFFB5873E;
	/** Temperature levels (the menu's data) the picture shows: shivering up to COLD, sweat from WARM. */
	private static final int FREEZING = 1, COLD = 2, WARM = 5, BURNING = 7;
	private static final ResourceLocation FROST = new ResourceLocation("textures/misc/powder_snow_outline.png");
	private static final ResourceLocation DROPLET = new ResourceLocation("textures/particle/drip_fall.png");
	/** Where on the body the sweat droplets start, px from the box's middle. */
	private static final int[] DROPLET_X = {-5, 3, -1, 5};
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
		armorButton = addRenderableWidget(new SmallTextButton(leftPos + LABEL_X, topPos + BUTTON_Y, BUTTON_W, BUTTON_H, armorText(),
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

	/** The item's tooltip as usual; on an empty worn slot or on a row's label, what that row does. */
	@Override
	protected void renderTooltip(PoseStack pose, int mouseX, int mouseY) {
		super.renderTooltip(pose, mouseX, mouseY);
		if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) {
			int i = hoveredSlot.index;
			if (i >= VillagerInventoryMenu.ARMOR && i < VillagerInventoryMenu.CLOTHES) rowTooltip(pose, true, mouseX, mouseY);
			else if (i >= VillagerInventoryMenu.CLOTHES && i < VillagerInventoryMenu.PLAYER) rowTooltip(pose, false, mouseX, mouseY);
		} else if (hoveredSlot == null && menu.getCarried().isEmpty()) {
			if (onLabel(mouseX, mouseY, ARMOR_LABEL_Y)) rowTooltip(pose, true, mouseX, mouseY);
			else if (onLabel(mouseX, mouseY, CLOTHES_LABEL_Y)) rowTooltip(pose, false, mouseX, mouseY);
		}
	}

	private void rowTooltip(PoseStack pose, boolean armor, int mouseX, int mouseY) {
		Component text = Component.translatable(armor ? "creativecompat.villager_inventory.armor_row_tip"
				: "creativecompat.villager_inventory.clothes_row_tip");
		renderTooltip(pose, font.split(text, 190), mouseX, mouseY);
	}

	/** The pointer is on a row's label (the plaque's area: the text with 2 px left, 1 px right and 3 px above and below). */
	private boolean onLabel(int mouseX, int mouseY, int labelY) {
		int w = Math.min(LABEL_MAX, Math.max(font.width(armorLabel()), font.width(clothesLabel())));
		int lx = mouseX - leftPos, ly = mouseY - topPos;
		return lx >= LABEL_X - 2 && lx < LABEL_X + w + 1 && ly >= labelY - 3 && ly < labelY + 11;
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
		wornSlots(pose, x, y);
		standIns(pose, x, y);
		fill(pose, x + BOX_LEFT, y + BOX_TOP, x + BOX_RIGHT, y + BOX_BOTTOM, BOX_BORDER);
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
			int level = menu.temperature();
			float ticks = minecraft.level == null ? 0 : minecraft.level.getGameTime() % 24000 + partialTick;
			int scale = 26, cx = x + (BOX_LEFT + BOX_RIGHT) / 2, feet = y + BOX_BOTTOM - 4;
			// a step of one pixel, twice as often when freezing
			if (level >= FREEZING && level <= COLD) cx += (int) (ticks / level) % 2;
			InventoryScreen.renderEntityInInventory(cx, feet, scale, cx - mouseX, feet - scale * 3 / 2 - mouseY, villager);
			temperatureMarks(pose, x, y, level, ticks);
		}
	}

	/**
	 * What the villager's temperature does to it, over its picture: vanilla's frost rim when freezing, flames at its feet
	 * when burning, sweat droplets running down from warm on.
	 */
	private void temperatureMarks(PoseStack pose, int x, int y, int level, float ticks) {
		if (level != FREEZING && level < WARM) return;
		int left = x + BOX_LEFT + 1, top = y + BOX_TOP + 1, w = BOX_W - 2, h = BOX_H - 2;
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		// the picture was drawn far in front of the screen
		RenderSystem.disableDepthTest();
		if (level == FREEZING) {
			RenderSystem.setShaderTexture(0, FROST);
			blit(pose, left, top, w, h, 0, 0, 256, 256, 256, 256);
		} else {
			RenderSystem.setShaderTexture(0, DROPLET);
			int drops = level - WARM + 2, bodyTop = y + BOX_BOTTOM - 4 - 46;
			for (int i = 0; i < drops; i++) {
				float way = (ticks / 40 + i / (float) drops) % 1;
				blit(pose, x + (BOX_LEFT + BOX_RIGHT) / 2 + DROPLET_X[i] - 2, bodyTop + (int) (way * 30), 4, 4, 0, 0, 8, 8, 8, 8);
			}
			if (level == BURNING) {
				TextureAtlasSprite fire = ModelBakery.FIRE_1.sprite();
				RenderSystem.setShaderTexture(0, fire.atlas().location());
				blit(pose, left + (w - 28) / 2, top + h - 28, 0, 28, 28, fire);
			}
		}
		RenderSystem.enableDepthTest();
		RenderSystem.disableBlend();
		RenderSystem.setShaderTexture(0, CHEST);
	}

	/**
	 * The worn slots look like the armor slots of the player inventory (InventoryMenu draws no frame of its own: they are
	 * part of inventory.png): each slot is the 18 px square at (7, 7) of that texture, so a GUI pack's own armor slot
	 * (the Engineers GUIs' gray tile with its gold frame) is used as it is. The texture's pixel column and row just left
	 * of and above the first slot close the frame on those two sides; the other two sides stay out because vanilla's
	 * next slot and player box start right there. The empty-slot icons come from the slots ({@code Slot#getNoItemIcon},
	 * as in the inventory).
	 */
	private void wornSlots(PoseStack pose, int x, int y) {
		RenderSystem.setShaderTexture(0, INVENTORY);
		int left = x + VillagerInventoryMenu.WORN_X - 1, top = y + VillagerInventoryMenu.ARMOR_Y - 1;
		int clothes = y + VillagerInventoryMenu.CLOTHES_Y - 1;
		for (int i = 0; i < 4; i++) {
			blit(pose, left + i * 18, top, INV_SLOT_U, INV_SLOT_V, 18, 18);
			blit(pose, left + i * 18, clothes, INV_SLOT_U, INV_SLOT_V, 18, 18);
			blit(pose, left + i * 18, top - 1, INV_SLOT_U, INV_SLOT_V - 1, 18, 1);
		}
		blit(pose, left - 1, top, INV_SLOT_U - 1, INV_SLOT_V, 1, 18);
		blit(pose, left - 1, clothes, INV_SLOT_U - 1, INV_SLOT_V, 1, 18);
		blit(pose, left - 1, top - 1, INV_SLOT_U - 1, INV_SLOT_V - 1, 1, 1);
		RenderSystem.setShaderTexture(0, CHEST);
	}

	/**
	 * An empty clothes slot shows the armor piece worn in that slot, dimmed: it stands in for the clothing (R109). Drawn
	 * as the recipe book draws its ghost items (the item, then a light wash over its own pixels only), under the slot
	 * layer, so the slot stays empty: hovering, shift-click and placing an item work as on any empty slot.
	 */
	private void standIns(PoseStack pose, int x, int y) {
		for (int i = 0; i < 4; i++) {
			ItemStack piece = menu.standIn(i);
			if (piece.isEmpty()) continue;
			int sx = x + VillagerInventoryMenu.WORN_X + i * 18, sy = y + VillagerInventoryMenu.CLOTHES_Y;
			itemRenderer.renderAndDecorateFakeItem(piece, sx, sy);
			RenderSystem.depthFunc(GL11.GL_GREATER);
			fill(pose, sx, sy, sx + 16, sy + 16, 0x30FFFFFF);
			RenderSystem.depthFunc(GL11.GL_LEQUAL);
		}
	}

	private void plaqueFor(PoseStack pose, Plaque plaque, int textX, int textY, int textW) {
		TitlePlaques.draw(pose, leftPos, topPos, CHEST, TitlePlaqueLayout.copyFor(plaque, SRC_TITLE_Y, textX, textY, textW));
		RenderSystem.setShaderTexture(0, CHEST);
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

	/**
	 * The armor setting button: the vanilla button, with its label drawn at {@link #BUTTON_TEXT_SCALE} (smaller still
	 * when a translation is wider than the button), centered.
	 */
	private final class SmallTextButton extends Button {

		SmallTextButton(int x, int y, int width, int height, Component message, OnPress onPress, OnTooltip onTooltip) {
			super(x, y, width, height, message, onPress, onTooltip);
		}

		@Override
		public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTick) {
			Component text = getMessage();
			setMessage(Component.empty());
			try {
				super.renderButton(pose, mouseX, mouseY, partialTick);
			} finally {
				setMessage(text);
			}
			float scale = Math.min(BUTTON_TEXT_SCALE, (width - 6) / (float) Math.max(1, font.width(text)));
			int color = (active ? 0xFFFFFF : 0xA0A0A0) | Mth.ceil(alpha * 255.0f) << 24;
			pose.pushPose();
			pose.translate(x + width / 2f, y + (height - 8 * scale) / 2f, 0);
			pose.scale(scale, scale, 1);
			font.drawShadow(pose, text, -font.width(text) / 2f, 0, color);
			pose.popPose();
		}
	}
}
