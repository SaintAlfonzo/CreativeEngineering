package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.BlueprintPolymorphCompat;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/** The preview of a looked-at Crafting Blueprint shows the same recipe it crafts ({@link BlueprintPolymorphCompat}). */
@Mixin(value = BlueprintOverlayRenderer.class, remap = false)
public abstract class BlueprintOverlayRecipeMixin {

	/** The looked-at section's slots; the section class itself is package-private. */
	@Unique
	private static ItemStackHandler creativeengineering$items;

	/** The first slot read in the method is the section's: remembered there, returned as it is. */
	@Redirect(method = "rebuild", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false, ordinal = 0,
					target = "Lnet/minecraftforge/items/ItemStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"))
	private static ItemStack creativeengineering$keepItems(ItemStackHandler items, int slot) {
		creativeengineering$items = items;
		return items.getStackInSlot(slot);
	}

	@Redirect(method = "rebuild", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/minecraft/world/item/crafting/RecipeManager;m_44015_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
	private static Optional<CraftingRecipe> creativeengineering$shownRecipe(RecipeManager manager, RecipeType<CraftingRecipe> type,
			Container grid, Level level) {
		return BlueprintPolymorphCompat.recipeFor(manager, (CraftingContainer) grid, level,
				creativeengineering$items.getStackInSlot(BlueprintPolymorphCompat.RESULT_SLOT));
	}
}
