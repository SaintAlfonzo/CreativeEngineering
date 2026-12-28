package com.SaintAlfonzo.creativeequipment;

import com.SaintAlfonzo.creativecommon.swap.ConfigRename;
import com.SaintAlfonzo.creativeequipment.backpackskin.BackpackSkinCurios;
import com.SaintAlfonzo.creativeequipment.backpackskin.BackpackSkinSerializers;
import com.SaintAlfonzo.creativeequipment.compat.NockRecipeBookSync;
import com.SaintAlfonzo.creativeequipment.faraday.client.FaradayGloveClient;
import com.SaintAlfonzo.creativeequipment.gear.AirBrakeHandler;
import com.SaintAlfonzo.creativeequipment.gear.ElytraDuplicationSerializers;
import com.SaintAlfonzo.creativeequipment.item.BottledAir;
import com.SaintAlfonzo.creativeequipment.shield.IronShieldTooltip;
import com.SaintAlfonzo.creativeequipment.shield.ShieldBlockHandler;
import com.SaintAlfonzo.creativeequipment.shield.ShieldItems;
import com.SaintAlfonzo.creativeequipment.shield.client.TierShieldClient;
import com.SaintAlfonzo.creativeequipment.stepstool.Stepstool;
import com.SaintAlfonzo.creativeequipment.stepstool.client.StepstoolClient;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Creative Equipment (feature_writeup/creative_equipment.md): the pack's gear. Tier shields, stepstools, backpack
 * skins, the air brake, Bottled Air, elytra duplication and elytra chestplates, the copper tool tier, armor caps and
 * enchantability, the bone meal charm, the Nock Enough Arrows recipe book fix, and the gear scripts (tool and armor
 * tuning, archery, End gear, dragon autorepair, harvest tiers). Requires Creative Common (the damage tag framework and {@code shield.EffectTickContext} are Common APIs) and
 * Creative Compat.
 *
 * Ids follow the owner (feature_writeup/namespace_move.md): the shields, the recipe serializers, the copper tier, the
 * stepstool channel, tags and lang keys use this mod's namespace ({@link #NS}).
 */
@Mod(CreativeEquipment.MOD_ID)
public class CreativeEquipment {

	public static final String MOD_ID = "creativeequipment";
	/** The namespace of every id this mod uses. */
	public static final String NS = MOD_ID;
	public static final Logger LOGGER = LogUtils.getLogger();

	private static final String OLD_FILE = "creativeengineering-common.toml";
	private static final String FILE = MOD_ID + "-common.toml";

	public CreativeEquipment() {
		// The sections came from Creative Common's file: the first boot copies the player's values over (then Creative Common
		// drops them from its file when Forge corrects it). Must run before Forge reads the COMMON configs.
		ConfigRename.carrySections(OLD_FILE, FILE, CEQConfig.SECTIONS);
		if (!ConfigRename.carrySections("creativebrewing-common.toml", FILE, CEQConfig.CB_SECTIONS))
			ConfigRename.mergeSections("creativebrewing-common.toml", FILE, CEQConfig.CB_SECTIONS);
		ConfigRename.mergeSections(OLD_FILE, FILE, CEQConfig.CB_SECTIONS);
		// [armor_overflow] is carried from Creative Common's file (Detail Armor Bar code), else merged from
		// Creative Common's creativeengineering-common.toml.
		if (!ConfigRename.carrySections("creativecommon-common.toml", FILE, CEQConfig.COMMON_SECTIONS))
			ConfigRename.mergeSections("creativecommon-common.toml", FILE, CEQConfig.COMMON_SECTIONS);
		ConfigRename.mergeSections(OLD_FILE, FILE, CEQConfig.COMMON_SECTIONS);
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CEQConfig.SPEC, FILE);
		// Oxidized Everything Copper gear rolls for Poison ([copper_poisoning]; the effect-tick half is
		// mixin/CopperPoisoningEffectMixin). From Creative Brewing (plan_cb_polish.md 1).
		if (net.minecraftforge.fml.ModList.get().isLoaded("everythingcopper"))
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.effect.CopperPoisoningHandler.class);
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.effect.CopperPoisoningTooltip.class);

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(CreativeEquipment::commonSetup);
		// Data naming other mods (packs/<modid>/, e.g. the Felsic Gear ore worldgen): added only while that mod is loaded.
		modEventBus.addListener(com.SaintAlfonzo.creativeequipment.compat.ModDataPacks::add);

		// Elytra duplication recipe serializer (gear/).
		ElytraDuplicationSerializers.register(modEventBus);
		// Tier shields (copper..dragon, iron = the vanilla shield): the items here, the block-check widening in
		// mixin/LivingEntityShieldMixin, everything tunable in CEQConfig.SHIELDS.
		ShieldItems.register(modEventBus);
		com.SaintAlfonzo.creativeequipment.faraday.FaradayGlove.register(modEventBus);
		// Rose gold armor, weapons and tools (gear-tuning #9).
		com.SaintAlfonzo.creativeequipment.gear.RoseGoldGear.register(modEventBus);
		// Backpack skins: smithing + clearing recipes, Curios equip block (backpackskin/; the looks are
		// mixin/BackpackSkin*).
		BackpackSkinSerializers.register(modEventBus);
		boolean curios = ModList.get().isLoaded("curios");
		if (curios) MinecraftForge.EVENT_BUS.register(BackpackSkinCurios.class);
		// Stepstools: stand a block higher on the stool in the Curios feet slot (stepstool/; the client half is
		// stepstool/client, the collision mixin.EntityStepstoolCollisionMixin; feature_writeup/stepstool.md). The
		// channel is creativeequipment:stepstool.
		Stepstool.register();
		if (curios) MinecraftForge.EVENT_BUS.register(Stepstool.class);
		// The pack's Curios slots by IMC (compat/CuriosSlots; feature_writeup/curios_slots.md).
		if (curios) modEventBus.addListener(com.SaintAlfonzo.creativeequipment.compat.CuriosSlots::enqueue);
		// What a belt opens, shift-click order, worlds from before a slot change (compat/PackSlots,
		// mixin/CuriosPackQuickMoveMixin, mixin/CuriosLoadMixin).
		if (curios) MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.compat.PackSlots.class);

		// Elytra air brake velocity effect (the item itself is registered by this jar's startup script
		// kubejs_startup/creativeequipment/items/air_brake.js) - see CEQConfig.AirBrake for the tuning knobs.
		MinecraftForge.EVENT_BUS.register(AirBrakeHandler.class);
		// Magic damage of the Dragon Tooth Knife.
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.gear.MagicWeapons.class);
		// Grindstone: repair by sneaking and right-clicking (gear/GrindstoneRepair, gamerule grindstoneRepairsAll) and the
		// name box of its screen (gear/GrindstoneRename, mixin/GrindstoneMenuMixin; channel creativeequipment:grindstone).
		com.SaintAlfonzo.creativeequipment.gear.GrindstoneRename.register();
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.gear.GrindstoneRepair.class);
		// Bottled Air port (item.BottledAir, [bottled_air]): glass bottle right-clicked in water refills air.
		MinecraftForge.EVENT_BUS.register(BottledAir.class);
		// Tier shields: per-category damage absorption, scaled wear and on-block potion effects
		// (ShieldBlockEvent listener - see CEQConfig.Shields).
		MinecraftForge.EVENT_BUS.register(ShieldBlockHandler.class);
		MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.shield.HitOrigin.class);
		// Iron tier: folds the player's real vanilla shield into the tier system (ShieldTier.IRON, no new item); this
		// listener gives that item the tier tooltip lines.
		MinecraftForge.EVENT_BUS.register(IronShieldTooltip.class);

		LOGGER.info("[creativeequipment] loaded (config/{})", FILE);
	}

	private static void commonSetup(FMLCommonSetupEvent event) {
		// Nock Enough Arrows' fletching RecipeBookType on a dedicated server (compat/NockRecipeBookSync).
		event.enqueueWork(NockRecipeBookSync::register);
		event.enqueueWork(com.SaintAlfonzo.creativeequipment.gear.GrindstoneRepair::registerRule);
		// Immersive Armors robe and Divine set effects and cauldron washing (robes/; temperature #92, #100).
		if (ModList.get().isLoaded("immersive_armors"))
			event.enqueueWork(com.SaintAlfonzo.creativeequipment.robes.RobeArmors::setup);
	}

	@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class ClientModEvents {
		@SubscribeEvent
		public static void onClientSetup(FMLClientSetupEvent event) {
			TierShieldClient.setup(event);
			event.enqueueWork(FaradayGloveClient::itemTexture);
			MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.gear.client.GrindstoneNameBox.class);
			// Gate here, not only inside register(): the class's static fields build detailab TextureOffsets, so
			// merely loading it without Detail Armor Bar throws NoClassDefFoundError.
			if (ModList.get().isLoaded("detailab")) {
				com.SaintAlfonzo.creativeequipment.compat.DetailArmorBarCompat.register();
			}
			if (ModList.get().isLoaded("curios")) {
				MinecraftForge.EVENT_BUS.register(StepstoolClient.class);
				MinecraftForge.EVENT_BUS.register(FaradayGloveClient.class);
				// "Slot:" line on every Curios item, also where the item's mod hides it (ui/tooltips #8).
				MinecraftForge.EVENT_BUS.register(com.SaintAlfonzo.creativeequipment.compat.CuriosSlotTooltip.class);
				event.enqueueWork(com.SaintAlfonzo.creativeequipment.compat.client.SpyglassRenderer::register);
			}
		}

		/** The worn compass beside the hotbar (creative-compat-publish #52). */
		@SubscribeEvent
		public static void onRegisterOverlays(net.minecraftforge.client.event.RegisterGuiOverlaysEvent event) {
			if (ModList.get().isLoaded("curios"))
				com.SaintAlfonzo.creativeequipment.compat.client.CompassHud.registerOverlay(event);
		}

		@SubscribeEvent
		public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
			if (ModList.get().isLoaded("curios")) {
				FaradayGloveClient.addLayers(event);
				com.SaintAlfonzo.creativeequipment.compat.client.FalconryGloveLayer.addLayers(event);
			}
			// Wardrobe aprons worn in the chest armor slot, drawn with Wardrobe's Curios renderers (temperature #101).
			if (ModList.get().isLoaded("curios") && ModList.get().isLoaded("wardrobe"))
				com.SaintAlfonzo.creativeequipment.wardrobe.client.WardrobeArmorLayer.addLayers(event);
		}

		/** Slot icons that are another mod's art which nothing else puts in the block atlas (compat/CuriosSlots). */
		@SubscribeEvent
		public static void onTextureStitch(net.minecraftforge.client.event.TextureStitchEvent.Pre event) {
			if (event.getAtlas().location().equals(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
					&& ModList.get().isLoaded("curios"))
				com.SaintAlfonzo.creativeequipment.compat.CuriosSlots.icons().forEach(event::addSprite);
		}

		@SubscribeEvent
		public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
			StepstoolClient.onRegisterKeys(event);
		}
	}
}
