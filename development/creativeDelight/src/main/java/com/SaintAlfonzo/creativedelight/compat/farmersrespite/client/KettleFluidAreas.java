// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.farmersrespite.client;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.SaintAlfonzo.creativedelight.compat.farmersrespite.KettleDrinks;
import com.SaintAlfonzo.creativedelight.compat.farmersrespite.KettleTankHolder;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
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

	private final IJeiHelpers helpers;

	private KettleFluidAreas(IJeiHelpers helpers) {
		this.helpers = helpers;
	}

	static void register(IGuiHandlerRegistration registration) {
		registration.addGuiContainerHandler(KettleScreen.class, new KettleFluidAreas(registration.getJeiHelpers()));
	}

	private static ItemStack drink(KettleScreen screen) {
		if (!(screen.getMenu().tileEntity instanceof KettleTankHolder tank)) return ItemStack.EMPTY;
		FluidStack fluid = tank.ce$tankFluid();
		return fluid.isEmpty() ? ItemStack.EMPTY : KettleDrinks.bottleOf(Minecraft.getInstance().level, fluid);
	}

	/** What the recipe keys open. JEI 11.8 no longer asks {@code getIngredientUnderMouse}. */
	@Override
	public Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(KettleScreen screen, double mouseX, double mouseY) {
		double x = mouseX - screen.getGuiLeft() - X, y = mouseY - screen.getGuiTop() - Y;
		if (x < 0 || y < 0 || x >= W || y >= H) return Optional.empty();
		ItemStack drink = drink(screen);
		if (drink.isEmpty()) return Optional.empty();
		Rect2i area = new Rect2i(screen.getGuiLeft() + X, screen.getGuiTop() + Y, W, H);
		return helpers.getIngredientManager().createTypedIngredient(VanillaTypes.ITEM_STACK, drink).map(typed -> new IClickableIngredient<ItemStack>() {
			@Override
			public ITypedIngredient<ItemStack> getTypedIngredient() {
				return typed;
			}

			@Override
			public Rect2i getArea() {
				return area;
			}
		});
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
