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
 * Drawn from Minecraft's own chest picture, so it follows resource packs: its top edge, its player inventory with the line
 * of the "Inventory" label, and plain panel between the two. One of its slot frames is drawn per bag slot wherever the
 * menu put it.
 */
public class CameraBagScreen extends AbstractContainerScreen<CameraBagMenu> {

    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    /** Rows of the chest picture: the top up to its first slots; the "Inventory" label with the player's slots. */
    private static final int TOP_H = 17, INVENTORY_V = 126, INVENTORY_H = 96;
    /**
     * Plain panel in the chest picture: the label's line, right of the label. Resource packs may draw a name plate behind
     * the label, so the left half of that line is no plain panel. EDGE is the panel's border at both sides.
     */
    private static final int PLAIN_U = 88, PLAIN_V = 126, PLAIN_W = 80, PLAIN_H = 12, EDGE = 7, EDGE_V = 17;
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
        int inventoryY = imageHeight - INVENTORY_H, right = imageWidth - EDGE;
        for (int y = TOP_H; y < inventoryY; y += PLAIN_H) {
            int h = Math.min(PLAIN_H, inventoryY - y);
            for (int x = EDGE; x < right; x += PLAIN_W) {
                blit(pose, leftPos + x, topPos + y, PLAIN_U, PLAIN_V, Math.min(PLAIN_W, right - x), h);
            }
        }
        blit(pose, leftPos, topPos + TOP_H, 0, EDGE_V, EDGE, inventoryY - TOP_H);
        blit(pose, leftPos + right, topPos + TOP_H, right, EDGE_V, EDGE, inventoryY - TOP_H);
        blit(pose, leftPos, topPos + inventoryY, 0, INVENTORY_V, imageWidth, INVENTORY_H);

        for (int index = 0; index < menu.bagSize(); index++) {
            Slot slot = menu.slots.get(index);
            blit(pose, leftPos + slot.x - 1, topPos + slot.y - 1, SLOT_U, SLOT_V, SLOT_SIZE, SLOT_SIZE);
        }
    }
}
