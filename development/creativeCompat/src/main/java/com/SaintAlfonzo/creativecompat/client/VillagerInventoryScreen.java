// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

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
 * The MCA villager inventory ({@link VillagerInventoryMenu}, mob-and-block-tweaks #11), drawn from the vanilla chest
 * texture: name and temperature level, armor and clothing rows with the villager beside them, the armor setting button,
 * storage, and the player's inventory.
 */
public class VillagerInventoryScreen extends AbstractContainerScreen<VillagerInventoryMenu> {

	private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
	/** The worn area between the title band and storage, and the villager's box in it. */
	private static final int PANEL_TOP = 17, PANEL_BOTTOM = VillagerInventoryMenu.STORAGE_Y - 1;
	private static final int BOX_LEFT = 122, BOX_RIGHT = 168;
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
		armorButton = addRenderableWidget(new Button(leftPos + 8, topPos + 54, 110, 16, armorText(),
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

	@Override
	protected void renderBg(PoseStack pose, float partialTick, int mouseX, int mouseY) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, CHEST);
		int x = leftPos, y = topPos;
		blit(pose, x, y, 0, 0, imageWidth, PANEL_TOP);
		// the plain band under the chest's title, repeated down to storage
		for (int dy = PANEL_TOP; dy < PANEL_BOTTOM; dy += 12) blit(pose, x, y + dy, 0, 4, imageWidth, Math.min(12, PANEL_BOTTOM - dy));
		blit(pose, x, y + PANEL_BOTTOM, 0, 17, imageWidth, 54);
		blit(pose, x, y + PANEL_BOTTOM + 54, 0, 126, imageWidth, 96);
		for (int i = 0; i < 4; i++) {
			blit(pose, x + VillagerInventoryMenu.WORN_X + i * 18 - 1, y + VillagerInventoryMenu.ARMOR_Y - 1, 7, 17, 18, 18);
			blit(pose, x + VillagerInventoryMenu.WORN_X + i * 18 - 1, y + VillagerInventoryMenu.CLOTHES_Y - 1, 7, 17, 18, 18);
		}
		fill(pose, x + BOX_LEFT, y + PANEL_TOP, x + BOX_RIGHT, y + PANEL_BOTTOM - 1, 0xFF000000);
		LivingEntity villager = menu.villager();
		if (villager != null) {
			int cx = x + (BOX_LEFT + BOX_RIGHT) / 2, feet = y + PANEL_BOTTOM - 5;
			InventoryScreen.renderEntityInInventory(cx, feet, 22, cx - mouseX, feet - 40 - mouseY, villager);
		}
	}

	@Override
	protected void renderLabels(PoseStack pose, int mouseX, int mouseY) {
		super.renderLabels(pose, mouseX, mouseY);
		font.draw(pose, Component.translatable("creativecompat.villager_inventory.armor"), 8, VillagerInventoryMenu.ARMOR_Y + 5, 0x404040);
		font.draw(pose, Component.translatable("creativecompat.villager_inventory.clothes"), 8, VillagerInventoryMenu.CLOTHES_Y + 5, 0x404040);
		int level = menu.temperature();
		if (level >= 1 && level <= 7) {
			Component text = Component.translatable("creativecompat.villager_inventory.temperature." + level);
			font.draw(pose, text, BOX_LEFT - 4 - font.width(text), titleLabelY, LEVEL_COLORS[level]);
		}
	}
}
