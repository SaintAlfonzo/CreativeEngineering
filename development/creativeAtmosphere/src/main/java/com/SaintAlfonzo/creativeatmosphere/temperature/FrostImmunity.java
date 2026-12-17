// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Frost Immunity, the cold side of Fire Resistance (row temperature #130; CA-7, CA-17, CA-32): no freezing, no frost damage,
 * and the body stays at mid chilly or warmer ({@link ClothingRules#immunityHold}, {@link ClothingRules#immunityStep}, in
 * {@link BodyTemperature}). Its two potions are brewed in Creative Brewing (potions.js).
 *
 * It replaces Cold Sweat's Ice Resistance: that mod's two potions are not registered any more
 * ({@code mixin/ColdSweatPotionsMixin}), so the swap list ({@code swaps/atmosphere_merge.json}) carries old bottles, arrows
 * and fluids over; its effect stays registered, and whoever gets it or still has it on joining gets this one instead.
 */
public final class FrostImmunity {

	private FrostImmunity() {}

	public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, CreativeAtmosphere.MOD_ID);
	public static RegistryObject<MobEffect> effect;

	private static final ResourceLocation ICE_RESISTANCE = new ResourceLocation("cold_sweat", "ice_resistance");

	/** Potion lengths in ticks: 3:00, and 6:00 with redstone (Cold Sweat's). */
	private static final int SHORT = 3600, LONG = 7200;

	/** With {@link TempEffects#EFFECTS}. */
	static void registerEffect() {
		effect = TempEffects.EFFECTS.register("frost_immunity", () -> new Effect(MobEffectCategory.BENEFICIAL, 0x7BBEE8));
		POTIONS.register("frost_immunity", () -> new Potion("frost_immunity", new MobEffectInstance(effect.get(), SHORT)));
		POTIONS.register("long_frost_immunity", () -> new Potion("frost_immunity", new MobEffectInstance(effect.get(), LONG)));
	}

	static void register(IEventBus modBus) {
		POTIONS.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(FrostImmunity::onApplicable);
		MinecraftForge.EVENT_BUS.addListener(FrostImmunity::onJoin);
		MinecraftForge.EVENT_BUS.addListener(FrostImmunity::onAttack);
	}

	public static boolean has(LivingEntity e) {
		return effect != null && effect.isPresent() && !e.getActiveEffectsMap().isEmpty() && e.hasEffect(effect.get());
	}

	private static boolean old(MobEffect e) {
		return ICE_RESISTANCE.equals(ForgeRegistries.MOB_EFFECTS.getKey(e));
	}

	private static MobEffectInstance renewed(MobEffectInstance old) {
		return new MobEffectInstance(effect.get(), Math.max(1, old.getDuration()), old.getAmplifier(), old.isAmbient(), old.isVisible(), old.showIcon());
	}

	/** Cold Sweat's Ice Resistance on anyone (its enchanted golden apple, commands) becomes Frost Immunity for the same time. */
	private static void onApplicable(MobEffectEvent.Applicable event) {
		MobEffectInstance inst = event.getEffectInstance();
		if (event.getEntity().level.isClientSide || !old(inst.getEffect()) || !effect.isPresent()) return;
		event.setResult(Event.Result.DENY);
		event.getEntity().addEffect(renewed(inst));
	}

	/** Ice Resistance saved on a player or mob before this change. */
	private static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity e) || e.getActiveEffectsMap().isEmpty()) return;
		MobEffect ice = ForgeRegistries.MOB_EFFECTS.getValue(ICE_RESISTANCE);
		MobEffectInstance inst = ice == null || ice == effect.get() ? null : e.getEffect(ice);
		if (inst == null) return;
		e.removeEffect(ice);
		e.addEffect(renewed(inst));
	}

	/** Vanilla's freezing damage, whoever deals it. */
	private static void onAttack(LivingAttackEvent event) {
		if (event.getSource() == DamageSource.FREEZE && has(event.getEntity())) event.setCanceled(true);
	}

	private static final class Effect extends MobEffect {
		Effect(MobEffectCategory category, int color) {
			super(category, color);
		}
	}
}
