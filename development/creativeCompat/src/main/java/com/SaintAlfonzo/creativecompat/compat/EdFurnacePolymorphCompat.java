package com.SaintAlfonzo.creativecompat.compat;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.common.capability.AbstractHighlightedRecipeData;
import com.illusivesoulworks.polymorph.common.crafting.RecipeSelection;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

/**
 * Polymorph recipe selection in Engineer's Decor's small lab furnace and small electrical furnace (server half).
 * Polymorph covers every furnace built on the vanilla one (Quark's, SecurityCraft's, the Clayworks kiln, Nether's
 * Delight's); these two are block entities of their own with their own recipe lookup. {@code mixin.EdFurnacePolymorphMixin}
 * sends that lookup here, {@code mixin.EdFurnaceMenuPolymorphMixin} tells Polymorph which block an open menu belongs
 * to. The pick is kept in the block, as in a vanilla furnace. The client half is {@link EdFurnacePolymorphClient}.
 * Registered only when both mods are loaded.
 */
public final class EdFurnacePolymorphCompat {

	private EdFurnacePolymorphCompat() {}

	/** Implemented on both furnace block entities by the mixin. */
	public interface PolymorphFurnace {
		ItemStack creativeengineering$smeltingInput();
	}

	/** Implemented on both furnace menus by the mixin; the block entity is null on the client. */
	public interface PolymorphFurnaceMenu {
		@Nullable
		BlockEntity creativeengineering$furnace();
	}

	public static void register() {
		PolymorphApi.common().registerBlockEntity2RecipeData(be ->
				be instanceof PolymorphFurnace ? new FurnaceData(be) : null);
		PolymorphApi.common().registerContainer2BlockEntity(menu ->
				menu instanceof PolymorphFurnaceMenu furnaceMenu ? furnaceMenu.creativeengineering$furnace() : null);
	}

	/** The recipe picked for this furnace, or the first match; null when the stack smelts to nothing. */
	@Nullable
	public static <T extends AbstractCookingRecipe> T recipe(BlockEntity furnace, RecipeType<T> type, Level level, ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		Container input = new SimpleContainer(3);
		input.setItem(0, stack);
		return RecipeSelection.getBlockEntityRecipe(type, input, level, furnace).orElse(null);
	}

	private static final class FurnaceData extends AbstractHighlightedRecipeData<BlockEntity> {

		FurnaceData(BlockEntity owner) {
			super(owner);
		}

		@Override
		protected NonNullList<ItemStack> getInput() {
			return NonNullList.of(ItemStack.EMPTY, ((PolymorphFurnace) getOwner()).creativeengineering$smeltingInput());
		}
	}
}
