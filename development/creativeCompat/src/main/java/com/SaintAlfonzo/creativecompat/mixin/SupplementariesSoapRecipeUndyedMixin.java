// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.UndyedLook;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Soap in the crafting grid on an item of a color set with no base gives the undyed look, not the white member
 * ({@link UndyedLook}, ruling DF2): a dyed toolbox gives the brown toolbox, a dyed valve handle the copper one.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.items.crafting.SoapClearRecipe", remap = false)
public abstract class SupplementariesSoapRecipeUndyedMixin {

	@Redirect(method = "assemble(Lnet/minecraft/world/inventory/CraftingContainer;)Lnet/minecraft/world/item/ItemStack;",
			remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/mehvahdjukaar/moonlight/api/set/BlocksColorAPI;changeColor(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/DyeColor;)Lnet/minecraft/world/item/Item;"))
	private Item creativeengineering$undyedItem(Item item, DyeColor color) {
		if (color == null) {
			Item undyed = UndyedLook.item(item);
			if (undyed != null) return undyed;
		}
		return BlocksColorAPI.changeColor(item, color);
	}
}
