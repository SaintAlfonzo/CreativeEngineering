// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativecompat.client.WoodPanel;
import com.SaintAlfonzo.creativeequipment.compat.CuriosColumns;
import com.SaintAlfonzo.creativeequipment.compat.client.SlotShades;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.client.gui.CuriosScreen;
import top.theillusivec4.curios.common.inventory.CosmeticCurioSlot;
import top.theillusivec4.curios.common.inventory.CurioSlot;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/**
 * Curios screen without a scroll bar (interface #35, #40; layout in compat/CuriosColumns): the curio slots sit on one
 * Engineer's wood panel (Creative Compat client/WoodPanel) left of the inventory, a gold frame per slot; the scroll bar,
 * its click area and its width are gone; the screen's position and the recipe book's room (widthTooNarrow) count every
 * column. The render toggle buttons follow their slots through Curios' updateRenderButtons. SRG: m_7856_ = init,
 * m_7286_ = renderBg, m_7467_ = hasClickedOutside.
 */
@Mixin(value = CuriosScreen.class, remap = false)
public abstract class CuriosScreenColumnsMixin extends AbstractContainerScreen<CuriosContainer> {

	@Shadow
	public boolean hasScrollBar;
	@Shadow
	public boolean widthTooNarrow;
	@Shadow
	@Final
	private RecipeBookComponent recipeBookGui;

	@Shadow
	public abstract void updateRenderButtons();

	private CuriosScreenColumnsMixin(CuriosContainer menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	/** Visible plain curio slots in the menu (cosmetic slots sit beside them). */
	private int creativeequipment$slotCount() {
		AbstractContainerMenu menu = this.menu;
		int n = 0;
		for (Slot slot : menu.slots) {
			if (slot instanceof CurioSlot && !(slot instanceof CosmeticCurioSlot)) n++;
		}
		return n;
	}

	@Inject(method = "m_7856_", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.PUTFIELD,
			target = "Ltop/theillusivec4/curios/client/gui/CuriosScreen;hasScrollBar:Z", shift = At.Shift.AFTER), remap = false, require = 1)
	private void creativeequipment$noScrollBar(CallbackInfo ci) {
		this.hasScrollBar = false;
	}

	/** Curios' needed width 431 (one plain column; it adds 40 for the cosmetic column after): every column counted. */
	@ModifyConstant(method = "m_7856_", constant = @Constant(intValue = 431), remap = false, require = 1)
	private int creativeequipment$neededWidth(int curios) {
		boolean cosmetic = this.menu.hasCosmeticColumn();
		return CuriosColumns.neededWidth(creativeequipment$slotCount(), cosmetic) - (cosmetic ? 40 : 0);
	}

	@Inject(method = "updateScreenPosition", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$position(CallbackInfo ci) {
		boolean bookBeside = this.recipeBookGui.isVisible() && !this.widthTooNarrow;
		this.leftPos = CuriosColumns.leftPos(this.width, creativeequipment$slotCount(), this.menu.hasCosmeticColumn(), bookBeside);
		updateRenderButtons();
		ci.cancel();
	}

	@Inject(method = "inScrollBar", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$noScrollBarClick(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}

	/** A held item clicked onto the panel between slots stays held; Curios counts it as outside the screen and drops it. */
	@Inject(method = "m_7467_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$panelIsInside(double mouseX, double mouseY, int left, int top, int button,
			CallbackInfoReturnable<Boolean> cir) {
		if (CuriosColumns.onPanel(mouseX - left, mouseY - top, creativeequipment$slotCount(), this.menu.hasCosmeticColumn()))
			cir.setReturnValue(false);
	}

	/** Curios' renderBg with one wood panel behind every column, a frame per slot and no scroll bar. */
	@Inject(method = "m_7286_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$background(PoseStack pose, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		ci.cancel();
		if (this.minecraft == null || this.minecraft.player == null) return;
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, AbstractContainerScreen.INVENTORY_LOCATION);
		int i = this.leftPos;
		int j = this.topPos;
		this.blit(pose, i, j, 0, 0, this.imageWidth, this.imageHeight);
		InventoryScreen.renderEntityInInventory(i + 51, j + 75, 30, (float) (i + 51) - mouseX, (float) (j + 75 - 50) - mouseY,
				this.minecraft.player);
		int slots = creativeequipment$slotCount();
		if (slots <= 0) return;
		boolean cosmetic = this.menu.hasCosmeticColumn();
		WoodPanel.draw(pose, i + CuriosColumns.panelX(slots, cosmetic), j + CuriosColumns.PANEL_Y,
				CuriosColumns.panelWidth(slots, cosmetic), CuriosColumns.panelHeight(slots));
		AbstractContainerMenu menu = this.menu;
		for (Slot slot : menu.slots) {
			if (slot instanceof CurioSlot) WoodPanel.slot(pose, i + slot.x, j + slot.y);
		}
		SlotShades.draw(pose, menu.slots, i, j);
	}
}
