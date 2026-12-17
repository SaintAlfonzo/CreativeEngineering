// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import com.SaintAlfonzo.creativeengineering.donor.Create6Looks;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiComponent;

/** The map's small sprites, on Create 6's widget sheet from the donor jar (Create 6 AllGuiTextures). */
enum TrainMapSprite {
	SIGNAL(81, 156, 5, 10),
	STATION(49, 156, 5, 5),
	STATION_DIAGONAL(56, 156, 5, 5),
	STATION_HOVERED(63, 156, 7, 7),
	STATION_DIAGONAL_HOVERED(72, 156, 7, 7),
	BUTTON(219, 4, 33, 14),
	BUTTON_ON(219, 19, 12, 7),
	BUTTON_OFF(219, 27, 12, 7);

	private static final int SHEET_SIZE = 256;

	private final int u;
	private final int v;
	final int width;
	final int height;

	TrainMapSprite(int u, int v, int width, int height) {
		this.u = u;
		this.v = v;
		this.width = width;
		this.height = height;
	}

	void draw(PoseStack pose, int x, int y) {
		RenderSystem.setShaderTexture(0, Create6Looks.WIDGETS);
		GuiComponent.blit(pose, x, y, u, v, width, height, SHEET_SIZE, SHEET_SIZE);
	}
}
