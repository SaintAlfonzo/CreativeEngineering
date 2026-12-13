// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.compat.CuriosColumns;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.client.gui.CuriosScreen;
import top.theillusivec4.curios.common.inventory.CosmeticCurioSlot;
import top.theillusivec4.curios.common.inventory.CurioSlot;
import top.theillusivec4.curios.common.integration.jei.CuriosContainerHandler;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/**
 * JEI keeps its item list off the whole Curios panel (interface #35, CuriosColumns): Curios' JEI handler reports one
 * area for its single column (first in its list); this widens it to every column. The recipe book areas it adds stay.
 */
@Mixin(value = CuriosContainerHandler.class, remap = false)
public abstract class CuriosJeiAreaMixin {

	@Inject(method = "getGuiExtraAreas(Ltop/theillusivec4/curios/client/gui/CuriosScreen;)Ljava/util/List;", at = @At("RETURN"),
			remap = false, require = 1)
	private void creativeequipment$columns(CuriosScreen screen, CallbackInfoReturnable<List<Rect2i>> cir) {
		List<Rect2i> areas = cir.getReturnValue();
		if (areas == null || areas.isEmpty()) return;
		AbstractContainerScreen<?> containerScreen = screen;
		AbstractContainerMenu menu = containerScreen.getMenu();
		int slots = 0;
		for (Slot slot : menu.slots) {
			if (slot instanceof CurioSlot && !(slot instanceof CosmeticCurioSlot)) slots++;
		}
		if (slots <= 0) return;
		boolean cosmetic = ((CuriosContainer) menu).hasCosmeticColumn();
		int ext = CuriosColumns.extent(slots, cosmetic);
		try {
			areas.set(0, new Rect2i(containerScreen.getGuiLeft() - ext, containerScreen.getGuiTop() + CuriosColumns.PANEL_Y, ext,
					CuriosColumns.panelFullHeight(slots)));
		} catch (UnsupportedOperationException ignored) {
			// Curios returns an immutable list only when empty; nothing to widen then.
		}
	}
}
