package com.SaintAlfonzo.creativeengineering;

import com.SaintAlfonzo.creativeengineering.compat.IECompat;
import com.SaintAlfonzo.creativeengineering.fan.DragonBreathingFanProcessingType;
import com.SaintAlfonzo.creativeengineering.fan.DragonBreathingRecipeType;
import com.SaintAlfonzo.creativeengineering.items.CreativeEngineeringItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Creative Engineering (feature_writeup/creative_engineering.md): the pack's machines and engineering content.
 * Create's dragon breathing fan type, the IE sawmill blade routing and sawdust, the IE and Immersive Posts tweaks, and
 * the engineering scripts (components, metals, wood, machines, the former Creative Computers rows). Requires Creative
 * Common (the shared helpers, the startup loader, the Common APIs) and Creative Compat.
 *
 * <p>Its config files are creativeengineering-electrified.toml and creativeengineering-create6.toml: TNT shrapnel, Ore Excavation's undo rules and BlockRunner surfaces are Creative
 * Compat's (with [shrapnel], [surface] and [vein_undo]), the liquid XP bridge is Creative Magic's, the wooden bucket
 * Creative Delight's.
 *
 * <p>Every id of this jar is in the {@code creativeengineering} namespace.
 */
@Mod(CreativeEngineering.MODID)
public class CreativeEngineering {

	public static final String MODID = "creativeengineering";
	private static final Logger LOGGER = LogUtils.getLogger();

	public CreativeEngineering() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(this::commonSetup);

		// Precision sawblade and creosote-soaked sawdust (item/), the dragon breathing recipe type and serializer.
		CreativeEngineeringItems.register(modEventBus);
		DragonBreathingRecipeType.register(modEventBus);
		com.SaintAlfonzo.creativeengineering.dust.DustLayers.register(modEventBus);

		// Create 6's industrial iron window and pane (windows/) and item copying (create6/, creativeengineering-create6.toml)
		if (ModList.get().isLoaded("create")) {
			com.SaintAlfonzo.creativeengineering.windows.IndustrialIronWindows.register(modEventBus);
			com.SaintAlfonzo.creativeengineering.create6.Create6Parts.register(modEventBus);
		}

		// Create Deco's metal set in rose gold (decor/)
		if (ModList.get().isLoaded("createdeco")) com.SaintAlfonzo.creativeengineering.decor.RoseGoldDecor.register(modEventBus);

		// Electrified rows and pylons (electrified/, creativeengineering-electrified.toml)
		if (ModList.get().isLoaded("immersiveengineering")) com.SaintAlfonzo.creativeengineering.electrified.Electrified.register(modEventBus);

		// IE: arc recycling of springs, prefixToIngotMap override (onServerAboutToStart).
		MinecraftForge.EVENT_BUS.register(IECompat.class);

		// Sawdust in the coke oven (coke/, mixins CokeOvenSawdustMixin and CokeOvenMenuMixin): what a half full one holds
		if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient() && ModList.get().isLoaded("immersiveengineering")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeengineering.coke.SawdustSoak::onTooltip);
		}

		// Drink fluid effect lines in JEI fluid tooltips (compat/DrinkFluidEffects): client
		// only, and only with Create, whose emptying recipes it reads.
		if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient() && ModList.get().isLoaded("create")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeengineering.compat.DrinkFluidEffects::onRecipesUpdated);
			// Create 6 looks from the donor jar (donor/, client only)
			com.SaintAlfonzo.creativeengineering.donor.Create6Looks.register(modEventBus);
		}

		LOGGER.info("[creativeengineering] loaded");
	}

	private void commonSetup(final FMLCommonSetupEvent event) {
		IECompat.register();

		// SawmillProcessMixin applies lazily on the first sawmill tick (minutes into a session). ModLauncher's Mixin
		// bytecode provider cannot locate classes from this jar that have never been loaded when it does a late
		// transform, so the helper and duck classes the mixin references are defined up front here, or the apply
		// throws ClassMetadataNotFoundException and crashes the game.
		forceLoad("com.SaintAlfonzo.creativeengineering.sawmill.SawbladeRouting");
		forceLoad("com.SaintAlfonzo.creativeengineering.sawmill.duck.SawmillProcessExt");
		forceLoad("com.SaintAlfonzo.creativeengineering.sawmill.duck.SawmillRecipeExt");

		event.enqueueWork(DragonBreathingFanProcessingType::register);
		if (ModList.get().isLoaded("immersiveengineering")) {
			// the coke oven mixins' helpers, for the same reason
			forceLoad("com.SaintAlfonzo.creativeengineering.coke.SoakRules");
			forceLoad("com.SaintAlfonzo.creativeengineering.coke.SawdustSoak");
			forceLoad("com.SaintAlfonzo.creativeengineering.coke.CokeContainerSlot");
			event.enqueueWork(IECompat::registerHammerNoRotate);
		}
	}

	/** Define a class now (with linking) so it exists before any late Mixin transform needs it. */
	private static void forceLoad(String className) {
		try {
			Class.forName(className, true, CreativeEngineering.class.getClassLoader());
		} catch (Throwable t) {
			LOGGER.error("Failed to pre-load {} - the mixin that uses it may crash on use", className, t);
		}
	}
}
