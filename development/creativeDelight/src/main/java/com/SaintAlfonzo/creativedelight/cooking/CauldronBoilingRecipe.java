// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.cooking;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * creativedelight:cauldron_boiling, pack addition: what a filled cauldron block boils down to over heat. The block loses
 * one level per {@code step_ticks}; at the last level one {@code container} item takes the result. Read by
 * {@link com.SaintAlfonzo.creativedelight.hearth.block.SapCauldronBlock} and
 * {@link com.SaintAlfonzo.creativedelight.fats.WhaleOilCauldronBlock}; written by Creative Common's
 * {@code NCH.cauldronBoiling}. The fill, the levels and the look belong to the block.
 */
public record CauldronBoilingRecipe(ResourceLocation id, Block cauldron, Ingredient container, ItemStack result, int stepTicks)
		implements Recipe<Container> {

	/** Fire below, or a lit block below (campfire, stove). */
	public static boolean heated(BlockGetter level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return below.is(Blocks.FIRE) || (below.hasProperty(BlockStateProperties.LIT) && below.getValue(BlockStateProperties.LIT));
	}

	/** The recipe of a cauldron block, or null. */
	@Nullable
	public static CauldronBoilingRecipe of(Level level, Block cauldron) {
		for (CauldronBoilingRecipe recipe : level.getRecipeManager().getAllRecipesFor(CauldronBoiling.TYPE.get())) {
			if (recipe.cauldron == cauldron) return recipe;
		}
		return null;
	}

	@Override
	public boolean matches(Container container, Level level) {
		return false;
	}

	@Override
	public ItemStack assemble(Container container) {
		return result.copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	@Override
	public ItemStack getResultItem() {
		return result;
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public ResourceLocation getId() {
		return id;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return CauldronBoiling.SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType() {
		return CauldronBoiling.TYPE.get();
	}

	public static class Serializer implements RecipeSerializer<CauldronBoilingRecipe> {
		@Override
		public CauldronBoilingRecipe fromJson(ResourceLocation id, JsonObject json) {
			ResourceLocation block = new ResourceLocation(GsonHelper.getAsString(json, "cauldron"));
			if (!ForgeRegistries.BLOCKS.containsKey(block)) throw new JsonParseException("Unknown block " + block);
			int step = GsonHelper.getAsInt(json, "step_ticks");
			if (step < 1) throw new JsonParseException("step_ticks must be 1 or more, got " + step);
			return new CauldronBoilingRecipe(id, ForgeRegistries.BLOCKS.getValue(block), Ingredient.fromJson(json.get("container")),
					ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")), step);
		}

		@Override
		public CauldronBoilingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
			return new CauldronBoilingRecipe(id, buffer.readRegistryIdUnsafe(ForgeRegistries.BLOCKS), Ingredient.fromNetwork(buffer),
					buffer.readItem(), buffer.readVarInt());
		}

		@Override
		public void toNetwork(FriendlyByteBuf buffer, CauldronBoilingRecipe recipe) {
			buffer.writeRegistryIdUnsafe(ForgeRegistries.BLOCKS, recipe.cauldron);
			recipe.container.toNetwork(buffer);
			buffer.writeItem(recipe.result);
			buffer.writeVarInt(recipe.stepTicks);
		}
	}
}
