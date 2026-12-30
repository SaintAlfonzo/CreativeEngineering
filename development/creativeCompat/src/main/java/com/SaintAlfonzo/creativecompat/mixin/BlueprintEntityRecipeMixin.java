package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.BlueprintPolymorphCompat;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity;
import net.minecraft.core.NonNullList;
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

/**
 * A hung Crafting Blueprint crafts what its icon shows ({@link BlueprintPolymorphCompat}); m_7111_ is
 * {@code interactAt}, m_44015_ {@code getRecipeFor}, m_44069_ {@code getRemainingItemsFor} (the leftovers must come
 * from the recipe that was crafted).
 */
@Mixin(value = BlueprintEntity.class, remap = false)
public abstract class BlueprintEntityRecipeMixin {

	/** The clicked section's slots for the length of one click; the section class itself is package-private. */
	@Unique
	private ItemStackHandler creativeengineering$items;

	/** The first slot read in the method is the section's: remembered there, returned as it is. */
	@Redirect(method = "m_7111_", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false, ordinal = 0,
					target = "Lnet/minecraftforge/items/ItemStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack creativeengineering$keepItems(ItemStackHandler items, int slot) {
		creativeengineering$items = items;
		return items.getStackInSlot(slot);
	}

	@Redirect(method = "m_7111_", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/minecraft/world/item/crafting/RecipeManager;m_44015_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
	private Optional<CraftingRecipe> creativeengineering$shownRecipe(RecipeManager manager, RecipeType<CraftingRecipe> type,
			Container grid, Level level) {
		return BlueprintPolymorphCompat.recipeFor(manager, (CraftingContainer) grid, level, creativeengineering$icon());
	}

	@Redirect(method = "m_7111_", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/minecraft/world/item/crafting/RecipeManager;m_44069_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Lnet/minecraft/core/NonNullList;"))
	private NonNullList<ItemStack> creativeengineering$shownRemainders(RecipeManager manager, RecipeType<CraftingRecipe> type,
			Container grid, Level level) {
		CraftingContainer crafting = (CraftingContainer) grid;
		return BlueprintPolymorphCompat.recipeFor(manager, crafting, level, creativeengineering$icon())
				.map(recipe -> recipe.getRemainingItems(crafting))
				.orElseGet(() -> manager.getRemainingItemsFor(type, crafting, level));
	}

	private ItemStack creativeengineering$icon() {
		return creativeengineering$items.getStackInSlot(BlueprintPolymorphCompat.RESULT_SLOT);
	}
}
