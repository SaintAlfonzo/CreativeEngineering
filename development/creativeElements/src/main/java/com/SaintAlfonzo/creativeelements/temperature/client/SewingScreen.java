// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature.client;

import com.SaintAlfonzo.creativeelements.temperature.sewing.SewingMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * The sewing table screen (row temperature #56): Cold Sweat's own sewing_gui background, read from its jar (no new
 * texture, owner 2026-12-08); slots and flow are {@link SewingMenu}.
 */
public class SewingScreen extends AbstractContainerScreen<SewingMenu> {

	private static final ResourceLocation BG = new ResourceLocation("cold_sweat", "textures/gui/screen/sewing_gui.png");

	public SewingScreen(SewingMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
	}

	@Override
	public void render(PoseStack pose, int mouseX, int mouseY, float partial) {
		renderBackground(pose);
		super.render(pose, mouseX, mouseY, partial);
		renderTooltip(pose, mouseX, mouseY);
	}

	@Override
	protected void renderBg(PoseStack pose, float partial, int mouseX, int mouseY) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, BG);
		blit(pose, leftPos, topPos, 0, 0, imageWidth, imageHeight);
	}
}
