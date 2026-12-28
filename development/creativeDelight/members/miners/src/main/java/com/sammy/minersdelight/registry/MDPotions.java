package com.sammy.minersdelight.registry;

import com.sammy.minersdelight.MinersDelightMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Mining Fatigue potions and the Copper Carrot's brews: Copper Carrot into an awkward potion gives Night Vision, as a
 * golden carrot does (Haste until 1.4.0, TODO effects #25). Mining Fatigue is Creative Common's Potion of Haste + a
 * fermented spider eye, then the usual redstone and glowstone steps. The old miners_delight:haste, long_haste and
 * strong_haste turn into creativecommon:haste and its steps (Creative Common's swaps/effects_potions.json).
 */
public final class MDPotions {
	public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, MinersDelightMod.MODID);

	private static final ResourceLocation HASTE = new ResourceLocation("creativecommon", "haste");

	public static final RegistryObject<Potion> MINING_FATIGUE = potion("mining_fatigue", new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 3600));
	public static final RegistryObject<Potion> LONG_MINING_FATIGUE = potion("long_mining_fatigue", new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 9600));
	public static final RegistryObject<Potion> STRONG_MINING_FATIGUE = potion("strong_mining_fatigue", new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1800, 1));

	private MDPotions() {
	}

	private static RegistryObject<Potion> potion(String name, MobEffectInstance effect) {
		return POTIONS.register(name, () -> new Potion(name, effect));
	}

	public static void registerBrewing() {
		PotionBrewing.addMix(Potions.WATER, MDItems.COPPER_CARROT.get(), Potions.MUNDANE);
		PotionBrewing.addMix(Potions.AWKWARD, MDItems.COPPER_CARROT.get(), Potions.NIGHT_VISION);
		if (ForgeRegistries.POTIONS.containsKey(HASTE)) {
			PotionBrewing.addMix(ForgeRegistries.POTIONS.getValue(HASTE), Items.FERMENTED_SPIDER_EYE, MINING_FATIGUE.get());
		}
		PotionBrewing.addMix(MINING_FATIGUE.get(), Items.REDSTONE, LONG_MINING_FATIGUE.get());
		PotionBrewing.addMix(MINING_FATIGUE.get(), Items.GLOWSTONE_DUST, STRONG_MINING_FATIGUE.get());
	}
}
