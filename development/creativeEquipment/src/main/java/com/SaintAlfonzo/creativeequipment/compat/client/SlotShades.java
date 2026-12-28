// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat.client;

import com.SaintAlfonzo.creativeequipment.compat.ShadedCurioSlot;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

/** Draws the empty icon of every {@link ShadedCurioSlot} in a menu: its item sprite, darkened and half transparent. */
public final class SlotShades {

	private SlotShades() {
	}

	private static final float SHADE = 0.3F;
	private static final float ALPHA = 0.65F;

	/** In the screen's background, after the slot frames; {@code left} and {@code top} are the screen's position. */
	public static void draw(PoseStack pose, Iterable<Slot> slots, int left, int top) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(SHADE, SHADE, SHADE, ALPHA);
		RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
		for (Slot slot : slots) {
			if (!(slot instanceof ShadedCurioSlot shaded) || slot.hasItem()) continue;
			TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(shaded.sprite());
			GuiComponent.blit(pose, left + slot.x, top + slot.y, 0, 16, 16, sprite);
		}
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.disableBlend();
	}
}
