// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.cooking;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers {@code creativedelight:cauldron_boiling} ({@link CauldronBoilingRecipe}). */
public final class CauldronBoiling {

	private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, CreativeDelight.MOD_ID);
	private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreativeDelight.MOD_ID);

	public static final RegistryObject<RecipeType<CauldronBoilingRecipe>> TYPE = TYPES.register("cauldron_boiling", () -> new RecipeType<CauldronBoilingRecipe>() {
		@Override
		public String toString() {
			return CreativeDelight.MOD_ID + ":cauldron_boiling";
		}
	});
	public static final RegistryObject<RecipeSerializer<CauldronBoilingRecipe>> SERIALIZER = SERIALIZERS.register("cauldron_boiling", CauldronBoilingRecipe.Serializer::new);

	private CauldronBoiling() {}

	public static void register(IEventBus modBus) {
		TYPES.register(modBus);
		SERIALIZERS.register(modBus);
	}
}
