// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleRecipeSerializer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Parts of Create 6 on Create 0.5.1 (feature_writeup/create_6.md; mod-integration #219, #220, #224, #225), from Create 6's MIT code
 * (NOTICE-thirdparty-create6.txt). Registered only with Create.
 */
public final class Create6Parts {
	private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreativeEngineering.MODID);

	static final RegistryObject<RecipeSerializer<ItemCopyingRecipe>> ITEM_COPYING =
			SERIALIZERS.register("item_copying", () -> new SimpleRecipeSerializer<>(ItemCopyingRecipe::new));

	private Create6Parts() {
	}

	public static void register(IEventBus modBus) {
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Create6Config.SPEC, "creativeengineering-create6.toml");
		SERIALIZERS.register(modBus);
		Create6Net.register();
		if (ModList.get().isLoaded("dustrial_decor")) MinecraftForge.EVENT_BUS.register(CardboardStealth.class);
		if (ModList.get().isLoaded("computercraft")) com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts.register();
		if (FMLEnvironment.dist.isClient()) Create6Client.register(modBus);
	}
}
