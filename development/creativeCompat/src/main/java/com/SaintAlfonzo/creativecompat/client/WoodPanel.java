// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Screen panels of any size in the Engineer's GUI style (creative-compat-publish #44, interface #40): the wood panel with
 * its 4 px border, and the gold-framed slot of the Engineer's armor column. Used by the Curios screen (Creative Equipment
 * mixin/CuriosScreenColumnsMixin) and the Attributes screen (mixin/L2TextScreenPanelMixin). The sheet is pack art:
 * kubejs/assets/creativecompat/textures/gui/wood_panel.png, built by textureswapper/packart/engineers_gui/build_wood_panel.py.
 */
public final class WoodPanel {

	private WoodPanel() {
	}

	private static final ResourceLocation SHEET = new ResourceLocation("creativecompat", "textures/gui/wood_panel.png");
	private static final int SHEET_SIZE = 128;
	/** The wood piece at 0,0: its size, border and the tile its edges and middle repeat. */
	private static final int WOOD = 64;
	private static final int BORDER = 4;
	private static final int TILE = 16;
	/** The slot column at 64,0: a 2 px gold frame around 16 px, dividers shared. */
	private static final int SLOT_U = 64;
	public static final int SLOT_FRAME = 2;
	public static final int SLOT_SIZE = 16 + 2 * SLOT_FRAME;

	/** Text color that reads on the wood. */
	public static final int TEXT_COLOR = 0xF0E0C0;

	/** A panel; at least 8 px each way. */
	public static void draw(PoseStack pose, int x, int y, int w, int h) {
		begin();
		int right = x + w - BORDER;
		int bottom = y + h - BORDER;
		int far = WOOD - BORDER;
		tiles(pose, x + BORDER, y + BORDER, w - 2 * BORDER, h - 2 * BORDER, TILE, TILE, TILE, TILE);
		tiles(pose, x + BORDER, y, w - 2 * BORDER, BORDER, TILE, 0, TILE, BORDER);
		tiles(pose, x + BORDER, bottom, w - 2 * BORDER, BORDER, TILE, far, TILE, BORDER);
		tiles(pose, x, y + BORDER, BORDER, h - 2 * BORDER, 0, TILE, BORDER, TILE);
		tiles(pose, right, y + BORDER, BORDER, h - 2 * BORDER, far, TILE, BORDER, TILE);
		blit(pose, x, y, 0, 0, BORDER, BORDER);
		blit(pose, right, y, far, 0, BORDER, BORDER);
		blit(pose, x, bottom, 0, far, BORDER, BORDER);
		blit(pose, right, bottom, far, far, BORDER, BORDER);
	}

	/** The frame of a slot whose item is drawn at x, y. Frames of slots 18 px apart share their divider. */
	public static void slot(PoseStack pose, int x, int y) {
		begin();
		blit(pose, x - SLOT_FRAME, y - SLOT_FRAME, SLOT_U, 0, SLOT_SIZE, SLOT_SIZE);
	}

	private static void begin() {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, SHEET);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
	}

	private static void tiles(PoseStack pose, int x, int y, int w, int h, int u, int v, int tileW, int tileH) {
		for (int dy = 0; dy < h; dy += tileH) {
			for (int dx = 0; dx < w; dx += tileW) {
				blit(pose, x + dx, y + dy, u, v, Math.min(tileW, w - dx), Math.min(tileH, h - dy));
			}
		}
	}

	private static void blit(PoseStack pose, int x, int y, int u, int v, int w, int h) {
		GuiComponent.blit(pose, x, y, u, v, w, h, SHEET_SIZE, SHEET_SIZE);
	}
}
