// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin;

import com.SaintAlfonzo.creativecommon.util.GearNbt;
import me.desht.pneumaticcraft.api.crafting.ShapedPressurizableRecipe;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pneumatic armor keeps what its Compressed Iron piece had ({@link GearNbt}, {@code gear/tuning #4}): PneumaticCraft's
 * {@code assemble} ({@code m_5874_}) takes the result from the recipe and only adds up the air in the grid.
 */
@Mixin(value = ShapedPressurizableRecipe.class, remap = false)
public abstract class PressurizableArmorMixin {

	@Inject(method = "m_5874_(Lnet/minecraft/world/inventory/CraftingContainer;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"),
			remap = false)
	private void creativeengineering$keepGearNbt(CraftingContainer grid, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		if (!(result.getItem() instanceof ArmorItem made)) return;
		for (int n = 0; n < grid.getContainerSize(); n++) {
			ItemStack in = grid.getItem(n);
			if (in.getItem() instanceof ArmorItem worn && worn.getSlot() == made.getSlot()) {
				GearNbt.keep(in, result);
				return;
			}
		}
	}
}
