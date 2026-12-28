// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.delightful.mixin;

import net.brnbrd.delightful.common.item.DelightfulItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Chunkwich is out of the pack and not registered (its id is in swaps/removed.json). Its field keeps an empty holder;
 * only Delightful's data generators read it.
 */
@Mixin(value = DelightfulItems.class, remap = false)
public class ChunkwichRemovedMixin {

	@Inject(method = "registerCompatFood", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativedelight$noChunkwich(String name, FoodProperties food, String ingredient,
			CallbackInfoReturnable<RegistryObject<Item>> cir) {
		if (name.equals("chunkwich")) {
			cir.setReturnValue(RegistryObject.create(new ResourceLocation("delightful", name), ForgeRegistries.ITEMS));
		}
	}
}
