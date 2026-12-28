// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.salt;

import com.SaintAlfonzo.creativedelight.food.Flavors;

import io.github.mortuusars.salt.crafting.recipe.SaltingRecipe;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Salt takes a flavor slot like any other flavor (food/seasoning #3): Salt's craft does not match a food whose slots are
 * full ({@link Flavors#canSalt}). The food is the first saltable stack in the grid, the one {@code assemble} salts.
 */
@Mixin(value = SaltingRecipe.class, remap = false)
public abstract class SaltingRecipeSlotMixin {

	@Shadow(remap = false)
	public abstract net.minecraft.world.item.crafting.Ingredient getFoodIngredient();

	@Inject(method = "matches(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z",
			at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void creativedelight$needsSlot(CraftingContainer grid, Level level, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ()) {
			return;
		}
		for (int slot = 0; slot < grid.getContainerSize(); slot++) {
			ItemStack stack = grid.getItem(slot);
			if (getFoodIngredient().test(stack)) {
				if (!Flavors.canSalt(stack)) {
					cir.setReturnValue(false);
				}
				return;
			}
		}
	}
}
