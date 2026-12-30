// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere;

import com.SaintAlfonzo.creativecommon.util.BurnBursts;
import com.SaintAlfonzo.creativecompat.compat.jei.world.WorldRows;
import com.SaintAlfonzo.creativecompat.compat.jei.world.WorldTab;
import com.SaintAlfonzo.creativeatmosphere.compat.jei.BurnRows;
import com.SaintAlfonzo.creativeatmosphere.shrapnel.ShrapnelEntities;
import com.SaintAlfonzo.creativeatmosphere.shrapnel.ShrapnelSpawner;
import com.SaintAlfonzo.creativeatmosphere.shrapnel.TntShrapnelHandler;
import com.SaintAlfonzo.creativeatmosphere.surface.CamoSpeedTooltip;
import com.SaintAlfonzo.creativeatmosphere.surface.PassSync;
import com.SaintAlfonzo.creativeatmosphere.surface.PassSyncClient;
import com.SaintAlfonzo.creativeatmosphere.surface.PassThrough;
import com.SaintAlfonzo.creativeatmosphere.surface.PassValues;
import com.SaintAlfonzo.creativeatmosphere.surface.SurfaceSpeeds;
import com.mojang.logging.LogUtils;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Creative Atmosphere (feature_writeup/plan_cold_sweat.md section 5): temperature and the pack's world physics. Split
 * out of Creative Compat (row creative-split #1): walking on blocks and pass-through blocks (surface/),
 * melting (melting/), dropped item physics and burning (itemphysic/, the JEI Burning rows), Create: Gravity low gravity
 * (gravity/), TNT shrapnel (shrapnel/), the Fleet-Footed field of view (mobs/FleetFootedFov) and the Snow! Real Magic
 * fold-in (compat/SnowRealMagic*). Requires Creative Common and Creative Compat. Each hook on another mod applies only
 * when that mod is loaded: mixins through compat/AtmosphereMixinPlugin, listeners through the {@link ModList} checks below.
 *
 * Ids: everything is under {@link #MOD_ID} (plan_creative_atmosphere.md 14). Creative Calendar and Creative Elements were
 * merged into this jar; their ids and the creativecompat ids of this code carry over from old worlds by
 * {@code data/creativeatmosphere/swaps/atmosphere_merge.json} (registries, capability), {@link OldKeys} (entity, item and
 * chunk keys, saved data files) and {@link MovedKeys} (config files).
 */
@Mod(CreativeAtmosphere.MOD_ID)
public class CreativeAtmosphere {

	public static final String MOD_ID = "creativeatmosphere";
	public static final Logger LOGGER = LogUtils.getLogger();

	private static final String FILE = MOD_ID + "-common.toml";

	public CreativeAtmosphere() {
		// The sections that moved here keep the player's values (MovedKeys), before the config registers.
		MovedKeys.carryOver(FILE, MOD_ID + "-client.toml");
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, AtmosphereConfig.SPEC, FILE);

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(CreativeAtmosphere::commonSetup);
		// entity data keys of worlds saved before the merge
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, OldKeys::onJoin);
		// seasons, crop seasons and the [time] master (seasons/, time/)
		CalendarPart.init(modEventBus);
		// on-demand reload of this file (/cdevreload elements in Creative Devtools; plan_post_scratch_1115b.md E2)
		AtmosphereConfigReload.init(modEventBus);

		// The TNT shrapnel entity (shrapnel/, id creativeatmosphere:shrapnel): fired on primed-TNT-entity detonation, and for
		// the itemphysic.ItemBurnTransform burn-explosion rule through Common's util.BurnBursts. Tuning: [shrapnel].
		ShrapnelEntities.register(modEventBus);
		MinecraftForge.EVENT_BUS.register(TntShrapnelHandler.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeatmosphere.itemphysic.BurnBlastDamage.class);
		// a campfire's cooked output is not burned by that campfire (CampfireCookTickMixin, CampfireItemBurnMixin)
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeatmosphere.itemphysic.CampfireOutputs.class);
		BurnBursts.register(ShrapnelSpawner::burst);
		// Melting (melting/; [melting], mixins MeltingBlockStateMixin, BiomeMeltMixin, VanillaLightMeltMixin,
		// RareIceLightMeltMixin, EndFireMixin; the Saltable tooltip is melting/SaltableTooltip). Create: Gravity low
		// gravity is gravity/LowGravity and the LowGravity* mixins; its dimension limit stays in Common (W2-4).
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeatmosphere.melting.Melting.class);
		modEventBus.addListener(com.SaintAlfonzo.creativeatmosphere.melting.Melting::onConfig);
		// Alex's Mobs Fleet-Footed field of view (mobs/FleetFootedFov; the fix itself stays Creative Compat's
		// mixin/FleetFootedMixin), from Raspberry Pie (W2-3)
		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("alexsmobs")) {
			MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, com.SaintAlfonzo.creativeatmosphere.mobs.FleetFootedFov::onFov);
		}
		// Snow! Real Magic falls snow by its snowGravity; the pack's layer fall keeps salt and the rest
		com.SaintAlfonzo.creativeatmosphere.surface.FallingLayers.srmLoaded();

		// Walking on blocks (surface/; [surface]). Framed / copycat blocks: say on BlockRunner's speed tooltip line
		// whether they walk like their camo. BlockRunner tier speeds come from [surface.speed]
		// (mixin/BlockRunnerSpeedConfigMixin): re-apply them when the toml is saved, and log an error if the mixin never ran.
		MinecraftForge.EVENT_BUS.register(CamoSpeedTooltip.class);
		modEventBus.addListener(SurfaceSpeeds::onConfigReload);
		MinecraftForge.EVENT_BUS.register(SurfaceSpeeds.class);
		// Pass-through blocks (surface/PassThrough, plan_passthrough.md): the block -> tier cache follows tag reloads; the
		// value snapshot follows the toml, and the server sends its values to players on join and on save (PassSync).
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TagsUpdatedEvent.class, event -> {
			PassThrough.clearCache();
			com.SaintAlfonzo.creativeatmosphere.surface.PassCounts.onTagsUpdated();
			com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemWeight.clear();
			com.SaintAlfonzo.creativeatmosphere.surface.RunSpeed.clearTierCache();
		});
		if (ModList.get().isLoaded("breezy")) MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.weather.BalloonWind::onLevelTick);
		if (ModList.get().isLoaded("immersive_weathering") && ModList.get().isLoaded("sereneseasons")) {
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.weather.StormSand::onLevelTick);
		}
		// fall damage by the block landed on (row blockrunner #21); gravity in the End (row misc-gameplay #14)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.SoftLanding::onFall);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.gravity.EndGravity::onTick);
		// no air above the Nether roof, below the Overworld and in the End (row misc-gameplay #7, void_air.md)
		com.SaintAlfonzo.creativeatmosphere.voidair.VoidAir.register();
		if (FMLEnvironment.dist == Dist.CLIENT) {
			com.SaintAlfonzo.creativeatmosphere.voidair.client.VoidAirHud.register(ModList.get().isLoaded("create"));
		}
		// neighbor counts baked into the chunk (surface/PassCounts, plan_post_scratch_1115b.md C2): a chunk capability,
		// saved on the server; block changes drop them through mixin/LevelChunkPassMixin
		modEventBus.addListener(com.SaintAlfonzo.creativeatmosphere.surface.PassCounts::registerCaps);
		MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.level.chunk.LevelChunk.class,
				com.SaintAlfonzo.creativeatmosphere.surface.PassCounts::attach);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.PassCounts::onChunkLoad);
		modEventBus.addListener(PassValues::onConfig);
		modEventBus.addListener((net.minecraftforge.fml.event.config.ModConfigEvent event) ->
				com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemWeight.clear());
		modEventBus.addListener((net.minecraftforge.fml.event.config.ModConfigEvent event) ->
				com.SaintAlfonzo.creativeatmosphere.itemphysic.LootPiles.refresh());
		// layers fall and stack, the full bamboo leaves, leaf thorns (plan_post_scratch_1115.md G7.5, G7.9, G7.14)
		com.SaintAlfonzo.creativeatmosphere.surface.FallingLayerEntities.register(modEventBus);
		com.SaintAlfonzo.creativeatmosphere.temperature.BreathType.PARTICLES.register(modEventBus); // visible breath (row temperature #145)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.FallingLayers::onLevelTick);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.FallingLayers::onLevelUnload);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.LeafThorns::onPlayerTick);
		PassSync.register();
		MinecraftForge.EVENT_BUS.addListener(PassSync::onLogin);
		// [debug.passthrough] timing: the 200-tick timing lines (surface/PassTiming, plan 7.3)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.PassTiming::onServerTick);
		// phase 2: per-chunk long-life arrow sets (surface/PassArrows, plan 5.4)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.PassArrows::onLeave);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.PassArrows::onLevelUnload);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			MinecraftForge.EVENT_BUS.addListener(PassSyncClient::onLoggingOut);
			MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.PassTiming::onClientTick);
		}

		// Temperature (temperature/; [temperature]; plan_cold_sweat.md 2.1 to 2.5, rows temperature #1 to #4): the 0 to 100
		// scale and display units, the world temperature, rain or snow (Precipitation, CS-197), per-chunk surface heights (saved in chunk NBT; the
		// Chunk*Surface mixins), body drift, /elementstemp, and the pack's world temperature as Cold Sweat's.
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, com.SaintAlfonzo.creativeatmosphere.temperature.TempClientConfig.SPEC,
				MOD_ID + "-client.toml");
		modEventBus.addListener(AtmosphereConfig.TEMPERATURE::onConfig);
		// untagged armor warning once tags are loaded (row temperature #50)
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.event.server.ServerStartedEvent.class,
				event -> com.SaintAlfonzo.creativeatmosphere.temperature.Clothing.warnUntagged());
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.SurfaceHeights::onSave);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.SurfaceHeights::onLoad);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.BodyTemperature::onPlayerTick);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.BodyTemperature::onClone);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.TempCommand::register);
		// Precipitation (CS-197, row temperature #117): mixins SereneSeasonsPrecipitationMixin, CalendarPrecipitationMixin;
		// the server's precipitation settings reach clients on join (TempSync message 6)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation::onLogin);
		if (ModList.get().isLoaded("cold_sweat")) {
			com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat.ColdSweatBridge.register();
			// the Thermometer on a wall and its upside-down item model (rows temperature #150, #160)
			com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlock.register(modEventBus);
		}
		// Insulation kinds and the sewing table on Cold Sweat's block (rows temperature #55, #56; temperature/sewing/)
		com.SaintAlfonzo.creativeatmosphere.temperature.sewing.Sewing.register(modEventBus);
		// Phase 3 (plan_cold_sweat.md 2.6; rows temperature #6, #7, #27, #33): level effects and their penalties,
		// trade-offs, frost and heat damage, new-player grace, no sleeping when too hot or cold, the HUD state and frost
		// overlay sync, frost on players; mixins NoSprintMixin, FrozenHeartsMixin, ColdSweatTempEffectMixin.
		com.SaintAlfonzo.creativeatmosphere.temperature.TempEffects.register(modEventBus);
		com.SaintAlfonzo.creativeatmosphere.temperature.TempSync.register();
		com.SaintAlfonzo.creativeatmosphere.temperature.PlayerFrost.register();
		// Test bots and the capture player are temperature immune (row temperature #112)
		com.SaintAlfonzo.creativeatmosphere.temperature.TestImmunity.register();
		// Visible body cues: breath, sweat and water drops other players see (row temperature #96)
		com.SaintAlfonzo.creativeatmosphere.temperature.TempCues.register();
		// Deep snow frost (blockrunner #29): pets never hurt by freezing; the freezing itself is mixin DeepSnowFrostMixin.
		com.SaintAlfonzo.creativeatmosphere.surface.SnowFrost.register();
		// Phase 5 (plan_cold_sweat.md 2.9 to 2.11; rows temperature #10 to #16, #36, blockrunner #32): water and fluid
		// temperatures, heat and cold sources, wetness and drying, sticky fluids, lava, soul fire, cauldrons (the
		// Surroundings step of the body drift); mixins SoulFireColdMixin, CreateWashingWetMixin.
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.Wetness::onTick);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.Wetness::onJump);
		// Sticky (CS-164, row temperature #74): fluid drag, the grounded speed, mobs' contact
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.Sticky::onLivingTick);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, com.SaintAlfonzo.creativeatmosphere.temperature.Wetness::onRightClickItem);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.WaterTemp::onRightClickBlock);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.SoulFire::onTooltip);
		// Projectile temperature (row temperature #104, CS-171): stray arrows, ice and snowballs cool, Parched arrows warm
		com.SaintAlfonzo.creativeatmosphere.temperature.ProjectileTemp.register();
		// Temperature tooltips (row temperature #57): armor, insulators, food; the server's style is sent on join
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.TempTooltip::onTooltip);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.TempSync::onLogin);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TagsUpdatedEvent.class, event -> {
			com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat.onTags();
			com.SaintAlfonzo.creativeatmosphere.temperature.FluidHeat.onTags();
		});
		MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false,
				net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent.class,
				event -> com.SaintAlfonzo.creativeatmosphere.temperature.BlockHeat.forget(event.getEntity().getUUID()));
		// Phase 6 (plan_cold_sweat.md 2.8; rows temperature #9, #21 to #25): mob temperature ranges and kinds (table
		// creativeatmosphere/mob_temperature.csv), spawn acclimation and cold-biome leather, undead conversions, Nether
		// families, slimes, creepers, bugs; mixins MobJumpMixin, CreeperKnockbackMixin, SkeletonAimMixin.
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature::onLivingTick);
		// the MCA villager inventory screen shows the villager's temperature level (mob-and-block-tweaks #11)
		if (com.SaintAlfonzo.creativeatmosphere.temperature.VillagerOutfit.on()) com.SaintAlfonzo.creativeatmosphere.temperature.CompatClothes.hook();
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.FrozenMobs::onEffect);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature::onBaby);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature::onCheckSpawn);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.UndeadClothes::onJoin);
		// dressing waits for the level tick: a join during chunk promotion must not read the world (temperature #113)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.UndeadClothes::onLevelTick);
		// 5% of natural strays hold the pack icicle instead of a bow (CS-82, temperature #85)
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.StrayIcicles::onCheckSpawn);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.temperature.StrayIcicles::onJoin);
		// Glass near heat, heat-treated glass, soul fire drawn downward (rows temperature #34, #35, #36; glass/)
		com.SaintAlfonzo.creativeatmosphere.glass.AtmosphereGlass.register(modEventBus);
		// Witch hats (row temperature #81, CS-75): Witch Mobility's four hats on GeckoLib, magic damage cut
		// (GeckoLib is optional: without it there are no hats)
		if (ModList.get().isLoaded("geckolib3")) com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHats.register(modEventBus);
		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("geckolib3")) {
			com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.client.WitchHatClient.register(modEventBus);
		}
		if (FMLEnvironment.dist == Dist.CLIENT) {
			com.SaintAlfonzo.creativeatmosphere.temperature.client.TempClient.init(modEventBus);
		}

		if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("jei")) {
			// JEI World Interactions: Burning rows (Creative Compat's WorldRows is JEI-free; JEI loads its plugin later).
			// Client only: BurnRows reads Minecraft#level, and verifying it on a dedicated server loads ClientLevel and
			// fails the mod (item-physics #24)
			WorldRows.provider(WorldTab.BURNING, BurnRows::rows);
		}

		LOGGER.info("[creativeatmosphere] loaded (config/{})", FILE);
	}

	private static void commonSetup(FMLCommonSetupEvent event) {
		// Before any chunk loads: sections count their random tickers on load (melting)
		event.enqueueWork(com.SaintAlfonzo.creativeatmosphere.melting.Melting::initRandomTicks);
		event.enqueueWork(com.SaintAlfonzo.creativeatmosphere.glass.GlassFrost::init); // frost on glass (row temperature #148)
		event.enqueueWork(com.SaintAlfonzo.creativeatmosphere.surface.IceLandings::init); // snowlogged icicles (row temperature #139)
		// ItemPhysicServerMixin applies when ItemPhysic first loads its server helper; pre-load the split registry it
		// references so a late transform can resolve it.
		if (ModList.get().isLoaded("itemphysic")) {
			forceLoad("com.SaintAlfonzo.creativeatmosphere.itemphysic.ItemPhysicSplit");
		}
	}

	/** Define a class now (with linking) so it exists before any late Mixin transform needs it. */
	private static void forceLoad(String className) {
		try {
			Class.forName(className, true, CreativeAtmosphere.class.getClassLoader());
		} catch (Throwable t) {
			LOGGER.error("[creativeatmosphere] failed to pre-load {}", className, t);
		}
	}

	/** Client half: MOD bus, client only. */
	@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class ClientModEvents {

		private ClientModEvents() {}

		@SubscribeEvent
		public static void onClientSetup(FMLClientSetupEvent event) {
			if (ModList.get().isLoaded("snowrealmagic")) {
				// plain snow also renders in the pass that draws Snow! Real Magic's drip sides (R11)
				event.enqueueWork(com.SaintAlfonzo.creativeatmosphere.compat.SnowRealMagicClient::setup);
			}
		}

		@SubscribeEvent
		public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(ShrapnelEntities.SHRAPNEL.get(),
					context -> new ThrownItemRenderer<>(context, 1.0F, false));
			event.registerEntityRenderer(com.SaintAlfonzo.creativeatmosphere.surface.FallingLayerEntities.FALLING_LAYER.get(),
					net.minecraft.client.renderer.entity.FallingBlockRenderer::new);
			if (ModList.get().isLoaded("cold_sweat")) {
				// the wall Thermometer's needle (row temperature #168)
				event.registerBlockEntityRenderer(com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlock.ENTITY.get(),
						com.SaintAlfonzo.creativeatmosphere.temperature.client.ThermometerRenderer::new);
			}
		}

		@SubscribeEvent
		public static void onRegisterAdditional(net.minecraftforge.client.event.ModelEvent.RegisterAdditional event) {
			if (ModList.get().isLoaded("cold_sweat")) com.SaintAlfonzo.creativeatmosphere.temperature.client.ThermometerRenderer.onRegisterAdditional(event);
		}
	}
}
