package com.SaintAlfonzo.exposureextras.camerabag.client;

import com.SaintAlfonzo.exposureextras.camerabag.CameraBagMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Drawn from Minecraft's own chest picture: its top edge, its blank strip repeated over the bag's area and its player
 * inventory make a 176x166 panel; one of its slot frames is drawn per bag slot wherever the menu put it.
 */
public class CameraBagScreen extends AbstractContainerScreen<CameraBagMenu> {

    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    /** Rows of the chest picture: the top up to its first slots, the strip above the player's slots, those slots. */
    private static final int TOP_H = 17, BLANK_V = 125, BLANK_H = 14, INVENTORY_V = 139, INVENTORY_H = 83;
    /** A slot frame of the chest picture. */
    private static final int SLOT_U = 7, SLOT_V = 17, SLOT_SIZE = 18;

    public CameraBagScreen(CameraBagMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        renderTooltip(pose, mouseX, mouseY);
    }

    @Override
    protected void renderBg(PoseStack pose, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, CHEST);
        blit(pose, leftPos, topPos, 0, 0, imageWidth, TOP_H);
        int inventoryY = imageHeight - INVENTORY_H;
        for (int y = TOP_H; y < inventoryY; y += BLANK_H) {
            blit(pose, leftPos, topPos + y, 0, BLANK_V, imageWidth, Math.min(BLANK_H, inventoryY - y));
        }
        blit(pose, leftPos, topPos + inventoryY, 0, INVENTORY_V, imageWidth, INVENTORY_H);

        for (int index = 0; index < menu.bagSize(); index++) {
            Slot slot = menu.slots.get(index);
            blit(pose, leftPos + slot.x - 1, topPos + slot.y - 1, SLOT_U, SLOT_V, SLOT_SIZE, SLOT_SIZE);
        }
    }
}
