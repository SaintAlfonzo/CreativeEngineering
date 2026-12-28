// SPDX-License-Identifier: GPL-3.0-only
// Port of Create: Oxidized 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation;

import com.SaintAlfonzo.creativeoxidation.client.OxidationClient;
import com.SaintAlfonzo.creativeoxidation.spray.SprayEvents;
import net.minecraft.core.Registry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Creative Oxidation (feature_writeup/plan_creative_oxidation.md), a Creative Engineering member: Create: Oxidized
 * 1.0.0 (createoxidized, Forge 1.20.1, Mr.Mulle, MIT) ported to Forge 1.19.2 / Create 0.5.1.
 *
 * <p>Own content ({@link OxidationRegistry}): the copper cauldron, the two sprays and
 * their mixtures ({@code spray/}, after Create: Waxed Up 1.0.0, MIT). Two block state properties ({@link OxidationProperties}) on the target ids only
 * ({@link OxidationTargets}); aging on random ticks ({@link OxidationManager}); stage and wax on items as NBT
 * ({@link OxidationItemData}); the {@code creativeoxidation:staged} ingredient ({@link StagedIngredient}); an
 * optional creative tab with every variant; the client wraps the target blocks' baked models and swaps copper sprites for staged copies.
 */
@Mod(CreativeOxidation.MOD_ID)
public final class CreativeOxidation {
	public static final String MOD_ID = "creativeoxidation";

	public CreativeOxidation() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OxidationConfig.SPEC);
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, OxidationClientConfig.SPEC);
		OxidationRegistry.register(modBus);
		modBus.addListener(CreativeOxidation::onRegister);
		modBus.addListener(CreativeOxidation::onSetup);
		OxidationEvents.register();
		SprayEvents.register();
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> OxidationClient.init(modBus));
	}

	/** The tab puts itself in the creative inventory when it is made, so it waits for the config. */
	private static void onSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			if (OxidationConfig.creativeTab()) new OxidationCreativeTab();
		});
	}

	private static void onRegister(RegisterEvent event) {
		if (event.getRegistryKey().equals(Registry.RECIPE_SERIALIZER_REGISTRY)) {
			CraftingHelper.register(StagedIngredient.ID, StagedIngredient.Serializer.INSTANCE);
		}
	}
}
