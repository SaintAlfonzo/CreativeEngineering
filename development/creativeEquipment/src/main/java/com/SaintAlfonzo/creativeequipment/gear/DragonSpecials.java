package com.SaintAlfonzo.creativeequipment.gear;

import com.SaintAlfonzo.creativeequipment.CEQConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Stats of the dragon bow, crossbow, trident and horse armor (CEQConfig {@code [dragon_gear.specials]}), which
 * global.tuneTools cannot reach: {@code mixin/DragonBowMixin}, {@code DragonCrossbowMixin}, {@code DragonTridentItemMixin},
 * {@code DragonTridentEntityMixin}, {@code DragonSpecialsEnchantMixin} and {@code DragonHorseArmorMixin}. Durability,
 * rarity and fireproof are plain item properties (Dragon Loot's config, tune_tools.js).
 */
public final class DragonSpecials {

	/** What Dragon Loot's own crossbow mixin does to an arrow: base damage x 1.25 + 1. */
	private static final double DL_SCALE = 1.25D, DL_ADD = 1.0D;
	/** Attack damage modifier of the vanilla trident; the tooltip adds the player's own 1. */
	private static final double VANILLA_TRIDENT_MODIFIER = 8.0D;

	private DragonSpecials() {}

	/** Whether {@code item} is Dragon Loot's item of this name. */
	public static boolean is(Item item, String path) {
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		return id != null && id.getNamespace().equals("dragonloot") && id.getPath().equals(path);
	}

	/** An arrow from the dragon bow: the plain bow's base damage times the config factor. */
	public static void scaleBowArrow(AbstractArrow arrow) {
		arrow.setBaseDamage(arrow.getBaseDamage() * CEQConfig.DRAGON_GEAR.arrowDamage.get());
	}

	/** An arrow or bolt from the dragon crossbow, after Dragon Loot has scaled it. */
	public static void scaleCrossbowArrow(AbstractArrow arrow) {
		arrow.setBaseDamage(crossbowBase(arrow.getBaseDamage(), CEQConfig.DRAGON_GEAR.arrowDamage.get()));
	}

	/** Takes Dragon Loot's own scaling out of {@code base} and applies {@code factor} to the plain arrow instead. */
	static double crossbowBase(double base, double factor) {
		return (base - DL_ADD) / DL_SCALE * factor;
	}

	/** What the dragon trident adds to the vanilla trident's attack damage for the tooltip to read the config value. */
	public static double tridentMeleeBonus() {
		return meleeBonus(CEQConfig.DRAGON_GEAR.tridentMelee.get());
	}

	static double meleeBonus(double tooltipDamage) {
		return tooltipDamage - 1.0D - VANILLA_TRIDENT_MODIFIER;
	}

	public static float tridentThrown() {
		return CEQConfig.DRAGON_GEAR.tridentThrown.get().floatValue();
	}

	/** {@code fallback} before the config is loaded (JEI asks early). */
	public static int enchantability(int fallback) {
		return CEQConfig.SPEC.isLoaded() ? CEQConfig.DRAGON_GEAR.specialsEnchantability.get() : fallback;
	}

	public static int horseArmor(int fallback) {
		return CEQConfig.SPEC.isLoaded() ? CEQConfig.DRAGON_GEAR.horseArmorProtection.get() : fallback;
	}
}
