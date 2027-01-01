package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.shared.GatedMixinPlugin;

import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mixin config plugin for creativecompat.mixins.json: the table form of the shared {@link GatedMixinPlugin}
 * (development/shared/mixinplugin). A mixin in {@link #NEEDS_MOD} applies when one of its mods is loaded; a mixin in
 * {@link #NEEDS_ALL} only when every one of its mods is (a target in one mod that calls code typed on another). Mixins
 * in neither table change vanilla behavior with no mod to gate them: each has an enable key in the {@code [mixins]}
 * table of creativecompat-common.toml ({@link MixinSwitches}, default on, read here as text at mixin time). End death
 * ({@code death.EndDeath}: GameRulesKeepScopeMixin, LivingEntityEndDeathMixin, ServerPlayerEndDeathMixin) has no such keys,
 * because one of the three without the others loses items; its switch is {@code [end_death] keepInventory}. The mixins
 * use SRG names, remap = false and creativeengineering$ member prefixes.
 */
public class CompatMixinPlugin extends GatedMixinPlugin {

	private static final List<String> SUPPLEMENTARIES = List.of("supplementaries");
	private static final List<String> HANDCRAFTED = List.of("handcrafted");
	private static final List<String> QUARK = List.of("quark");
	private static final List<String> TRASHSLOT = List.of("trashslot");
	private static final List<String> DOMESTICATION = List.of("domesticationinnovation");
	private static final List<String> COZY = List.of("cozys_improved_cats");
	private static final List<String> ORE_EXCAVATION = List.of("oreexcavation");
	private static final List<String> CLAIMS_ON_XAERO = List.of("ftbchunks", "ftbteams", "xaeroworldmap");
	private static final List<String> IMM_PTL = List.of("imm_ptl_core");

	private static final Map<String, List<String>> NEEDS_MOD = Map.ofEntries(
			Map.entry("HandcraftedItemHoldingSaveMixin", HANDCRAFTED),
			Map.entry("HandcraftedNightstandStorageMixin", HANDCRAFTED),
			Map.entry("HandcraftedNightstandUseMixin", HANDCRAFTED),
			// Create: Dreams & Desires jetpack tooltip null-level guard
			Map.entry("JetpackItemTooltipMixin", List.of("create_dd")),
			// a hung Crafting Blueprint crafts the recipe its icon shows (compat/BlueprintPolymorphCompat)
			Map.entry("BlueprintEntityRecipeMixin", List.of("create")),
			Map.entry("BlueprintOverlayRecipeMixin", List.of("create")),
			Map.entry("SupplementariesDyeBlocksMixin", SUPPLEMENTARIES),
			// soap gives the undyed look for color sets with no base (DF2, compat/UndyedLook)
			Map.entry("SupplementariesSoapUndyedMixin", SUPPLEMENTARIES),
			Map.entry("SupplementariesSoapRecipeUndyedMixin", SUPPLEMENTARIES),
			// flint and steel dispensing falls back to the earlier behavior, not a throw (DF1, misc-gameplay #4)
			Map.entry("TintedCampfiresDispenseMixin", List.of("tintedcampfires")),
			Map.entry("SupplementariesJarTileMixin", SUPPLEMENTARIES),
			Map.entry("SupplementariesJarItemTooltipMixin", SUPPLEMENTARIES),
			Map.entry("SupplementariesSackItemMixin", SUPPLEMENTARIES),
			Map.entry("SuppFlowerBoxPlantsMixin", SUPPLEMENTARIES),
			Map.entry("SupplementariesJarRendererMixin", SUPPLEMENTARIES),
			Map.entry("SupplementariesJarItemRendererMixin", SUPPLEMENTARIES),
			// Moonlight's ItemDisplayTile, used by the jar mixin
			Map.entry("ItemDisplayTileAccessor", List.of("moonlight")),
			// renamed soft fluids in saved jars and goblets (swap lists; creativedelight/members #2)
			Map.entry("SoftFluidRenameMixin", List.of("moonlight")),
			Map.entry("BotanistWorkbenchPotMixin", List.of("beautify")),
			// Nether / End crops grow only in their dimension (BotanyPotDimensionMixin, botany_pots.md 3)
			Map.entry("BotanyPotDimensionMixin", List.of("botanypots")),
			Map.entry("FramedFlowerPotUnframedMixin", List.of("framedblocks")),
			Map.entry("SiltPotSoilMixin", List.of("twigs")),
			// train hulls and boilers: hitboxes as wide as the model (compat/HullShapes, decor-and-framed-blocks #8)
			Map.entry("TrainHullShapeMixin", List.of("createdeco")),
			Map.entry("DecorBoilerShapeMixin", List.of("design_decor")),
			Map.entry("LargeBoilerStructureShapeMixin", List.of("design_decor")),
			Map.entry("WideBlockEdgeCollisionMixin", List.of("createdeco", "design_decor")),
			// Shocked: wire push, full Faraday set (Common effect/Shocked; plan_shocked_electrified.md)
			Map.entry("IeWirePushMixin", List.of("immersiveengineering")),
			Map.entry("IeWireBurnMixin", List.of("immersiveengineering")),
			Map.entry("IeFaradaySetMixin", List.of("immersiveengineering")),
			// JEI's multiblock pages on a client of a server, villager pages without a job site (fixes_compat.md 2.37, 2.38)
			Map.entry("IeClientTemplateMixin", List.of("immersiveengineering")),
			Map.entry("JerVillagerNoPoiMixin", List.of("jeresources")),
			Map.entry("PowerGridWirePushMixin", List.of("powergrid")),
			// cached villager sleeping flag behind Room For Two's bounding box hook (plan_load_tick_perf.md P3)
			Map.entry("VillagerSleepCacheMixin", List.of("roomfortwo")),
			Map.entry("QuarkSortingHandlerMixin", QUARK),
			Map.entry("QuarkCutVineSupportMixin", QUARK),
			// sharing in chat is ours (share/ShareChat): Quark's key and its unchecked packet do nothing
			Map.entry("QuarkItemSharingMixin", QUARK),
			Map.entry("QuarkShareMessageMixin", QUARK),
			Map.entry("MonsterBoxBlockEntityMixin", QUARK),
			// old placed paintings move to the creativecompat painting ids (namespace_move.md D-PAINT)
			Map.entry("ImmersivePaintingMotiveAliasMixin", List.of("immersive_paintings")),
			Map.entry("AnotherFurniturePlanterRenderMixin", List.of("another_furniture")),
			Map.entry("McaCombEyeColourMixin", List.of("mca")),
			Map.entry("McaVillagerSleepPoseMixin", List.of("mca")),
			// MCA's armor task moves armor out of storage and back, clothes in their own slots (temperature #124, mob-and-block-tweaks #11)
			Map.entry("McaArmorKeepsClothesMixin", List.of("mca")),
			Map.entry("McaButtonAccessMixin", List.of("mca")),
			Map.entry("McaInteractDataMixin", List.of("mca")),
			Map.entry("McaInteractReachMixin", List.of("mca")),
			Map.entry("McaVillagerAccessMixin", List.of("mca")),
			Map.entry("McaVillagerDropsMixin", List.of("mca")),
			// clothing goes along when a villager turns into a zombie and back (mob-and-block-tweaks #11)
			Map.entry("McaConvertClothesMixin", List.of("mca")),
			// Portable Wardrobe's keys do nothing outside a world (mod-integration #217)
			Map.entry("PortableWardrobeKeyMixin", List.of("portablewardrobe")),
			Map.entry("BedspreadsBannerPatternMixin", List.of("bedspreads")),
			Map.entry("CustomizableElytraBannerPatternMixin", List.of("customizableelytra")),
			// a closed JEI page does not hold the recipes of the load before a /reload (performance-and-server #48)
			Map.entry("KonkreteLastScreenAccessor", List.of("konkrete")),
			Map.entry("TrashSlotGuiHandlerMixin", TRASHSLOT),
			Map.entry("TrashSlotComponentMixin", TRASHSLOT),
			Map.entry("TrashSlotSaveStateAccessor", TRASHSLOT),
			// Item Trash Can: 27-slot delete-on-close screen, sneak keeps the filter (compat/TrashCanScreen)
			Map.entry("TrashCansItemCanUseMixin", List.of("trashcans")),
			Map.entry("EffectiveFlowingSplashMixin", List.of("effective_fg")),
			Map.entry("SoapColorInvoker", List.of("supplementaries")),
			// dye and soap on placed blocks (package dyeing)
			Map.entry("BlockStateSwapMixin", List.of("supplementaries")),
			Map.entry("SupplementariesSoapBehaviorMixin", List.of("supplementaries")),
			Map.entry("CreateBeltNoWaterWashMixin", List.of("create")),
			Map.entry("CcTurtleNoWaterWashMixin", List.of("computercraft")),
			Map.entry("RailsBufferColorAccessor", List.of("railways")),
			Map.entry("RailsHeadstockColorAccessor", List.of("railways")),
			Map.entry("LcTraderItemAccessor", List.of("lightmanscurrency")),
			Map.entry("AltimeterModelCacheAccessor", List.of("supplementaries")),
			Map.entry("BellowsSoapyAirMixin", List.of("supplementaries")),
			Map.entry("CreateFanSoapyAirMixin", List.of("create", "supplementaries")),
			Map.entry("FlowingSplashSpeedMixin", List.of("effective_fg")),
			Map.entry("DhCloudHeightMixin", List.of("distanthorizons")),
			Map.entry("DhNoGenerationMixin", List.of("distanthorizons")),
			Map.entry("DhIgnoredDimensionMixin", List.of("distanthorizons")),
			Map.entry("DhStoredTerrainMixin", List.of("distanthorizons")),
			Map.entry("DhServerPlayerStateMixin", List.of("distanthorizons")),
			Map.entry("DhSessionConfigAccessor", List.of("distanthorizons")),
			Map.entry("DhNetRequestTaskAccessor", List.of("distanthorizons")),
			Map.entry("DhRemoteAnswerMixin", List.of("distanthorizons")),
			Map.entry("DhRemoteQueueMixin", List.of("distanthorizons")),
			Map.entry("DhBlitVertexStateMixin", List.of("distanthorizons")),
			Map.entry("DhPortalAreaVertexStateMixin", List.of("distanthorizons", "imm_ptl_core")),
			Map.entry("DhPortalPassMixin", List.of("distanthorizons", "imm_ptl_core")),
			Map.entry("DhPortalScreenVertexStateMixin", List.of("distanthorizons", "imm_ptl_core")),
			Map.entry("XaeroAtlasColourMixin", List.of("xaeroworldmap")),
			// Hats worn in the pack's Curios Face slot drawn like the head slot (curios_slots.md)
			Map.entry("SimpleHatsFaceSlotMixin", List.of("simplehats")),
			// Attributes tab (nested in Fruits Delight) on the Engineer's wood panel (client/WoodPanel)
			Map.entry("L2TextScreenPanelMixin", List.of("l2library")),
			Map.entry("L2AttributeScreenMixin", List.of("l2library")),
			// Feather on a Stick as a cat command (cats.CatFeather); the FishingHook ones check FeatherEntity
			Map.entry("DiFeatherEntityMixin", DOMESTICATION),
			// pet beds revive whole pets (pets.PetRevival)
			Map.entry("DiPetDeathMixin", DOMESTICATION),
			// the list of waystones fills more of the screen
			Map.entry("WaystoneListHeightMixin", List.of("waystones")),
			// wander after the first night in a pet bed, and the guard mode (pets.PetGuard)
			Map.entry("DiDrumCommandMixin", DOMESTICATION),
			Map.entry("FollowOwnerGuardMixin", DOMESTICATION),
			Map.entry("TamableTameMixin", DOMESTICATION),
			Map.entry("DiPetBedRevivalMixin", DOMESTICATION),
			Map.entry("DiPetBedRemovedMixin", DOMESTICATION),
			// the Wayward Lantern's net (pets.PetNet)
			Map.entry("DiLanternMixin", DOMESTICATION),
			Map.entry("PetCardHoverMixin", DOMESTICATION),
			Map.entry("DiNoLanternRequestMixin", DOMESTICATION),
			Map.entry("FishingHookFeatherPullMixin", DOMESTICATION),
			// Cozy's Improved Cats (cats.CozyCats)
			Map.entry("CozyMessageGenderMixin", COZY),
			Map.entry("CozyWitchlingGiftMixin", COZY),
			Map.entry("CozyHomeNapMixin", COZY),
			// food, forgiveness, Yarn Ball and Dreamer fixes (cats.CatCare)
			Map.entry("CozyRecoveryInvoker", COZY),
			Map.entry("CozyRecoveryItemsMixin", COZY),
			Map.entry("CozyInteractionMixin", COZY),
			Map.entry("CozyCatEntityMixin", COZY),
			Map.entry("CozyDreamerBottlesMixin", COZY),
			Map.entry("CozyFetchHungryMixin", COZY),
			Map.entry("CozyYarnThrowMixin", COZY),
			// vanilla cat -> Cozy cat swap deferred out of the entity load (server-stability #8, SF-D13)
			Map.entry("CozyCatReplaceDeferMixin", COZY),
			// Alex's Mobs giant squid never flees cachalot whales (it fights them, mobs/SquidsAndWhales)
			Map.entry("AmGiantSquidAvoidWhalesMixin", List.of("alexsmobs")),
			// Alex's Mobs' costly searches run less often (mobs/tweaks #17)
			Map.entry("AmCaravanCooldownMixin", List.of("alexsmobs")),
			Map.entry("AmSearchRangeMixin", List.of("alexsmobs")),
			Map.entry("AmSugarGliderWallMixin", List.of("alexsmobs")),
			Map.entry("AmPupfishSearchMixin", List.of("alexsmobs")),
			// honey and every sugar fill the hummingbird feeder (mobs/FeederFood)
			Map.entry("AmHummingbirdFeederMixin", List.of("alexsmobs")),
			// Alex's Mobs Fleet-Footed fix, from Raspberry Pie (W2-3); also needs its target's members (fleetFootedMatches)
			Map.entry("FleetFootedMixin", List.of("alexsmobs")),
			// Rare Ice from world generation only: no hand insertion into ice (melting.md)
			Map.entry("RareIceNoInsertMixin", List.of("rare_ice")),
			// Ore Excavation undo rules (excavation/)
			// a bleed-out death keeps its attacker (revive/BleedOut)
			Map.entry("NumaReviveBleedOutMixin", List.of("numarevive")),
			// structure siege weapons fire (compat/SiegeFuse)
			Map.entry("SiegeRedstoneFuseMixin", List.of("blocky_siege")),
			Map.entry("SiegeUseFuseMixin", List.of("blocky_siege")),
			// Sky mobs spawn only in loaded chunks (compat/ReadyChunks, performance-and-server #40)
			Map.entry("CloudStorageSkySpawnMixin", List.of("cloudstorage")),
			Map.entry("McaSpawnQueueMixin", List.of("mca")),
			Map.entry("OreExcavationBlockHistoryMixin", ORE_EXCAVATION),
			Map.entry("OreExcavationCommandUndoMixin", ORE_EXCAVATION),
			Map.entry("OreExcavationHistoryMixin", ORE_EXCAVATION),
			Map.entry("OreExcavationMiningAgentMixin", ORE_EXCAVATION),
			Map.entry("OreExcavationSchedulerMixin", ORE_EXCAVATION),
			// Portal changes (plan_portal_changes.md): gun portal despawn, opaque gun portals, mirror glass, mirror
			// limits and portal fog
			Map.entry("PortalGunHeartbeatMixin", List.of("portalgun")),
			Map.entry("PortalGunPortalInvoker", List.of("portalgun")),
			Map.entry("PortalGunRendererOpaqueMixin", List.of("portalgun")),
			Map.entry("IPMirrorGlassMixin", IMM_PTL),
			// Lift after any IP teleport only on floor exits (plan_portal_gun.md 3, plan_bugfix_1114.md 4.1)
			Map.entry("IPExitLiftMixin", IMM_PTL),
			Map.entry("IPPortalRenderingAccessor", IMM_PTL),
			Map.entry("IPPortalRenderLimitsMixin", IMM_PTL),
			Map.entry("IPPortalFogMixin", IMM_PTL),
			// the AFK test keeps one chunk loader (misc-gameplay #11)
			Map.entry("IPAfkChunkLoaderMixin", IMM_PTL),
			// closed Nether portal view (tnt-and-portal #42, portals/NetherPortalView)
			Map.entry("IPNetherOverlayMixin", IMM_PTL),
			Map.entry("IPNetherClickMixin", IMM_PTL),
			Map.entry("IPNetherLoadMixin", IMM_PTL),
			// Corpse decay, wither look and live equipment (corpse/, plan_corpses.md 3.1)
			Map.entry("CorpseDecayMixin", List.of("corpse")),
			Map.entry("CorpseNameMixin", List.of("corpse")),
			// no empty corpse for a player who keeps everything (death/EndDeath)
			Map.entry("CorpseEndDeathMixin", List.of("corpse")),
			Map.entry("CorpseRendererMixin", List.of("corpse")),
			// Frozen corpses rise as a bare stray (corpse/FrozenCorpses, snow drifts biomes #21)
			Map.entry("StrayBareMixin", List.of("corpse")),
			Map.entry("StrayBareSaveMixin", List.of("corpse")),
			Map.entry("StrayClothingBareMixin", List.of("corpse")),
			// Corpse screen sections: cosmetic armor and curio slots, Additional Items without them (plan_corpses.md 3.6)
			Map.entry("CorpseInventoryContainerMixin", List.of("corpse")),
			Map.entry("CorpseContainerBaseMixin", List.of("corpse")),
			Map.entry("CorpseAdditionalContainerMixin", List.of("corpse")),
			Map.entry("CorpseGuisMixin", List.of("corpse")),
			Map.entry("CorpseScreenMixin", List.of("corpse")),
			Map.entry("CorpseInventoryScreenMixin", List.of("corpse")),
			// interface mixins (JEI, tooltips, GUI titles, toasts, effect icons)
			Map.entry("SubMenuConfigScreenMixin", List.of("create")),
			Map.entry("JeiRecipeGuiLogicMixin", List.of("jei")),
			Map.entry("JeiMissingSlotsErrorAccessor", List.of("jei")),
			Map.entry("JeiRecipeLayoutTooltipMixin", List.of("jei")),
			Map.entry("JeiFluidTankScaleMixin", List.of("jei")),
			Map.entry("JeiRecipesGuiTooltipMixin", List.of("jei")),
			Map.entry("JeiIngredientFilterAccessor", List.of("jei")),
			Map.entry("JeiIngredientFilterMixin", List.of("jei")),
			Map.entry("JeiStarterMixin", List.of("jei")),
			Map.entry("JeiListElementInfoMixin", List.of("jei")),
			// @mca, @ie and the like in the mod search (compat/jei/ModShortcuts)
			Map.entry("JeiPrefixParserMixin", List.of("jei")),
			Map.entry("JeiPluginCallerMixin", List.of("jei")),
			Map.entry("JeiIngredientManagerMixin", List.of("jei")),
			Map.entry("ArmorTrimsJeiMixin", List.of("armor_trims", "jei")),
			Map.entry("LCEasyScreenHelperMixin", List.of("lightmanscurrency")),
			Map.entry("LCEasyGuiGraphicsMixin", List.of("lightmanscurrency")),
			Map.entry("IcebergTitleBreakMixin", List.of("legendarytooltips")),
			Map.entry("PrettyPipesTerminalTooltipMixin", List.of("prettypipes")),
			Map.entry("FtbTooltipListAccessor", List.of("ftblibrary")),
			Map.entry("WardrobeBackpackItemMixin", List.of("wardrobe")),
			Map.entry("WardrobeBackpackBlockMixin", List.of("wardrobe")),
			Map.entry("WardrobeBackpackSlotMixin", List.of("wardrobe")),
			Map.entry("WardrobeBackpackItemHandlerMixin", List.of("wardrobe")),
			Map.entry("WardrobeBackpackBlockEntityMixin", List.of("wardrobe")),
			Map.entry("WardrobeBackpackTooltipMixin", List.of("wardrobe")),
			// contents kept through a creative menu move on a server (storage/ShareTagContents, storage-and-item-loss #23)
			Map.entry("WardrobeBackpackContentsMixin", List.of("wardrobe")),
			Map.entry("IeItemContentsMixin", List.of("immersiveengineering")),
			Map.entry("CreativeSlotContentsMixin", List.of("supplementaries", "nock_enough_arrows", "immersiveengineering", "wardrobe")),
			Map.entry("FtbLeaderboardMixin", List.of("ftbessentials")),
			Map.entry("FtbGuiHelperMixin", List.of("ftblibrary")),
			Map.entry("FtbScreenWrapperTooltipMixin", List.of("ftblibrary")),
			Map.entry("FtbMenuScreenWrapperTooltipMixin", List.of("ftblibrary")),
			Map.entry("FtbItemTaskTooltipMixin", List.of("ftbquests")),
			Map.entry("FtbQuestDescriptionTooltipMixin", List.of("ftbquests")),
			Map.entry("WaresAgreementTooltipMixin", List.of("wares")),
			Map.entry("PatchouliBookTooltipMixin", List.of("patchouli")),
			Map.entry("AeBaseScreenTooltipMixin", List.of("ae2")),
			Map.entry("AeTableRendererTooltipMixin", List.of("ae2")),
			Map.entry("AePatternEncodingTooltipMixin", List.of("ae2")),
			Map.entry("AeGuideItemTooltipMixin", List.of("ae2")),
			Map.entry("JeedEffectInfoMixin", List.of("jeed")),
			Map.entry("JeedEffectRendererMixin", List.of("jeed")),
			// a taller effect page, one slot for a long provider list (compat/jei/EffectPages)
			Map.entry("JeedEffectPageMixin", List.of("jeed")),
			Map.entry("JeedPageTextMixin", List.of("jeed")),
			Map.entry("JeedEffectCategoryMixin", List.of("jeed")));

	private static final List<String> POLYMORPH_SOPHISTICATED = List.of("polymorph", "sophisticatedcore");

	/**
	 * Tested version range of every gated mod: outside it the mod's mixins are skipped with one warning instead of
	 * crashing the boot (mixins with require = 1, shadows and accessors fail hard on a changed target). Lower bound =
	 * the tested jar, upper bound = its next minor version (publish_readiness.md PR-CP-05).
	 */
	private static final Map<String, String> MOD_RANGE = Map.ofEntries(
			Map.entry("jei", com.SaintAlfonzo.creativecompat.compat.jei.JeiGate.RANGE),
			Map.entry("jeed", "[1.19.2-2.1.4,1.19.2-2.2)"),
			Map.entry("create", "[0.5.1.i,0.5.2)"),
			Map.entry("lightmanscurrency", "[1.19.2-2.2.1.3g,1.19.2-2.3)"),
			Map.entry("patchouli", "[1.19.2-77,1.19.3)"),
			Map.entry("ftblibrary", "[1902.4.1-build.236,1902.5)"),
			Map.entry("ftbquests", "[1902.5.10-build.497,1902.6)"),
			Map.entry("prettypipes", "[1.13.6,1.14)"),
			Map.entry("wares", "[1.2.9,1.3)"),
			Map.entry("ae2", "[12.9.12,12.10)"),
			Map.entry("legendarytooltips", "[1.4.0,1.5)"),
			Map.entry("handcrafted", "[2.0.6,2.1)"),
			Map.entry("create_dd", "[1.2c.Beta,1.3)"),
			Map.entry("supplementaries", "[1.19.2-2.4.20,1.19.2-2.5)"),
			Map.entry("moonlight", "[1.19.2-2.3.7,1.19.2-2.4)"),
			Map.entry("itemphysic", "[1.6.7,1.7)"),
			Map.entry("beautify", "[1.4.3,1.5)"),
			Map.entry("botanypots", "[9.0.44,9.1)"),
			Map.entry("framedblocks", "[6.8.6,6.9)"),
			Map.entry("twigs", "[1.19.2-3.0.1,1.19.2-3.1)"),
			Map.entry("immersiveengineering", "[1.19.2-9.2.4-170,1.19.2-9.3)"),
			Map.entry("immersive_weathering", "[1.19.2-1.2.10,1.19.2-1.3)"),
			Map.entry("mca", "[7.5.20+1.19.2,7.6)"),
			Map.entry("portablewardrobe", "[1.0.2,1.1)"),
			Map.entry("quark", "[3.4-418,3.5)"),
			Map.entry("immersive_paintings", "[0.6.7+1.19.2,0.7)"),
			Map.entry("another_furniture", "[1.19.2-2.1.4,1.19.2-2.2)"),
			Map.entry("bedspreads", "[6.0.0+1.19.2,6.1)"),
			Map.entry("customizableelytra", "[1.19.0-1.7.4,1.19.0-1.8)"),
			Map.entry("l2library", "[1.9.7,1.10)"),
			Map.entry("trashslot", "[12.1.0,12.2)"),
			Map.entry("trashcans", "[1.0.18,1.1)"),
			Map.entry("distanthorizons", "[3.4.1,3.5)"),
			Map.entry("effective_fg", "[1.3.4,1.4)"),
			Map.entry("xaeroworldmap", "[1.40.11,1.41)"),
			Map.entry("simplehats", "[1.19.2-0.3.2,1.19.2-0.4)"),
			Map.entry("domesticationinnovation", "[1.6.1,1.7)"),
			Map.entry("waystones", "[11.4.2,11.5)"),
			Map.entry("ftbchunks", "[1902.4.7-build.420,1902.5)"),
			Map.entry("wardrobe", "[1.0.3,1.1)"),
			Map.entry("ftbessentials", "[1902.3.5-build.120,1902.4)"),
			Map.entry("ftbteams", "[1902.2.14-build.123,1902.3)"),
			Map.entry("cozys_improved_cats", "[2.1.0,2.2)"),
			Map.entry("alexsmobs", "[1.21.1,1.22)"),
			Map.entry("oreexcavation", "[1.11.166,1.12)"),
			Map.entry("blockrunner", "[4.2.2,4.3)"),
			Map.entry("botania", "[1.19.2-440.2-FORGE,1.19.2-441)"),
			Map.entry("copycats", "[2.2.2+mc.1.19.2-forge,2.3)"),
			Map.entry("portalgun", "[5.0.0,5.1)"),
			Map.entry("imm_ptl_core", "[2.3.7,2.4)"),
			Map.entry("corpsecurioscompat", "[2.2.2,2.3)"),
			Map.entry("cosmeticarmorreworked", "[1.19.2-v1a,1.19.2-v2)"),
			Map.entry("elytraslot", "[6.1.2,6.2)"),
			Map.entry("corpse", "[1.19.2-1.0.17,1.19.2-1.1)"),
			Map.entry("curios", "[1.19.2-5.1.6.4,1.19.2-5.2)"),
			Map.entry("breezy", "[1.0.8,1.1)"),
			Map.entry("polymorph", "[0.46.6+1.19.2,0.47)"),
			Map.entry("sophisticatedbackpacks", "[1.19.2-3.20.2.1035,1.19.2-3.21)"),
			Map.entry("sophisticatedcore", "[1.19.2-0.6.4.730,1.19.2-0.7)"),
			Map.entry("geckolib3", "[3.1.40,3.2)"),
			Map.entry("immediatelyfast", "[1.4.0+1.19.2,1.5)"),
			Map.entry("snowrealmagic", "[6.5.4,6.6)"));

	/**
	 * Fix mixins written against one exact jar: applied only at these versions, since a newer jar may carry the upstream
	 * fix the mixin would undo (publish_readiness.md PR-CP-06). The only {@code @Overwrite}: Breezy 1.0.8's wind data
	 * for Supplementaries 2.4.20.
	 */
	private static final Map<String, Map<String, String>> EXACT = Map.of(
			"SupplementariesBreezyCompatMixin", Map.of("supplementaries", "[1.19.2-2.4.20]", "breezy", "[1.0.8]"));

	/** Every listed mod must be loaded. */
	private static final Map<String, List<String>> NEEDS_ALL = Map.ofEntries(
			// the two mods' own dye clicks, off because dyeing.WorldDye does it through Supplementaries
			Map.entry("CreateNoFreeDyeMixin", List.of("create", "supplementaries")),
			Map.entry("CreateSailDyeMixin", List.of("create", "supplementaries")),
			Map.entry("TintedCampfiresNoOwnDyeMixin", List.of("tintedcampfires", "supplementaries")),
			// FTB Chunks' claims on Xaero's World Map (claims.FtbClaims, typed on all three)
			Map.entry("FtbChunksClaimsMixin", CLAIMS_ON_XAERO),
			Map.entry("XaeroHighlighterRegistryMixin", CLAIMS_ON_XAERO),
			Map.entry("XaeroClaimOptionsMixin", CLAIMS_ON_XAERO),
			// Supplementaries' Breezy integration class, only used when Breezy is there too
			Map.entry("SupplementariesBreezyCompatMixin", List.of("supplementaries", "breezy")),
			// Sophisticated targets calling SophisticatedPolymorphCompat (typed on sophisticatedcore) for Polymorph
			Map.entry("SophisticatedCraftingPolymorphMixin", POLYMORPH_SOPHISTICATED),
			Map.entry("SophisticatedUpgradeOpenMixin", POLYMORPH_SOPHISTICATED),
			// Polymorph target calling SophisticatedPolymorphCompat (instanceof StorageContainerMenuBase)
			Map.entry("PolymorphRecipeSelectionPacketMixin", POLYMORPH_SOPHISTICATED),
			Map.entry("IECraftingTablePolymorphMixin", List.of("polymorph", "immersiveengineering")),
			// IE's recycling recipes filled while KubeJS holds a /reload's empty tag view (engineering-recipes #6)
			Map.entry("IeArcRecyclingTagsMixin", List.of("immersiveengineering", "kubejs")),
			// Skips DI's three-mode click on Cozy cats only; nothing to do without both
			Map.entry("CatCozyCommandMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			// DI's follow, stay and wander command of a Cozy cat, read off Cozy's mode
			Map.entry("CozyCatDiCommandMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			// No new Cat Collars: DI's pet beds revive cats
			Map.entry("CozyNoNewCollarMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			// the guide's own pages: pet beds in place of cat beds and collars, no ancient fish (cats.CatGuide)
			Map.entry("CozyGuidebookMixin", List.of("cozys_improved_cats", "domesticationinnovation", "creativedelight")),
			// DI's pet bed is the cat home (cats.CatHomes)
			Map.entry("CozyPetBedHomeMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			Map.entry("CozyTrainingStringBedMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			Map.entry("CozyPetBedPathMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			// Cozy's home goal calls cats.CatFeather, which uses DI's FeatherEntity (publish_readiness.md PR-CP-07)
			Map.entry("CozyHomeGoalFeatherMixin", List.of("domesticationinnovation", "cozys_improved_cats")),
			// WTHIT's item-tooltip mod name is dropped only when Mod Name Tooltip adds it (one line, ui/tooltips)
			Map.entry("WthitGoggleLinesMixin", List.of("wthit", "create")),
			Map.entry("WthitItemModNameMixin", List.of("wthit", "modnametooltip")),
			Map.entry("PrettyPipesCraftingTerminalPolymorphMixin", List.of("polymorph", "prettypipes")),
			// Polymorph in Engineer's Decor's two furnaces and Create's Crafting Blueprint (storage-and-item-loss #5)
			Map.entry("EdFurnacePolymorphMixin", List.of("polymorph", "engineersdecor")),
			Map.entry("EdFurnaceMenuPolymorphMixin", List.of("polymorph", "engineersdecor")),
			Map.entry("BlueprintMenuPolymorphMixin", List.of("polymorph", "create")),
			// Create's breaker target, Quark's monster box
			Map.entry("CreateBreakerMonsterBoxMixin", List.of("create", "quark")),
			// Immersive Weathering's azalea flowers place Twigs' azalea flowers block (item_merges.md 2.21)
			Map.entry("IwAzaleaFlowersPlaceMixin", List.of("immersive_weathering", "twigs")),
			// Immersive Weathering's icicle item places Frostbitten Backport's 26.4 icicle too (FB-5, temperature #31)
			Map.entry("IwIciclePlaceMixin", List.of("immersive_weathering", "frostbittenbackport")),
			// the pack icicle is a weapon (CS-82, CS-89, temperature #85)
			Map.entry("IwIcicleWeaponMixin", List.of("immersive_weathering")),
			// the thick icicle's attached base (CS-88, temperature #87); its art is Frostbitten Backport's collar
			Map.entry("IwIcicleBaseStateMixin", List.of("immersive_weathering", "frostbittenbackport")),
			Map.entry("IwIcicleBaseMixin", List.of("immersive_weathering", "frostbittenbackport")),
			// Immersive Weathering's thin ice holds its water over air (crevasse lids, CS-92, biomes #26)
			Map.entry("IwThinIceNoSpillMixin", List.of("immersive_weathering")),
			// broken thin ice turns to water only beside 2 water sources, otherwise air (CS-153, biomes #26)
			Map.entry("IwThinIceBreakMixin", List.of("immersive_weathering")),
			// mined thin ice: IceBlock.playerDestroy places no second water source (FBB-41, biomes #26)
			Map.entry("IwThinIceDestroyMixin", List.of("immersive_weathering")),
			// Transfer Items returns curios to their recorded slots (corpse/CorpseCurios, plan_corpses.md 3.6 item 4)
			Map.entry("CorpseTransferMessageMixin", List.of("corpse", "curios")),
			Map.entry("BackpackHeldSlotMixin", List.of("sophisticatedbackpacks", "sophisticatedcore")),
			Map.entry("CosArmorQuickMoveMixin", List.of("cosmeticarmorreworked")),
			// cosmetic Curios items in cosmetic armor slots and on armor stands (compat/CosmeticFit)
			Map.entry("CosArmorSlotFitMixin", List.of("cosmeticarmorreworked", "curios")),
			Map.entry("ArmorStandCosmeticMixin", List.of("curios")),
			Map.entry("CustomHeadCosmeticMixin", List.of("curios")),
			Map.entry("CorpseCuriosCompatLayoutMixin", List.of("corpse", "corpsecurioscompat", "curios")),
			// Worn elytra stay in their Curios slot and follow its eye button (compat/ElytraOwnSlot)
			Map.entry("ElytraSlotCanEquipMixin", List.of("elytraslot", "curios")),
			Map.entry("CustomizableElytraCanEquipMixin", List.of("customizableelytra", "curios")),
			Map.entry("CustomizableElytraRenderToggleMixin", List.of("customizableelytra", "curios")),
			// GeckoLib item in the hotbar flushing ImmediatelyFast's HUD item batch (plan_portal_gun.md 2)
			Map.entry("GeckoItemHudBatchMixin", List.of("geckolib3", "immediatelyfast")));

	/** True when {@code modId} is loaded at a version in {@code spec}; a loaded jar at another version logs once. */
	private static boolean exactOn(String mixin, String modId, String spec) {
		net.minecraftforge.fml.loading.moddiscovery.ModFileInfo file =
				net.minecraftforge.fml.loading.LoadingModList.get().getModFileById(modId);
		if (file == null) return false;
		org.apache.maven.artifact.versioning.ArtifactVersion have = file.getMods().stream()
				.filter(m -> m.getModId().equals(modId)).findFirst().orElse(file.getMods().get(0)).getVersion();
		if (inRange(spec, have)) return true;
		LOGGER.warn("[creativecompat] {} {} is not {}: {} is off (check the fix against the new jar)", modId, have, spec, mixin);
		return false;
	}

	public CompatMixinPlugin() {
		super("[creativecompat]", NEEDS_MOD, MOD_RANGE);
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(CompatMixinPlugin.class);

	/** Mixins switched off in [mixins], read once from the config file. */
	private Set<String> switchedOff;

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		String name = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
		if (MixinSwitches.MIXINS.containsKey(name)) {
			if (switchedOff == null) {
				switchedOff = MixinSwitches.off(FMLPaths.CONFIGDIR.get().resolve("creativecompat-common.toml"));
				if (!switchedOff.isEmpty()) LOGGER.info("[creativecompat] mixins switched off in [mixins]: {}", switchedOff);
			}
			if (switchedOff.contains(name)) return false;
		}
		Map<String, String> exact = EXACT.get(name);
		if (exact != null && !exact.entrySet().stream().allMatch(e -> exactOn(name, e.getKey(), e.getValue()))) return false;
		List<String> all = NEEDS_ALL.get(name);
		if (all != null) return all.stream().allMatch(this::modOn);
		if (!super.shouldApplyMixin(targetClassName, mixinClassName)) return false;
		if (name.equals("FleetFootedMixin")) return fleetFootedMatches(targetClassName);
		return true;
	}

	private static final String LIVING_INT = "(Lnet/minecraft/world/entity/LivingEntity;I)V";

	/**
	 * Fleet-Footed fix (from Raspberry Pie, plan_rp_standalone.md P6): EffectFleetFooted (Alex's Mobs 1.21.1, the
	 * version tested) must have the int field {@code lastDuration} (shadowed; written by its isDurationEffectTick) and
	 * applyEffectTick(LivingEntity, int) (SRG {@code m_6742_}, the injection point). Anything else, including an
	 * unreadable class, skips the fix with one warning instead of failing the mixin config.
	 */
	private static boolean fleetFootedMatches(String targetClassName) {
		List<String> missing = new java.util.ArrayList<>();
		try {
			org.objectweb.asm.tree.ClassNode node = org.spongepowered.asm.service.MixinService.getService()
					.getBytecodeProvider().getClassNode(targetClassName);
			if (node.fields == null || node.fields.stream().noneMatch(f -> f.name.equals("lastDuration") && f.desc.equals("I"))) {
				missing.add("int field lastDuration");
			}
			if (node.methods == null || node.methods.stream().noneMatch(m -> (m.name.equals("m_6742_") || m.name.equals("applyEffectTick")) && m.desc.equals(LIVING_INT))) {
				missing.add("applyEffectTick(LivingEntity, int) (m_6742_)");
			}
		} catch (Throwable t) {
			missing.add("the class itself (" + t + ")");
		}
		if (missing.isEmpty()) return true;
		LOGGER.warn("[creativecompat] Alex's Mobs {} lacks {}: the Fleet-Footed fix is off (tested with Alex's Mobs 1.21.1)",
				targetClassName, String.join(", ", missing));
		return false;
	}
}
