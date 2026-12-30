package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.EdFurnacePolymorphCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import wile.engineersdecor.blocks.EdElectricalFurnace;
import wile.engineersdecor.blocks.EdFurnace;
import wile.engineersdecor.libmc.Inventories;

/**
 * Engineer's Decor's lab and electrical furnace smelt the recipe picked in Polymorph
 * ({@link EdFurnacePolymorphCompat}). Both look the recipe up in a static helper that knows no block; the two calls
 * made for a block (current recipe, its smelting time) go through Polymorph's data of that block instead.
 */
@Mixin(value = {EdFurnace.FurnaceTileEntity.class, EdElectricalFurnace.ElectricalFurnaceTileEntity.class}, remap = false)
public abstract class EdFurnacePolymorphMixin implements EdFurnacePolymorphCompat.PolymorphFurnace {

	@Shadow(remap = false) @Final protected Inventories.StorageInventory inventory_;

	@Redirect(method = {"updateCurrentRecipe", "getSmeltingTimeNeeded"}, remap = false, require = 2,
			at = @At(value = "INVOKE", remap = false,
					target = "getSmeltingResult(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/crafting/AbstractCookingRecipe;"))
	private <T extends AbstractCookingRecipe> AbstractCookingRecipe creativeengineering$polymorphRecipe(
			RecipeType<T> type, Level level, ItemStack stack) {
		return EdFurnacePolymorphCompat.recipe((BlockEntity) (Object) this, type, level, stack);
	}

	@Override
	public ItemStack creativeengineering$smeltingInput() {
		return inventory_ == null ? ItemStack.EMPTY : inventory_.getItem(0);
	}
}
