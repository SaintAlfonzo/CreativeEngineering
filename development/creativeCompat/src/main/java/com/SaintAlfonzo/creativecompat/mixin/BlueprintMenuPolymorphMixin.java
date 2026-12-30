package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.BlueprintPolymorphCompat;
import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.common.crafting.RecipeSelection;
import com.simibubi.create.content.equipment.blueprint.BlueprintMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/**
 * The Crafting Blueprint's result icon follows the recipe picked in Polymorph ({@link BlueprintPolymorphCompat}).
 * Polymorph's selection packet calls {@code slotsChanged} on the open menu with the player's inventory; the blueprint
 * never used that call, so it recomputes its icon there. Create's own temporary grid calls it too while it is filled,
 * with itself as the container, which must not recompute (it would never end).
 */
@Mixin(value = BlueprintMenu.class, remap = false)
public abstract class BlueprintMenuPolymorphMixin extends AbstractContainerMenu implements BlueprintPolymorphCompat.PolymorphBlueprintMenu {

	private BlueprintMenuPolymorphMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Shadow(remap = false)
	public abstract void onCraftMatrixChanged();

	@Redirect(method = "onCraftMatrixChanged", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/minecraft/world/item/crafting/RecipeManager;m_44015_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
	private <C extends Container, T extends Recipe<C>> Optional<T> creativeengineering$polymorphRecipe(
			RecipeManager manager, RecipeType<T> type, C grid, Level level) {
		return RecipeSelection.getPlayerRecipe(this, type, grid, level, creativeengineering$menu().player);
	}

	@Override
	public void slotsChanged(Container container) {
		super.slotsChanged(container);
		if (container instanceof Inventory) {
			onCraftMatrixChanged();
		}
	}

	@Override
	public void creativeengineering$offerRecipes() {
		BlueprintMenu menu = creativeengineering$menu();
		Level level = menu.player.level;
		CraftingContainer grid = new CraftingContainer(this, 3, 3);
		for (int i = 0; i < 9; i++) {
			grid.setItem(i, menu.ghostInventory.getStackInSlot(i).copy());
		}
		BlueprintPolymorphCompat.recipeFor(level.getRecipeManager(), grid, level,
						menu.ghostInventory.getStackInSlot(BlueprintPolymorphCompat.RESULT_SLOT))
				.ifPresent(shown -> {
					PolymorphApi.common().getRecipeData(menu.player).ifPresent(data -> data.setSelectedRecipe(shown));
					RecipeSelection.getPlayerRecipe(menu, RecipeType.CRAFTING, grid, level, menu.player);
				});
	}

	@Override
	public Slot creativeengineering$resultSlot() {
		// 36 player slots come first
		return slots.get(36 + BlueprintPolymorphCompat.RESULT_SLOT);
	}

	private BlueprintMenu creativeengineering$menu() {
		return (BlueprintMenu) (Object) this;
	}
}
