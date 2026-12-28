// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.compat.jei.EffectPages;
import com.mojang.blaze3d.vertex.PoseStack;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;

/**
 * JEED's effect page grows with the text height of {@link EffectPages}, and an effect listed there shows one slot that
 * cycles through all its providers instead of two rows. The slot holds every provider, so looking up the uses of any of
 * them still finds the page.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.jeed.plugin.jei.display.EffectRecipeCategory", remap = false)
public abstract class JeedEffectCategoryMixin {

	@Unique
	private static final String DRAW = "draw(Lnet/mehvahdjukaar/jeed/plugin/jei/display/EffectInfoRecipe;"
			+ "Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lcom/mojang/blaze3d/vertex/PoseStack;DD)V";
	@Unique
	private static final String SET_RECIPE = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;"
			+ "Lnet/mehvahdjukaar/jeed/plugin/jei/display/EffectInfoRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V";
	@Unique
	private static final String GET_ITEMS =
			"Lnet/mehvahdjukaar/jeed/plugin/jei/display/EffectInfoRecipe;getInputItems()Ljava/util/List;";

	@Shadow(remap = false) @Final
	private IDrawable slotBackground;

	@ModifyConstant(method = "<init>", constant = @Constant(intValue = 125), require = 1, remap = false)
	private int creativeengineering$pageHeight(int height) {
		return height + EffectPages.extra();
	}

	@ModifyConstant(method = DRAW, constant = @Constant(intValue = 125), require = 1, remap = false)
	private int creativeengineering$slotFrames(int bottom) {
		return bottom + EffectPages.extra();
	}

	@ModifyConstant(method = SET_RECIPE, constant = @Constant(intValue = 126), require = 1, remap = false)
	private int creativeengineering$slots(int bottom) {
		return bottom + EffectPages.extra();
	}

	/** Set by the redirect below, which only runs with JEED's ingredient list on, and taken at the method's end. */
	@Unique
	private boolean creativeengineering$oneSlot;

	@Redirect(method = {DRAW, SET_RECIPE}, at = @At(value = "INVOKE", target = GET_ITEMS), require = 2, remap = false)
	private List<ItemStack> creativeengineering$noRows(@Coerce Object recipe) {
		List<ItemStack> providers = ((EffectPages.Page) recipe).creativeengineering$providers();
		creativeengineering$oneSlot = !providers.isEmpty() && EffectPages.collapsed(recipe);
		return creativeengineering$oneSlot ? List.of() : providers;
	}

	@Inject(method = DRAW, at = @At("TAIL"), require = 1, remap = false)
	private void creativeengineering$drawOneSlot(@Coerce Object recipe, IRecipeSlotsView view, PoseStack pose, double mouseX,
			double mouseY, CallbackInfo ci) {
		if (!creativeengineering$takeOneSlot()) return;
		slotBackground.draw(pose, EffectPages.MIDDLE_SLOT_X, creativeengineering$slotY());
	}

	@Inject(method = SET_RECIPE, at = @At("TAIL"), require = 1, remap = false)
	private void creativeengineering$addOneSlot(IRecipeLayoutBuilder builder, @Coerce Object recipe, IFocusGroup focuses,
			CallbackInfo ci) {
		if (!creativeengineering$takeOneSlot()) return;
		builder.addSlot(RecipeIngredientRole.INPUT, EffectPages.MIDDLE_SLOT_X + 1, creativeengineering$slotY() + 1)
				.addItemStacks(((EffectPages.Page) recipe).creativeengineering$providers());
	}

	@Unique
	private boolean creativeengineering$takeOneSlot() {
		boolean one = creativeengineering$oneSlot;
		creativeengineering$oneSlot = false;
		return one;
	}

	@Unique
	private static int creativeengineering$slotY() {
		return EffectPages.JEED_HEIGHT + EffectPages.extra() - EffectPages.SLOT_PITCH;
	}
}
