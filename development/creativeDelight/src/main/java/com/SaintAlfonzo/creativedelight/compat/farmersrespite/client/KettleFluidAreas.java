// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.farmersrespite.client;

import java.util.Collection;
import java.util.List;

import com.SaintAlfonzo.creativedelight.compat.farmersrespite.KettleDrinks;
import com.SaintAlfonzo.creativedelight.compat.farmersrespite.KettleTankHolder;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import umpaz.farmersrespite.client.gui.KettleScreen;

/**
 * JEI on the Kettle's fluid bar: a click, or the recipe keys over it, opens the drink of that fluid in its glass
 * (jei/jei-coverage #31).
 */
final class KettleFluidAreas implements IGuiContainerHandler<KettleScreen> {

	/** The bar's place in the screen, as in KettleScreenTankMixin. */
	private static final int X = 35, Y = 17, W = 3, H = 32;

	static void register(IGuiHandlerRegistration registration) {
		registration.addGuiContainerHandler(KettleScreen.class, new KettleFluidAreas());
	}

	private static ItemStack drink(KettleScreen screen) {
		if (!(screen.getMenu().tileEntity instanceof KettleTankHolder tank)) return ItemStack.EMPTY;
		FluidStack fluid = tank.ce$tankFluid();
		return fluid.isEmpty() ? ItemStack.EMPTY : KettleDrinks.bottleOf(Minecraft.getInstance().level, fluid);
	}

	@Override
	public Object getIngredientUnderMouse(KettleScreen screen, double mouseX, double mouseY) {
		double x = mouseX - screen.getGuiLeft() - X, y = mouseY - screen.getGuiTop() - Y;
		if (x < 0 || y < 0 || x >= W || y >= H) return null;
		ItemStack drink = drink(screen);
		return drink.isEmpty() ? null : drink;
	}

	@Override
	public Collection<IGuiClickableArea> getGuiClickableAreas(KettleScreen screen, double guiMouseX, double guiMouseY) {
		ItemStack drink = drink(screen);
		if (drink.isEmpty()) return List.of();
		return List.of(new IGuiClickableArea() {
			@Override
			public Rect2i getArea() {
				return new Rect2i(X, Y, W, H);
			}

			/** The bar has its own tooltip. */
			@Override
			public boolean isTooltipEnabled() {
				return false;
			}

			@Override
			public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
				recipesGui.show(focusFactory.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, drink));
			}
		});
	}
}
