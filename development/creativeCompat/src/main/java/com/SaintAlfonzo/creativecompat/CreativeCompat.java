package com.SaintAlfonzo.creativecompat;

import com.SaintAlfonzo.creativecompat.block.VineShearing;
import com.SaintAlfonzo.creativecompat.compat.BotanistPot;
import com.SaintAlfonzo.creativecompat.compat.BlueprintPolymorphClient;
import com.SaintAlfonzo.creativecompat.compat.BlueprintPolymorphCompat;
import com.SaintAlfonzo.creativecompat.compat.CraftingMenuPolymorphClient;
import com.SaintAlfonzo.creativecompat.compat.CraftingMenuPolymorphCompat;
import com.SaintAlfonzo.creativecompat.compat.JarFluidPipes;
import com.SaintAlfonzo.creativecompat.compat.JarMixing;
import com.SaintAlfonzo.creativecompat.compat.PlantBoxModels;
import com.SaintAlfonzo.creativecompat.compat.PlantBoxModelsClient;
import com.SaintAlfonzo.creativecompat.compat.SackBundle;
import com.SaintAlfonzo.creativecompat.compat.EdFurnacePolymorphClient;
import com.SaintAlfonzo.creativecompat.compat.EdFurnacePolymorphCompat;
import com.SaintAlfonzo.creativecompat.compat.SophisticatedPolymorphClient;
import com.SaintAlfonzo.creativecompat.compat.SophisticatedPolymorphCompat;
import com.SaintAlfonzo.creativecompat.compat.TrashSlotCompat;
import com.SaintAlfonzo.creativecompat.cats.CatFeather;
import com.SaintAlfonzo.creativecompat.cats.CozyCats;
import com.SaintAlfonzo.creativecompat.mobs.MonsterBoxVault;
import com.SaintAlfonzo.creativecompat.compat.JarContents;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import com.SaintAlfonzo.creativecompat.portalgun.PortalGunRecipes;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;


/**
 * Creative Compat (feature_writeup/creative_compat.md): the pack's tweaks to third-party mods that have no wider system
 * of their own. Every other Creative jar requires it; it requires Creative Common. Each tweak applies only when its mod is loaded: mixins through compat/CompatMixinPlugin, listeners
 * through the {@link ModList} checks below.
 *
 * Ids follow the owner (feature_writeup/namespace_move.md): the botanist pot block entity, the cardboard box, models,
 * textures, tags and loot tables use this mod's namespace ({@link #NS}). The ids of the parts that moved to Creative
 * Elements (the shrapnel and falling layer entities, the surface, melting and physics tags) keep it too. Lang keys and NBT
 * keys keep their original text. This mod id is only the jar's identity, its config file and its script packs.
 */
@Mod(CreativeCompat.MOD_ID)
public class CreativeCompat {

	public static final String MOD_ID = "creativecompat";
	/** The namespace of every id this mod uses. */
	public static final String NS = MOD_ID;
	public static final Logger LOGGER = LogUtils.getLogger();

	private static final String FILE = MOD_ID + "-common.toml";

	public CreativeCompat() {
		// No carry-over from older files: the pack-history migrations (sections from creativeengineering-common.toml and
		// creativecommon-common.toml, the leaf pile and pass-through table rewrites) were dropped before the first
		// public release (publish_readiness.md PR-CP-17). The one kept: the four [jei] page switches -> [jei] pagesOff
		// (PR-CP-11), a key rename inside this file. The wave 2 carries ([melting] from Creative Common's file, Raspberry
		// Pie's fleetFootedFov) went to Creative Atmosphere with those sections (creative-split #1, its MovedKeys).
		JeiPageKeys.carryOver(FILE);
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CompatConfig.SPEC, FILE);
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CompatClientConfig.SPEC, MOD_ID + "-client.toml");

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(CreativeCompat::commonSetup);
		// on-demand reload of this file (/cdevreload compat in Creative Devtools; plan_post_scratch_1115b.md E2)
		CompatConfigReload.init(modEventBus);
		// the player's JEI order options (compat/jei/PackIngredientOrder)
		if (FMLEnvironment.dist == Dist.CLIENT) {
			modEventBus.addListener(com.SaintAlfonzo.creativecompat.compat.jei.JeiOrderBridge::onConfigReload);
		}

		// Known harmless log lines repeated by the hundred thousand (compat/LogSpamFilter, perf.md 19)
		com.SaintAlfonzo.creativecompat.compat.LogSpamFilter.install();
		// Distant Horizons per dimension (compat/DhDimensions): none in the Nether is mixin.DhIgnoredDimensionMixin and
		// mixin.DhNoGenerationMixin; the End's distance and far fog are API overrides set on the client.
		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("distanthorizons")) {
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.compat.DhDimensionView.class);
		}
		// A dedicated server's own generation switch ([distant_horizons] serverGeneration) and its stored terrain (sendStoredTerrain)
		if (FMLEnvironment.dist == Dist.DEDICATED_SERVER && ModList.get().isLoaded("distanthorizons")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.compat.DhServerGeneration::onServerAboutToStart);
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.compat.DhStoredTerrain::onServerTick);
		}

		// Moved from Creative Common in the wave 2 carve (plan_wave2_publish.md): the Quark glass shard drops
		// (loot/GlassShardsModifier, feature_writeup/glass_shards.md) and sack sneak pick-up (storage/SneakPickup).
		// Walking on blocks, pass-through blocks, melting, item physics, low gravity, TNT shrapnel and the
		// Fleet-Footed field of view moved on to Creative Atmosphere (creative-split #1).
		com.SaintAlfonzo.creativecompat.loot.GlassShardsModifier.register(modEventBus);
		com.SaintAlfonzo.creativecompat.cats.CatGiftCondition.register(modEventBus);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.storage.SneakPickup.class);
		// squid and glow squid flee cachalot whales, the giant squid fights them (wave 1 ruling W17)
		if (ModList.get().isLoaded("alexsmobs")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.mobs.SquidsAndWhales::onJoin);
		}
		// Power Grid wires as live power for player lines (electrified-blocks #8, R100; Common effect/LineShocks)
		if (ModList.get().isLoaded("powergrid")) com.SaintAlfonzo.creativecompat.compat.PowerGridLines.register();
		// the pack's one icicle: Frostbitten Backport's sharp icicle in a player's inventory becomes Immersive Weathering's (CS-204)
		if (ModList.get().isLoaded("frostbittenbackport") && ModList.get().isLoaded("immersive_weathering")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.compat.SharpIcicleSwap::onPlayerTick);
		}
		// golem farm cooldown (plan_small_fixes_1116.md R2)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.mobs.GolemCooldown::onDeath);
		MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOW, com.SaintAlfonzo.creativecompat.mobs.ChickenFeathers::onDrops);
		// items work on zombie horses (LTP-26)
		if (ModList.get().isLoaded("survivality")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.mobs.ZombieHorseItems::onInteract);
		}
		// crows rest on wires (new-blocks #3)
		if (ModList.get().isLoaded("alexsmobs") && ModList.get().isLoaded("immersiveengineering")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.mobs.CrowWires::onJoin);
		}

		// Portal Gun dyeing (portalgun/, plan_portal_gun.md 4): the serializer names the gun only by id, so it registers
		// always; its recipe JSON loads only with the mod.
		PortalGunRecipes.register(modEventBus);
		// Gun portals dissolve on the owner's logout or dimension change (plan_portal_changes.md 3.1)
		if (ModList.get().isLoaded("portalgun")) {
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.portalgun.PortalGunDissolve.class);
		}

		// What Creative Common's WTHIT and JEI code reads from here, through its own holders (no Common class loads this
		// jar's classes). Read live, so config reloads apply.
		if (ModList.get().isLoaded("supplementaries")) {
			// Mixed jars (JarMixing): the WTHIT jar line groups the slots by item
			JarContents.set(JarMixing::kinds, JarMixing::total, JarMixing::capacity);
		}

		// Corpse screen sections (corpse/CorpseSections, plan_corpses.md 3.6): curio origin tags at death, then the
		// client's slot frames, tooltips and the corpse model's own cosmetic armor.
		if (ModList.get().isLoaded("corpse")) {
			if (com.SaintAlfonzo.creativecompat.corpse.CorpseSections.CURIOS) com.SaintAlfonzo.creativecompat.corpse.CorpseCurios.register();
			if (FMLEnvironment.dist == Dist.CLIENT) com.SaintAlfonzo.creativecompat.corpse.CorpseSectionsClient.register(modEventBus);
		}
		// a death in the End before the first dragon kill keeps everything (misc-gameplay #5)
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.death.EndDeath.class);
		// Two flower pots in one block, like candles (compat/DoublePot; flower_pots.md 3.4).
		com.SaintAlfonzo.creativecompat.compat.DoublePot.register(modEventBus);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.compat.DoublePot.class);
		// The Floral Planter: small flowers inside, tall ones on top (compat/FloralPlanter; flower_pots.md 3.2.9).
		if (ModList.get().isLoaded("supplementaries") && ModList.get().isLoaded("floralench")) {
			com.SaintAlfonzo.creativecompat.compat.FloralPlanter.register(modEventBus);
		}
		// Beautify botanist workbench as a flower pot (compat/BotanistPot, mixin/BotanistWorkbenchPotMixin; flower_pots.md).
		if (ModList.get().isLoaded("beautify")) {
			BotanistPot.register(modEventBus);
		}
		// Inventory screens ([screens]): no Lightman's Currency team and notification buttons (Alt+T opens the Team
		// Manager), Curios and Cosmetic Armor open from each other (client/InventoryButtons).
		if (FMLEnvironment.dist == Dist.CLIENT) {
			com.SaintAlfonzo.creativecompat.client.InventoryButtons.register(modEventBus);
			// tagged lines above the hotbar wait for each other (row interface #41)
			com.SaintAlfonzo.creativecompat.client.HotbarLines.register();
		}
		// Every mod's Curios slots checked once per server start, log only (compat/CurioSlots; curios_slots.md 5)
		if (ModList.get().isLoaded("curios")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.compat.CurioSlots::onServerStarted);
		}
		// Cosmetic Curios items worn in cosmetic armor slots or on an armor stand (compat/CosmeticFit)
		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("curios")) {
			com.SaintAlfonzo.creativecompat.client.CosmeticFitLayer.register(modEventBus);
		}
		// Arrows on an open backpack step through the carried ones (compat/BackpackSteps, client/BackpackArrows).
		if (ModList.get().isLoaded("sophisticatedbackpacks")) {
			com.SaintAlfonzo.creativecompat.compat.BackpackSteps.register();
			if (FMLEnvironment.dist == Dist.CLIENT) {
				MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.client.BackpackArrows.class);
			}
		}
		// Dramatic Doors' recipes of doors that are not here (compat/DoorRecipes)
		if (ModList.get().isLoaded("dramaticdoors")) {
			modEventBus.addListener(com.SaintAlfonzo.creativecompat.compat.DoorRecipes::onLoadComplete);
		}
		// Flower box plant models: glow berries / lichen (Supplementaries, Another Furniture, the botanist pot).
		if (FMLEnvironment.dist == Dist.CLIENT) {
			modEventBus.addListener(PlantBoxModelsClient::onRegisterAdditional);
			if (ModList.get().isLoaded("supplementaries")) {
				modEventBus.addListener(com.SaintAlfonzo.creativecompat.client.AltimeterReload::onRegister);
			}
		}
		// Sacks work like bundles in inventory screens (compat.SackBundle, mixin.SupplementariesSackItemMixin): the
		// scroll-to-rotate packet. The scroll listener is compat.SackBundleScroll (client).
		if (ModList.get().isLoaded("supplementaries")) {
			SackBundle.register();
			// Jars and goblets take Forge fluid pipes (Create pumps): compat.JarFluidPipes, mixed_jars.md 10.
			JarFluidPipes.register();
		}
		// Polymorph recipe selection in the IE Engineer's Crafting Table and the Pretty Pipes Crafting Terminal, in the
		// Sophisticated crafting upgrade, in Create's Crafting Blueprint and in Engineer's Decor's two furnaces (server
		// half; the client half is ClientModEvents).
		if (ModList.get().isLoaded("polymorph")) {
			MinecraftForge.EVENT_BUS.register(CraftingMenuPolymorphCompat.class);
			if (ModList.get().isLoaded("sophisticatedcore")) {
				MinecraftForge.EVENT_BUS.register(SophisticatedPolymorphCompat.class);
			}
			if (ModList.get().isLoaded("create")) {
				MinecraftForge.EVENT_BUS.register(BlueprintPolymorphCompat.class);
			}
			if (ModList.get().isLoaded("engineersdecor")) {
				modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(EdFurnacePolymorphCompat::register));
			}
		}
		// Immersive Paintings ([paintings]): every modded painting variant on its Datapacks page, built from the
		// installed jars as a hidden data pack (paintings/PaintingPack; immersive_paintings.md). Vanilla's come from
		// the pack's datapack.
		if (ModList.get().isLoaded("immersive_paintings")) {
			modEventBus.addListener(com.SaintAlfonzo.creativecompat.paintings.PaintingPack::add);
		}
		// Banner patterns on Bedspreads beds and Customizable Elytra wings for patterns those mods bundle no art for:
		// built from the installed jars as a hidden resource pack (banners/BannerPatternPack; creative_compat.md 6.3).
		if (FMLEnvironment.dist == Dist.CLIENT
				&& (ModList.get().isLoaded("bedspreads") || ModList.get().isLoaded("customizableelytra"))) {
			modEventBus.addListener(com.SaintAlfonzo.creativecompat.banners.BannerPatternPack::add);
		}
		// Dye and soap on placed blocks, the clicks Supplementaries has no hook for (dyeing/DyeClicks, dyeing.md 3)
		if (ModList.get().isLoaded("supplementaries")) {
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.dyeing.DyeClicks.class);
		}
		// Vine shearing ([vine_shearing]): shears stop modded vines and growing-plant tips growing.
		MinecraftForge.EVENT_BUS.register(VineShearing.class);
		// Quark monster boxes as vaults ([monster_box]): sneak-only breaking; the tick is mixin.MonsterBoxBlockEntityMixin.
		if (ModList.get().isLoaded("quark")) {
			MinecraftForge.EVENT_BUS.register(MonsterBoxVault.class);
		}
		// the item under the mouse or the mob looked at, shared in chat (plan_pet_overhaul.md PET-59)
		com.SaintAlfonzo.creativecompat.share.ShareChat.register();
		// the AFK test (misc-gameplay #11): its messages; the events are afk.AfkTests's own subscriber
		com.SaintAlfonzo.creativecompat.afk.AfkTests.register();
		if (FMLEnvironment.dist == Dist.CLIENT) com.SaintAlfonzo.creativecompat.client.ShareKeys.register(modEventBus);
		// MCA villagers: own inventory screen with clothing and armor slots, clothing drawn under armor (mob-and-block-tweaks #11)
		if (ModList.get().isLoaded("mca")) {
			com.SaintAlfonzo.creativecompat.villagers.VillagerInventoryMenus.register(modEventBus);
			if (FMLEnvironment.dist == Dist.CLIENT) com.SaintAlfonzo.creativecompat.client.VillagerClothesRender.register(modEventBus);
		}
		// the Book of Tips: which of its pages show, and its reloads (tooltips #29)
		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("patchouli")) {
			com.SaintAlfonzo.creativecompat.client.TipBook.register();
		}
		// tamed cats nap about half their idle time ([cats] sleepShare)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.cats.CatSleepGoal::onJoin);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.cats.CatSleepGoal::onSound);
		// and play with items on the ground ([cats] itemPlaySeconds)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.cats.CatItemPlayGoal::onJoin);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.cats.CatItemPlayGoal::onLevelTick);
		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("ftbchunks") && ModList.get().isLoaded("ftbteams")
				&& ModList.get().isLoaded("xaeroworldmap")) {
			com.SaintAlfonzo.creativecompat.claims.FtbClaims.register();
		}
		if (ModList.get().isLoaded("waystones")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.compat.WaystoneBreaking::onBreakSpeed);
		}
		// Pet cats (feature_writeup/cozy_cats.md 10): DI's Feather on a Stick hooks mobs for cats to attack ([cats]);
		// Cozy: no ancient fish trades (with Creative Delight's fish merge), no gender line in the collar tooltip while genders are off (the chat line and the DI / Cozy mode split
		// are mixins).
		if (ModList.get().isLoaded("domesticationinnovation")) {
			MinecraftForge.EVENT_BUS.register(CatFeather.class);
			// pet beds bring pets back whole (feature_writeup/plan_pet_overhaul.md)
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.pets.PetRevival.class);
			com.SaintAlfonzo.creativecompat.pets.MountBedBlock.register(modEventBus);
			// cats in wander mode or at play shed whiskers
			com.SaintAlfonzo.creativecompat.cats.CatWhiskers.register(modEventBus);
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.cats.CatWhiskers::onTick);
			// a hovered pet name in chat shows the pet and its stats
			com.SaintAlfonzo.creativecompat.pets.PetCard.register();
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.pets.PetCard::onLogout);
			if (FMLEnvironment.dist == Dist.CLIENT) {
				modEventBus.addListener(com.SaintAlfonzo.creativecompat.client.PetCardView::onFactories);
				MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativecompat.client.PetCardView::onLogout);
			}
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.pets.PetNet.class);
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.pets.PetLines.class);
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.pets.PetBonds.class);
			// wander only after a night in a pet bed, and the guard mode
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.pets.PetGuard.class);
			if (ModList.get().isLoaded("cozys_improved_cats")) {
				// the pet bed is the cat home, in place of Cozy's Cat Bed
				MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecompat.cats.CatHomes.class);
			}
		}
		if (ModList.get().isLoaded("cozys_improved_cats")) {
			// after Cozy's own listener (normal priority) has added its ancient fish trades. Only with Creative Delight,
			// whose item merge turns the ancient fish into vanilla fish; standalone, Cozy's trades stay
			// (creative-compat-publish #27, owner ruling N3)
			if (ModList.get().isLoaded("creativedelight")) {
				MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CozyCats::onTrades);
			}
			if (FMLEnvironment.dist == Dist.CLIENT) {
				MinecraftForge.EVENT_BUS.register(CozyCats.class);
			}
		}

		LOGGER.info("[creativecompat] loaded (config/{})", FILE);
	}

	private static void commonSetup(FMLCommonSetupEvent event) {
		// Glow berries and glow lichen in Supplementaries' flower box (checks Supplementaries itself).
		event.enqueueWork(PlantBoxModels::commonSetup);
		// Fans through a soapy sponge (dyeing #10)
		if (ModList.get().isLoaded("create") && ModList.get().isLoaded("supplementaries")) {
			event.enqueueWork(() -> com.SaintAlfonzo.creativecompat.compat.SoapyWashingType.register());
		}
	}

	/** Client half: MOD bus, client only. */
	@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class ClientModEvents {

		private ClientModEvents() {}

		@SubscribeEvent
		public static void onClientSetup(FMLClientSetupEvent event) {
			if (ModList.get().isLoaded("trashslot")) {
				TrashSlotCompat.register();
			}
			if (ModList.get().isLoaded("konkrete")) com.SaintAlfonzo.creativecompat.client.KonkreteLastScreen.register();
			if (ModList.get().isLoaded("mca")) {
				event.enqueueWork(() -> net.minecraft.client.gui.screens.MenuScreens.register(
						com.SaintAlfonzo.creativecompat.villagers.VillagerInventoryMenus.TYPE.get(),
						com.SaintAlfonzo.creativecompat.client.VillagerInventoryScreen::new));
			}
			if (ModList.get().isLoaded("curios") && ModList.get().isLoaded("domesticationinnovation")) {
				// a worn Wayward Lantern at the hip (plan_pet_overhaul.md PET-34)
				event.enqueueWork(com.SaintAlfonzo.creativecompat.client.WornLanternRenderer::register);
			}
			if (ModList.get().isLoaded("polymorph")) {
				CraftingMenuPolymorphClient.register();
				if (ModList.get().isLoaded("sophisticatedcore")) {
					SophisticatedPolymorphClient.register();
				}
				if (ModList.get().isLoaded("create")) {
					BlueprintPolymorphClient.register();
				}
				if (ModList.get().isLoaded("engineersdecor")) {
					EdFurnacePolymorphClient.register();
				}
			}
		}

	}
}
