// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.compat;

import com.SaintAlfonzo.creativeelements.shared.GatedMixinPlugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mixin config plugin for creativeelements.mixins.json: the table form of the shared {@link GatedMixinPlugin}
 * (development/shared/mixinplugin). The rows moved here from Creative Compat's CompatMixinPlugin with
 * their mixins (creative-split #1). A mixin in {@link #NEEDS_MOD} applies when one of its mods is loaded; a mixin in
 * {@link #NEEDS_ALL} only when every one of its mods is. Mixins in neither table change vanilla behavior with no mod to
 * gate them: each has an enable key in the {@code [mixins]} table of creativeelements-common.toml
 * ({@link ElementsMixinSwitches}, default on, read here as text at mixin time). Until that file exists (the first start
 * after the split) the same keys are read from creativecompat-common.toml, where they were before. The mixins use SRG
 * names, remap = false and creativeengineering$ / creativecompat$ member prefixes (unchanged by the move).
 */
public class ElementsMixinPlugin extends GatedMixinPlugin {

	private static final List<String> SUPPLEMENTARIES = List.of("supplementaries");
	private static final List<String> QUARK = List.of("quark");
	private static final List<String> BLOCKRUNNER = List.of("blockrunner");
	private static final List<String> SRM = List.of("snowrealmagic");
	private static final List<String> GRAVITY = List.of("create_gravity");

	private static final Map<String, List<String>> NEEDS_MOD = Map.ofEntries(
			Map.entry("ItemPhysicServerMixin", List.of("itemphysic")),
			Map.entry("CampfireItemBurnMixin", List.of("itemphysic")),
			Map.entry("CampfireCookTickMixin", List.of("itemphysic")),
			// falling and stacking layers, bamboo leaf drops (surface/FallingLayers, BambooLeafDrops; G7.5, G7.9)
			Map.entry("TwigsBambooLeavesMixin", List.of("twigs")),
			Map.entry("BambooLeafDropMixin", List.of("twigs")),
			Map.entry("IeSawdustFallMixin", List.of("immersiveengineering")),
			Map.entry("SuppFodderFallMixin", SUPPLEMENTARIES),
			// surface layers stand on their visible top (surface/SurfaceLayers)
			Map.entry("IwLayerCollisionMixin", List.of("immersive_weathering")),
			Map.entry("SuppAshCollisionMixin", SUPPLEMENTARIES),
			Map.entry("IeSawdustCollisionMixin", List.of("immersiveengineering")),
			// layer rules: replacing, full fall damage, 9th layer to the full block (surface/SurfaceLayers)
			Map.entry("IwLayerRulesMixin", List.of("immersive_weathering")),
			Map.entry("IwSandLayerFallMixin", List.of("immersive_weathering")),
			Map.entry("IwLeafPileReplaceMixin", List.of("immersive_weathering")),
			Map.entry("SuppAshRulesMixin", SUPPLEMENTARIES),
			// MCA villagers avoid deep leaf piles (surface/LeafThorns, G7.14)
			Map.entry("McaLeafPilePathMixin", List.of("mca")),
			// Create fan washing wets players (temperature/Wetness, row temperature #13)
			Map.entry("CreateWashingWetMixin", List.of("create")),
			// Create: Gravity low gravity and the dedicated server start fix, from Creative Common (wave 2 carve, W2-4);
			// the ItemPhysic tie needs Create: Gravity too (NEEDS_ALL)
			Map.entry("CreateGravityServerStartMixin", GRAVITY),
			Map.entry("CreateGravityConfigAccessor", GRAVITY),
			Map.entry("LowGravityPullMixin", GRAVITY),
			Map.entry("LowGravitySlowPullMixin", GRAVITY),
			Map.entry("LowGravityArrowMixin", GRAVITY),
			Map.entry("LowGravityLlamaSpitMixin", GRAVITY),
			Map.entry("LowGravityBoatMixin", GRAVITY),
			Map.entry("LowGravityThrowableMixin", GRAVITY),
			// melting, from Creative Common: Rare Ice's own light melting. No MOD_RANGE row: the jar's mods.toml version
			// is ${file.jarVersion} with no Implementation-Version, and the redirect is require = 0, so any loaded Rare
			// Ice keeps it (SQ-MELT-09)
			Map.entry("RareIceLightMeltMixin", List.of("rare_ice")),
			// Snow! Real Magic fold-in (snow_real_magic.md 4, rulings R6, R16, R17): magma vs its snowfall and no SRM ice
			// melt, walk-through for its snowy plant, one pack grass spread tick
			Map.entry("SrmWorldTickMixin", SRM),
			// Serene Seasons ends thunder in winter; storm snow needs it (mod-integration #128)
			Map.entry("SereneSeasonsWinterThunderMixin", List.of("sereneseasons")),
			// rain or snow (temperature/Precipitation, CS-197): Serene Seasons' temperature and Creative Calendar's precipitationAt
			Map.entry("SereneSeasonsPrecipitationMixin", List.of("sereneseasons")),
			Map.entry("CalendarPrecipitationMixin", List.of("creativecalendar")),
			Map.entry("SrmSnowCollisionMixin", SRM),
			Map.entry("SrmGrassSpreadMixin", SRM),
			// part B (snow_real_magic.md 4c, R10 to R13, R18, R19): scoops, look off, salt guards, blizzards, ice chance,
			// drip sides
			Map.entry("SrmUseMixin", SRM),
			Map.entry("SrmHooksMixin", SRM),
			Map.entry("SrmFallingSnowMixin", SRM),
			Map.entry("SrmGameruleDefaultsMixin", SRM),
			Map.entry("SrmSnowPlaceLookMixin", SRM),
			Map.entry("SrmLookOptionsMixin", SRM),
			Map.entry("SrmLookSaveMixin", SRM),
			Map.entry("SrmRenderMixin", SRM),
			Map.entry("SrmHeldLayersMixin", SRM),
			Map.entry("SrmSlabShapeMixin", SRM),
			Map.entry("SrmStairsMixin", SRM),
			// BlockRunner surfaces (surface/)
			Map.entry("BlockRunnerBlockStateMixin", BLOCKRUNNER),
			Map.entry("BlockRunnerSpeedConfigMixin", BLOCKRUNNER),
			// pass-through field of view: BlockRunner's own FOV recompute steps aside for surface.PassFov
			Map.entry("BlockRunnerFovMixin", BLOCKRUNNER),
			// pass-through phase 2 (plan_passthrough.md 5.1, 5.3): pickarang and chakram snag, torch arrow web pickup
			Map.entry("QuarkPickarangPassMixin", QUARK),
			Map.entry("QuarkTorchArrowPickupMixin", QUARK),
			Map.entry("BotaniaChakramPassMixin", List.of("botania")),
			// Camouflage order on Framed Blocks and Copycats+ (surface/LastInserted*)
			Map.entry("FramedDoubleCamoOrderMixin", List.of("framedblocks")),
			Map.entry("CopycatMaterialOrderMixin", List.of("copycats")),
			// blizzard snow, twice the flakes and speed (temperature/client/BlizzardSnow, row temperature #153)
			Map.entry("PrettyRainBlizzardMixin", List.of("particlerain")),
			Map.entry("PrettyRainSnowSpeedMixin", List.of("particlerain")),
			// temperature phase 3: Cold Sweat's visual effects read the pack's body temperature (ColdSweatVisuals)
			Map.entry("ColdSweatTempEffectMixin", List.of("cold_sweat")),
			// CS-47: goats drop only Cold Sweat's fur (temperature #40)
			Map.entry("WardrobeGoatFurDropMixin", List.of("wardrobe")));

	/**
	 * Tested version range of every gated mod (the same rows as Creative Compat's, publish_readiness.md PR-CP-05): outside
	 * it the mod's mixins are skipped with one warning instead of crashing the boot.
	 */
	private static final Map<String, String> MOD_RANGE = Map.ofEntries(
			Map.entry("supplementaries", "[1.19.2-2.4.20,1.19.2-2.5)"),
			Map.entry("itemphysic", "[1.6.7,1.7)"),
			Map.entry("framedblocks", "[6.8.6,6.9)"),
			Map.entry("twigs", "[1.19.2-3.0.1,1.19.2-3.1)"),
			Map.entry("immersiveengineering", "[1.19.2-9.2.4-170,1.19.2-9.3)"),
			Map.entry("immersive_weathering", "[1.19.2-1.2.10,1.19.2-1.3)"),
			Map.entry("mca", "[7.5.20+1.19.2,7.6)"),
			Map.entry("quark", "[3.4-418,3.5)"),
			Map.entry("create_gravity", "[1.2.0,1.3)"),
			Map.entry("blockrunner", "[4.2.2,4.3)"),
			Map.entry("botania", "[1.19.2-440.2-FORGE,1.19.2-441)"),
			Map.entry("copycats", "[2.2.2+mc.1.19.2-forge,2.3)"),
			Map.entry("particlerain", "[1.1.1,1.2)"),
			Map.entry("snowrealmagic", "[6.5.4,6.6)"));

	/** Every listed mod must be loaded. */
	private static final Map<String, List<String>> NEEDS_ALL = Map.ofEntries(
			// Immersive Weathering's rain melt on Snow! Real Magic's snowy plant keeps the plant (snow_real_magic.md B5)
			Map.entry("IwSnowMeltSrmMixin", List.of("immersive_weathering", "snowrealmagic")),
			// Dropped items follow Create: Gravity's low gravity: ItemPhysic's pull, scaled by gravity.LowGravity (wave 2)
			Map.entry("LowGravityItemPhysicMixin", List.of("itemphysic", "create_gravity")));

	static final String FILE = "creativeelements-common.toml";
	/** Where the [mixins] keys were before the split (creative-split #1): read only while {@link #FILE} is missing. */
	static final String OLD_FILE = "creativecompat-common.toml";

	public ElementsMixinPlugin() {
		super("[creativeelements]", NEEDS_MOD, MOD_RANGE);
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(ElementsMixinPlugin.class);

	/** Mixins switched off in [mixins], read once from the config file. */
	private Set<String> switchedOff;

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		String name = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
		if (ElementsMixinSwitches.MIXINS.containsKey(name)) {
			if (switchedOff == null) {
				Path dir = FMLPaths.CONFIGDIR.get();
				Path file = dir.resolve(FILE);
				switchedOff = ElementsMixinSwitches.off(Files.isRegularFile(file) ? file : dir.resolve(OLD_FILE));
				if (!switchedOff.isEmpty()) LOGGER.info("[creativeelements] mixins switched off in [mixins]: {}", switchedOff);
			}
			if (switchedOff.contains(name)) return false;
		}
		List<String> all = NEEDS_ALL.get(name);
		if (all != null) return all.stream().allMatch(this::modOn);
		if (!super.shouldApplyMixin(targetClassName, mixinClassName)) return false;
		if (name.equals("VanillaLightMeltMixin") && targetClassName.endsWith(".SnowLayerBlock") && modOn("snowrealmagic")) {
			// Snow! Real Magic replaces SnowLayerBlock's random tick (no light read left to redirect) and melts snow
			// layers itself; the ice target keeps the light melt.
			LOGGER.info("[creativeelements] Snow! Real Magic loaded: snow layers melt by its rules, not [melting]");
			return false;
		}
		return true;
	}
}
