package com.SaintAlfonzo.creativeequipment;

import com.SaintAlfonzo.creativeequipment.shared.GatedMixinPlugin;

import java.util.List;
import java.util.Map;

/**
 * Mixin config plugin for creativeequipment.mixins.json: the table form of the shared {@link GatedMixinPlugin}
 * (development/shared/mixinplugin). A mixin in {@link #NEEDS_MOD} applies only when its mod is loaded (each one targets
 * a class of that mod). Every other mixin targets vanilla and always applies, as it did in Creative Common.
 */
public class EquipmentMixinPlugin extends GatedMixinPlugin {

	private static final List<String> BACKPACKS = List.of("sophisticatedbackpacks");
	private static final List<String> EASY_ELYTRA = List.of("easyelytratakeoff");

	private static final List<String> DRAGON_LOOT = List.of("dragonloot");

	private static final Map<String, List<String>> NEEDS_MOD = Map.ofEntries(
			// Copper tool tier on Everything Copper's five tools (CEQTiers)
			Map.entry("CopperToolTierMixin", List.of("everythingcopper")),
			// Where turret bullets and Chemthrower lava come from, for shields (shield/HitOrigin)
			Map.entry("ShotOriginMixin", List.of("immersiveengineering")),
			// Backpack skins (backpackskin/)
			Map.entry("BackpackSkinItemRendererMixin", BACKPACKS),
			Map.entry("BackpackSkinBakedModelMixin", BACKPACKS),
			Map.entry("BackpackSkinBlockEntityMixin", BACKPACKS),
			Map.entry("BackpackSkinBlockShapeMixin", BACKPACKS),
			Map.entry("BackpackSkinContentsMixin", BACKPACKS),
			Map.entry("BackpackSkinRendererMixin", BACKPACKS),
			Map.entry("BackpackSkinWornMixin", BACKPACKS),
			Map.entry("BackpackSkinEquipMixin", BACKPACKS),
			// Elytra chestplates take off with Easy Elytra Takeoff (util/ElytraChestplates)
			Map.entry("EasyElytraTakeoffHelperMixin", EASY_ELYTRA),
			Map.entry("EasyElytraTakeoffGroundCheckMixin", EASY_ELYTRA),
			// From Creative Brewing (plan_cb_polish.md 1): copper poisoning, the echo armor set bonus
			Map.entry("CopperPoisoningEffectMixin", List.of("everythingcopper")),
			Map.entry("EchoArmorEffectProcedureMixin", List.of("create_deep_dark")),
			Map.entry("EchoArmorTooltipMixin", List.of("create_deep_dark")),
			// Echo sword on-hit effects from our tool effect row (gear_effects.js)
			Map.entry("EchoSwordEffectProcedureMixin", List.of("create_deep_dark")),
			Map.entry("EchoSwordTooltipMixin", List.of("create_deep_dark")),
			// Dragon bow, crossbow, trident and horse armor stats (gear/DragonSpecials)
			Map.entry("DragonBowMixin", DRAGON_LOOT),
			Map.entry("DragonCrossbowMixin", DRAGON_LOOT),
			Map.entry("DragonTridentItemMixin", DRAGON_LOOT),
			Map.entry("DragonTridentEntityMixin", DRAGON_LOOT),
			Map.entry("DragonSpecialsEnchantMixin", DRAGON_LOOT),
			Map.entry("DragonHorseArmorMixin", DRAGON_LOOT),
			// Detail Armor Bar overflow row
			Map.entry("ArmorBarRendererAccessor", List.of("detailab")),
			Map.entry("ArmorBarRendererFirstRowMixin", List.of("detailab")),
			// Immersive Armors robe and Divine durability, enchantability, effects (robes/; temperature #92)
			Map.entry("ImmersiveArmorMaterialAccessor", List.of("immersive_armors")),
			Map.entry("ImmersiveArmorMaterialMixin", List.of("immersive_armors")),
			// Wardrobe aprons in the chest armor slot (wardrobe/; temperature #101)
			Map.entry("WardrobeApronSlotMixin", List.of("wardrobe")),
			// Pack slots in Curios: shift-click order, saved Face and cosmetic head items, slot types taken away (compat/PackSlots)
			Map.entry("CuriosPackQuickMoveMixin", List.of("curios")),
			Map.entry("CuriosLoadMixin", List.of("curios")),
			Map.entry("CuriosSlotTypesMixin", List.of("curios")),
			// Curios screen without a scroll bar, every slot in columns of 8 (compat/CuriosColumns; interface #35)
			Map.entry("CuriosContainerColumnsMixin", List.of("curios")),
			Map.entry("CuriosScreenColumnsMixin", List.of("curios")));

	/** Mixins that need every one of these mods (the table above needs any one). */
	private static final Map<String, List<String>> NEEDS_ALL = Map.of(
			// Curios' JEI handler: its JEI area widened to the columns (interface #35)
			"CuriosJeiAreaMixin", List.of("curios", "jei"));

	/** Tested version ranges. */
	private static final Map<String, String> MOD_RANGE = Map.ofEntries(
			Map.entry("detailab", "[2.6.4,2.7)"));

	public EquipmentMixinPlugin() {
		super("[creativeequipment]", NEEDS_MOD, MOD_RANGE);
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		List<String> all = NEEDS_ALL.get(mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1));
		if (all != null) return all.stream().allMatch(GatedMixinPlugin::isLoaded);
		return super.shouldApplyMixin(targetClassName, mixinClassName);
	}
}
