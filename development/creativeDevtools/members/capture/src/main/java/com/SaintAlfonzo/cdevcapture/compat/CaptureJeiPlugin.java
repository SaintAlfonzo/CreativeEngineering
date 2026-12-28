package com.SaintAlfonzo.cdevcapture.compat;

import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.gui.recipes.IRecipeGuiLogic;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JEI side of the driver: the {@code jei} wait (runtime available) and the {@code jei_recipes}, {@code jei_uses},
 * {@code jei_category} screens. Only called when JEI is loaded (CaptureDriver checks ModList).
 */
@JeiPlugin
public class CaptureJeiPlugin implements IModPlugin {

	private static volatile IJeiRuntime runtime;

	@Override
	public ResourceLocation getPluginUid() {
		return new ResourceLocation("cdevcapture", "driver");
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
		runtime = jeiRuntime;
	}

	@Override
	public void onRuntimeUnavailable() {
		runtime = null;
	}

	public static boolean ready() {
		return runtime != null;
	}

	public static void showRecipes(ItemStack stack, boolean uses) {
		IJeiRuntime r = require();
		var ff = r.getJeiHelpers().getFocusFactory();
		if (uses) {
			// JEI's own "uses" view: input and catalyst focuses, so a stack that is only a catalyst still shows.
			r.getRecipesGui().show(List.of(
					ff.createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, stack),
					ff.createFocus(RecipeIngredientRole.CATALYST, VanillaTypes.ITEM_STACK, stack)));
		} else {
			r.getRecipesGui().show(ff.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack));
		}
	}

	/** As {@link #showRecipes} for a fluid ({@code jei_uses:fluid:<id>}, {@code jei_recipes:fluid:<id>}). */
	public static void showFluidRecipes(FluidStack fluid, boolean uses) {
		IJeiRuntime r = require();
		var ff = r.getJeiHelpers().getFocusFactory();
		if (uses) {
			r.getRecipesGui().show(List.of(
					ff.createFocus(RecipeIngredientRole.INPUT, ForgeTypes.FLUID_STACK, fluid),
					ff.createFocus(RecipeIngredientRole.CATALYST, ForgeTypes.FLUID_STACK, fluid)));
		} else {
			r.getRecipesGui().show(ff.createFocus(RecipeIngredientRole.OUTPUT, ForgeTypes.FLUID_STACK, fluid));
		}
	}

	/** As {@link #showRecipes} for an effect ({@code jei_uses:effect:<id>}); a mod has to list effects in JEI (JEED does). */
	public static void showEffectRecipes(MobEffect effect, boolean uses) {
		IJeiRuntime r = require();
		var ff = r.getJeiHelpers().getFocusFactory();
		MobEffectInstance e = new MobEffectInstance(effect, 600);
		IIngredientType<MobEffectInstance> type = r.getIngredientManager().getIngredientTypeChecked(MobEffectInstance.class)
				.orElseThrow(() -> new IllegalStateException("no mod lists effects in JEI"));
		if (uses) {
			r.getRecipesGui().show(List.of(
					ff.createFocus(RecipeIngredientRole.INPUT, type, e),
					ff.createFocus(RecipeIngredientRole.CATALYST, type, e)));
		} else {
			r.getRecipesGui().show(ff.createFocus(RecipeIngredientRole.OUTPUT, type, e));
		}
	}

	public static void showCategory(String uid) {
		IJeiRuntime r = require();
		Optional<RecipeType<?>> type = r.getRecipeManager().getRecipeType(new ResourceLocation(uid));
		if (type.isEmpty()) throw new IllegalArgumentException("no JEI category " + uid);
		r.getRecipesGui().showTypes(List.of(type.get()));
	}

	/** Selects a category tab of the open recipe screen (null keeps the current one) and a page of it; returns what is open. */
	public static String tab(Screen screen, String uid, int page) throws ReflectiveOperationException {
		Field f = screen.getClass().getDeclaredField("logic");
		f.setAccessible(true);
		IRecipeGuiLogic logic = (IRecipeGuiLogic) f.get(screen);
		List<String> tabs = new ArrayList<>();
		IRecipeCategory<?> want = null;
		for (IRecipeCategory<?> c : logic.getRecipeCategories()) {
			String id = c.getRecipeType().getUid().toString();
			tabs.add(id);
			if (id.equals(uid)) want = c;
		}
		if (uid != null && want == null) throw new IllegalArgumentException("no tab " + uid + ", tabs: " + String.join(",", tabs));
		if (want != null) logic.setRecipeCategory(want);
		if (want != null || page > 1) logic.goToFirstPage();
		for (int i = 1; i < page; i++) logic.nextPage();
		return logic.getSelectedRecipeCategory().getRecipeType().getUid() + " page " + logic.getPageString() + " tabs " + String.join(",", tabs);
	}

	/** Sets JEI's search text and returns the items it now lists. */
	public static List<ItemStack> search(String text) {
		IJeiRuntime r = require();
		r.getIngredientFilter().setFilterText(text);
		return r.getIngredientFilter().getFilteredItemStacks();
	}

	/** As {@link #search}, but the ids of the fluids JEI lists. */
	public static List<String> searchFluids(String text) {
		IJeiRuntime r = require();
		r.getIngredientFilter().setFilterText(text);
		List<String> out = new ArrayList<>();
		for (FluidStack f : r.getIngredientFilter().getFilteredIngredients(ForgeTypes.FLUID_STACK)) {
			out.add(String.valueOf(ForgeRegistries.FLUIDS.getKey(f.getFluid())));
		}
		return out;
	}

	/** The item under the mouse in JEI's ingredient list, or empty (the list must be drawn beside an open screen). */
	public static ItemStack underMouse() {
		ItemStack st = require().getIngredientListOverlay().getIngredientUnderMouse(VanillaTypes.ITEM_STACK);
		return st == null ? ItemStack.EMPTY : st;
	}

	public static boolean listDisplayed() {
		return require().getIngredientListOverlay().isListDisplayed();
	}

	private static IJeiRuntime require() {
		IJeiRuntime r = runtime;
		if (r == null) throw new IllegalStateException("JEI runtime not available");
		return r;
	}
}
