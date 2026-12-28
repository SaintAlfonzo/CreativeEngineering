// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import top.theillusivec4.curios.client.gui.CuriosScreen;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/**
 * Client half of the Curios columns (interface #35, CuriosColumns): after the menu rebuilt its curio slots (a slot type
 * opened, closed or resized while the screen is open, e.g. the quiver slot), the open Curios screen is laid out again
 * as on a window resize, so its position, the panel, the render toggle buttons and the recipe book follow the new
 * slots. Only called on the client (CuriosContainerColumnsMixin checks the menu's side), so a server never loads it.
 */
public final class CuriosScreenColumnsClient {

	private CuriosScreenColumnsClient() {
	}

	public static void relayout(CuriosContainer menu) {
		Minecraft mc = Minecraft.getInstance();
		Screen screen = mc.screen;
		if (!(screen instanceof CuriosScreen)) return;
		AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
		if (containerScreen.getMenu() != menu) return;
		screen.init(mc, screen.width, screen.height);
	}
}
