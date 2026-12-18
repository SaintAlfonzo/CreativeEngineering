// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.client;

import com.SaintAlfonzo.creativepaths.net.PathsNet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The destination list at a sign (D115, until the travel map is approved): the signs of the same network the player
 * discovered, nearest first, with icon and distance, on Via Romana 2.2.3's parchment drawn at its own size. A click on
 * a row asks the server to travel there; the server checks everything again.
 */
public final class TravelListScreen extends Screen {

	/** The parchment texture and the part of it the rows may use. */
	private static final int TEX = 256, INNER_X = 26, INNER_W = 204, TITLE_Y = 42, ROWS_Y = 62, ROW_H = 20, ROWS = 7;
	private static final int INK = 0x3B2A17, FADED = 0x7A6650, HOVER = 0x30FFFFFF;

	private final PathsNet.OpenList list;
	private int left, top, scroll;

	public TravelListScreen(PathsNet.OpenList list) {
		super(Component.translatable("screen.creativepaths.travel_list"));
		this.list = list;
	}

	@Override
	protected void init() {
		left = (width - TEX) / 2;
		top = (height - TEX) / 2;
	}

	private List<PathsNet.Entry> entries() {
		return list.entries();
	}

	private int rowAt(double mouseX, double mouseY) {
		int x = left + INNER_X, y = top + ROWS_Y;
		if (mouseX < x || mouseX >= x + INNER_W || mouseY < y) return -1;
		int row = (int) ((mouseY - y) / ROW_H);
		if (row >= ROWS) return -1;
		int index = row + scroll;
		return index < entries().size() ? index : -1;
	}

	private static void blit(PoseStack pose, ResourceLocation tex, int x, int y, int w, int h, int texW, int texH) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, tex);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		GuiComponent.blit(pose, x, y, 0, 0, w, h, texW, texH);
	}

	static String distance(int meters) {
		return meters >= 1000 ? String.format(java.util.Locale.ROOT, "%.1f km", meters / 1000.0) : meters + " m";
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
		renderBackground(pose);
		blit(pose, DonorLooks.BACKGROUND, left, top, TEX, TEX, TEX, TEX);
		Component title = Component.translatable("screen.creativepaths.travel_list.from", list.fromName());
		font.draw(pose, title, left + (TEX - font.width(title)) / 2f, top + TITLE_Y, INK);
		List<PathsNet.Entry> entries = entries();
		if (entries.isEmpty()) {
			Component none = Component.translatable("screen.creativepaths.travel_list.none");
			font.draw(pose, none, left + (TEX - font.width(none)) / 2f, top + ROWS_Y + 30, FADED);
		}
		int hovered = rowAt(mouseX, mouseY);
		for (int row = 0; row < ROWS && row + scroll < entries.size(); row++) {
			PathsNet.Entry e = entries.get(row + scroll);
			int x = left + INNER_X, y = top + ROWS_Y + row * ROW_H;
			if (row + scroll == hovered) fill(pose, x, y, x + INNER_W, y + ROW_H - 2, HOVER);
			blit(pose, DonorLooks.marker(e.icon()), x + 2, y + 1, 16, 16, 16, 16);
			String dist = distance(e.distance());
			int distW = font.width(dist);
			String name = font.plainSubstrByWidth(e.name(), INNER_W - 30 - distW - 6);
			font.draw(pose, name, x + 22, y + 5, INK);
			font.draw(pose, dist, x + INNER_W - 4 - distW, y + 5, FADED);
		}
		if (entries.size() > ROWS) {
			String more = (scroll + 1) + "-" + Math.min(entries.size(), scroll + ROWS) + " / " + entries.size();
			font.draw(pose, more, left + (TEX - font.width(more)) / 2f, top + ROWS_Y + ROWS * ROW_H + 2, FADED);
		}
		super.render(pose, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int index = rowAt(mouseX, mouseY);
		if (button == 0 && index >= 0) {
			PathsNet.toServer(new PathsNet.TravelTo(list.from(), entries().get(index).pos()));
			onClose();
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		int max = Math.max(0, entries().size() - ROWS);
		scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(delta)));
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
