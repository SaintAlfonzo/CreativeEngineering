package com.SaintAlfonzo.creativedelight.largemeals;

import com.SaintAlfonzo.creativedelight.largemeals.registry.MealBlocks;
import com.SaintAlfonzo.creativedelight.largemeals.registry.MealItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Large Meals 1.3.0 ported to Forge 1.19.2, a Creative Delight member (feature_writeup/large_meals.md). The code here
 * is our own, written from the mod's behavior; art, block loot tables and the two sheep drop modifiers are upstream's
 * (MIT, NOTICE-upstream-MIT.txt). Recipes, tags, food types and compost are pack scripts (CD {@code largemeals} script
 * folders).
 */
@Mod(LargeMealsMod.MODID)
public class LargeMealsMod {
	public static final String MODID = "largemeals";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	public LargeMealsMod() {
		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
		MealBlocks.BLOCKS.register(bus);
		MealItems.ITEMS.register(bus);
	}

	public static ResourceLocation path(String path) {
		return new ResourceLocation(MODID, path);
	}
}
