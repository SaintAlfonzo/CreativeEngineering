package com.SaintAlfonzo.creativecommon;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.apache.logging.log4j.LogManager;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraft.world.item.Tiers;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@Mod(CreativeCommon.MODID)
public class CreativeCommon
{
	// -------------------------------------------------------------------------
	// Constants
	// -------------------------------------------------------------------------
	/** This jar's mod id (creative_split.md 6 Q1 and 7.13); Creative Engineering (development/creativeEngineering) is
	 *  {@code creativeengineering}. */
	public static final String MODID = "creativecommon";
	/** The namespace of every id, tag, lang key and channel this jar uses: Creative Common's, unchanged by the swap. */
	public static final String NS = "creativecommon";
	/** The file every pre-swap table lived in, now Creative Engineering's own. */
	private static final String OLD_FILE = "creativeengineering-common.toml";
	private static final String FILE = MODID + "-common.toml";
	private static final Logger LOGGER = LogUtils.getLogger();

	// -------------------------------------------------------------------------
	// Constructor — wires up event buses and registers items
	// -------------------------------------------------------------------------
	public CreativeCommon() {
		// the pack's config rule, if the mixin plugin did not run it already (config/PackConfigApply; R4)
		com.SaintAlfonzo.creativecommon.config.PackConfigApply.applyOnce();
		// update checks and other lookups mods make by themselves (privacy.md 4.2); some run in a constructor
		com.SaintAlfonzo.creativecommon.privacy.ModContacts.install();
		com.SaintAlfonzo.creativecommon.logack.LogAcknowledger.install();
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(this::commonSetup);
		// T5 loading stage marks (perf.md 3.9); first, so "mods constructing" is as early as this mod gets
		com.SaintAlfonzo.creativecommon.perf.PerfLoadStages.init(modEventBus);
		// [creativecommon] builds: the stamp of every own jar (plan_process_overhaul.md P1.2)
		com.SaintAlfonzo.creativecommon.util.BuildStamps.log();

		// Must be registered here, during construction - Forge loads every mod's COMMON/CLIENT
		// config immediately after every mod's constructor has run, so anything later (even
		// FMLCommonSetupEvent) is too late and the file is never read.
		// The tables came from Creative Common's creativeengineering-common.toml, which Creative Engineering keeps for its
		// [shrapnel], [surface] and [vein_undo]: the first boot copies the player's values over (then Engineering's
		// spec drops them from that file when Forge corrects it). The swap list toml is only renamed.
		com.SaintAlfonzo.creativecommon.swap.ConfigRename.carrySections(OLD_FILE, FILE, CommonConfig.SECTIONS);
		com.SaintAlfonzo.creativecommon.swap.ConfigRename.carryOver("creativeengineering-swaps.toml", MODID + "-swaps.toml");
		// [effects] and [magic_resistance] are carried over from patcherMod's old file: the first boot copies the
		// player's values in (sections this file already has are kept). A dependent jar that held them before carries
		// its own copy over from its constructor (CommonConfig.EFFECT_SECTIONS).
		com.SaintAlfonzo.creativecommon.swap.ConfigRename.mergeSections(OLD_FILE, FILE, CommonConfig.EFFECT_SECTIONS);
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.COMMON_SPEC, FILE);
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CommonClientConfig.CLIENT_SPEC, "creativecommon-client.toml");

		// Every potion and mob effect the Creative mods own (plan_cb_polish.md 2, from Creative Brewing): the
		// creativecommon: potions (Magic Resistance; Better Beacons potions are Creative Brewing's; the vanilla-effect
		// ones are KubeJS, kubejs_startup/creativecommon/effects/potions.js), Magic Resistance's damage cut (the
		// MobEffect itself is KubeJS, effects/magic_resistance.js) and Phantom Bane's rules.
		com.SaintAlfonzo.creativecommon.effect.CommonPotions.register(modEventBus);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.MagicResistanceEffect.class);
		// Wither Immunity (the MobEffect is KubeJS, effects/wither_immunity.js; TODO food-tuning #47)
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.WitherImmunityEffect.class);
		// Shocked (the MobEffect is Java, effect/Shocked; [shocked]; TODO effects #29 to #31)
		com.SaintAlfonzo.creativecommon.effect.Shocked.register(modEventBus);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.Shocked.class);
		com.SaintAlfonzo.creativecommon.effect.ShockedUse.register();
		com.SaintAlfonzo.creativecommon.effect.WireHold.register();
		// player lines touching live power (electrified-blocks #8, R98 to R105): sources come from Engineering and Compat
		com.SaintAlfonzo.creativecommon.effect.LineShocks.register();
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.LineShocks.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.ShockedUse.class);
		// Toxin (the MobEffect is Java, effect/Toxin; TODO ocean-foods #1, #2)
		com.SaintAlfonzo.creativecommon.effect.Toxin.register(modEventBus);
		com.SaintAlfonzo.creativecommon.effect.CatsGrace.register(modEventBus);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.CatsGrace.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.Toxin.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.PhantomBaneRules.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.PhantomFear.class);
		// Movement in lava and Lava Swimmer's fire immunity (mixin LivingEntityLavaTravelMixin; [lava]; TODO items/item-physics #7)
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.LavaMovement.class);
		// Raspberry Pie ladder effects (food-tuning #51, #57): Steady's slip immunity, Emptiness's parts
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.SteadyRules.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.HeldEffectParts.class);

		// Sawblade and sawdust items, the shrapnel entity, the dragon breathing recipe type, the wooden bucket:
		// Creative Engineering (creativeengineering, creative_split.md 7.13 wave 8). Dark Fire and Flint and
		// Terrasteel: Creative Magic (creativemagic) Elytra duplication, tier shields, backpack skins, stepstools, the
		// air brake, Bottled Air, the copper tool tier and the gear mixins: Creative Equipment (creativeequipment,
		// creative_split.md 7.6 wave 7). Oven, powdered sugar, Display Delight dishes: Creative Delight
		// (creative_delight.md 34). Hands, face, feet Curios slots and the "Slot:" tooltip line: Creative Equipment.
		// Spice of Life lunchboxes: Creative Delight. Trade sync: the server's villager and wandering trader lists go
		// to dedicated-server clients, so JER's villager pages show the pack's trades (trader/TradeSync;
		// feature_writeup/trade_sync.md).
		com.SaintAlfonzo.creativecommon.trader.TradeSync.register();
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.trader.TradeSync.class);
		// Pack version handshake: an older client is disconnected with an update screen (packversion/;
		// plan_update_pipeline.md R9)
		com.SaintAlfonzo.creativecommon.packversion.PackVersion.register();
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.packversion.PackVersion.class);
		// Players' own settings kept on the server they join, offered back after a pack update or a fresh install
		// (playersettings/; plan_update_pipeline.md R12, R14, R15)
		com.SaintAlfonzo.creativecommon.playersettings.PlayerSettings.register();
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.playersettings.PlayerSettings.class);
		if (FMLEnvironment.dist == Dist.CLIENT)
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.playersettings.client.PlayerSettingsClient.class);
		// /serverpack: updates, restarts and rollbacks by the launcher outside the game (serverpack/;
		// design_server_updates.md 7)
		if (FMLEnvironment.dist == Dist.DEDICATED_SERVER)
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.serverpack.ServerPack.class);
		// Tips in chat, from the loading screens' files (loadingtips/; [chat_tips]; TODO ui/loadingtips #2)
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.loadingtips.ChatTips.class);
		// Gear-held effects marked for the client (armor and tool scripts -> effect/GearEffectMarks), so the inventory
		// effect list puts them in its permanent column (plan_diet_books_r2.md B2, mixin.EffectColumnsMixin).
		com.SaintAlfonzo.creativecommon.effect.GearEffectMarks.register();
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.effect.GearEffectMarks.class);
		// Corn Delight cob pipe: Creative Delight. Swap lists (swap/, Common API): every jar's
		// data/<modid>/swaps/*.json remaps ids it moved when a world loads.
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.swap.SwapRemapper.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.swap.SwapReport.class);
		// Item merges in the lists ("merges", both items still registered): stacks in the world become the survivor
		// (swap/ItemMerges, triggers in creativecommon-swaps.toml; feature_writeup/item_merges.md 6).
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, com.SaintAlfonzo.creativecommon.swap.SwapConfig.SPEC, MODID + "-swaps.toml");
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.swap.ItemMerges.class);
		// Remainder buffer (cooking/): Creative Delight; the WTHIT line reads compat.RemainderView. Armor Trims' item
		// lists cached once the registry locks; the trimmable list resets on tag reload (perf.md 10.2 #1).
		com.SaintAlfonzo.creativecommon.compat.ArmorTrimsItemCache.init();
		// Woods Moonlight must not find (compat/BlockCuts, performance-and-server #53); before any registry fills
		if (net.minecraftforge.fml.ModList.get().isLoaded("moonlight")) com.SaintAlfonzo.creativecommon.compat.BlockCuts.removeWoodTypes();
		// Emu / duck / goose nests live in their own mod: development/incubationAdditions.

		// Register this class for FORGE bus events (e.g. onServerStarted, attachCaps)
		MinecraftForge.EVENT_BUS.register(this);



		// TNT shrapnel, the IE tweaks, BlockRunner surfaces (speeds, camo tooltip, sinking): Creative Engineering.
		// Its shrapnel burst reaches Compat's burn-explosion rule through util.BurnBursts (Common API).


		// Live whistling arrows, so mixin.NeaWhistleGoalSkipMixin skips NEA's per-mob arrow query when there are none.
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.perf.WhistleArrowTracker.class);

		// Multi-serving cans, seasonings and placed-food Spice of Life: Creative Delight.

		// Per-hoe Quark harvest area and its tooltip: Creative Delight.

		// [time], seasons and crop seasons (/ccaltime): Creative Atmosphere (development/creativeAtmosphere).

		// Ingots and chiseled bone bricks recolored from the player's own files (metal-and-materials #3, structure-contents #7)
		if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
			com.SaintAlfonzo.creativecommon.recolor.RecolorPack.register(modEventBus);
		}

		modEventBus.addListener(com.SaintAlfonzo.creativecommon.util.ModDisplayNames::onConfigReload);
		// Own config watcher (plan_post_scratch_1115.md G11): our mods' config files reload on any save, debounced 1 s
		modEventBus.addListener(com.SaintAlfonzo.creativecommon.config.OwnConfigWatcher::onLoadComplete);

		// Damage tags (Common API): data/<ns>/damage_tags/*.json reload listener (backs Creative Equipment's
		// shield.ShieldCategory and Creative Brewing's Magic Resistance) + the optional "seen sources" discovery log.
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.damage.DamageTagLoader.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.damage.DamageTagLogger.class);
		// Melting, the glass shard drops, sack sneak pick-up: Creative Compat and Creative Atmosphere (wave 2
		// carve, plan_wave2_publish.md).
		// Wood composters and [bees] honeycombMultiplier: Creative Delight; the Wandering Trader spawn wait and offer
		// counts ([wandering_trader]): Creative Loot (wave 2 carve, plan_wave2_publish.md W2-2, W2-9). Trade Sync stays here.

		// World generation and fauna (structures, locate, earth and water fill, terrain adaptation, meta structures,
		// sky islands, bee nests, mob spawns, mooshrooms, named mobs, leaf decay, the biome_tag loot condition, the
		// Farmer's Structures donor, Forgiving Void) live in Creative Worldgen (creative_split.md 7.6).

		// /cdevplace (MassPlacer) lives in Creative Devtools (feature_writeup/creative_devtools.md 2).

		// Python generators (/cdevgen) and the other dev tools live in Creative Devtools
		// (feature_writeup/creative_devtools.md).

	}

	// -------------------------------------------------------------------------
	// commonSetup — runs during mod loading, calls IECompat.register()
	// -------------------------------------------------------------------------
	private void commonSetup(final FMLCommonSetupEvent event)
	{
			LOGGER.info("CommonSetup starting");

			// [mod_names]: mod display names in the pack's style, before JEI/WTHIT cache them
			com.SaintAlfonzo.creativecommon.util.ModDisplayNames.apply();

			// The sawmill classes pre-loaded here for SawmillProcessMixin: Creative Engineering.

			// The shield block handler reaches the damage-tag classes only on the first block (crash:
			// NoClassDefFoundError on DamageFlag); pre-load them too.
			forceLoad("com.SaintAlfonzo.creativecommon.damage.DamageFlag");
			forceLoad("com.SaintAlfonzo.creativecommon.damage.DamageTags");
			forceLoad("com.SaintAlfonzo.creativecommon.damage.DamageTagSnapshot");

			// The liquid XP bridge diagnostic, the dragon breathing fan type and the IE hammer blacklist: Creative
			// Engineering. Salt ticks and Corn Delight villager food: Creative Delight. Respite potted tea bush
			// and the KubeJS can action: Creative Delight.

			LOGGER.info("CreativeCommon setup complete");
	}

	/** Define a class now (with linking) so it exists before any late Mixin transform needs it. */
	private void forceLoad(String className) {
		try {
			Class.forName(className, true, CreativeCommon.class.getClassLoader());
		} catch (Throwable t) {
			LOGGER.error("Failed to pre-load {}", className, t);
		}
	}

	// -------------------------------------------------------------------------
	// The IE recycling diagnostics (on ServerStartedEvent) live in Creative Devtools
	// (ie/IeRecyclingDiagnostics, feature_writeup/creative_devtools.md 2). The prefixToIngotMap override itself is
	// IECompat.onServerAboutToStart.
	// -------------------------------------------------------------------------
	// -------------------------------------------------------------------------
	// ClientModEvents — MOD bus, CLIENT side only
	// -------------------------------------------------------------------------
	@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class ClientModEvents
	{
		@SubscribeEvent
		public static void onClientSetup(FMLClientSetupEvent event)
		{
			// Detail Armor Bar compat: Creative Equipment. Lunchbox looks, cob pipe renderer and
			// the oven screen: Creative Delight.
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.trader.client.TradeSyncClient.class);
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.client.PermanentEffectsEvents.class);
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativecommon.client.ShockedClient.class);
			com.SaintAlfonzo.creativecommon.client.PerfLoadClient.register();
			com.SaintAlfonzo.creativecommon.client.PerfFramesClient.register();
			event.enqueueWork(com.SaintAlfonzo.creativecommon.client.WindowIcon::apply);
			if (net.minecraftforge.fml.ModList.get().isLoaded("kubejs")) com.SaintAlfonzo.creativecommon.client.ScriptContextRelease.register();
		}

		// Stepstool key, tier shield item properties: Creative Equipment.

		// Lunchbox colors (onItemColors): Creative Delight.

		// Shrapnel renderer: Creative Engineering.
	}
}
