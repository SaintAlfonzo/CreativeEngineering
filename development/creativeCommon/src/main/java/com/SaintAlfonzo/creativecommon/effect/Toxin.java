// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import com.SaintAlfonzo.creativecommon.CreativeCommon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Toxin (TODO ocean-foods #1, #2; ruling OC1 in plan_1.3.1.md 0.1). Eating a food in {@code #creativecommon:toxin/raw}
 * (raw poisonous fish, Creative Delight fills the tag) gives Toxin at {@link #RAW_CHANCE}; one in
 * {@code #creativecommon:toxin/cooked} (cooked, or in a dish) at {@link #COOKED_CHANCE}. The food's own effects stay.
 * Undead are immune, as to Poison. Milk does not clear it ({@link ToxinEffect}); the Antidote ({@link #ANTIDOTE},
 * {@link AntidoteEffect}) does, and its potions are {@link CommonPotions}' (ruling DF23 in plan_dated_fixes.md 4.21).
 * <p>
 * Mobs (rulings DF26, DF27): Poison that a mob in {@link #MOB_STRONG} or {@link #MOB_WEAK} gives is replaced by Toxin I
 * for {@link #MOB_STRONG_TICKS} or {@link #MOB_WEAK_TICKS} ({@link #onMobPoison}). The mods call
 * {@code addEffect} without a source entity, so the poisoner is the target's last attacker when that hit landed within
 * {@link #MOB_HIT_WINDOW} ticks: each of these mobs hurts its target in the same call, just before the Poison, and a hit
 * the target's hurt cooldown swallows still leaves the earlier hit's attacker in place.
 * <p>
 * Common API: {@link #poison}.
 */
public final class Toxin {

	private static final DeferredRegister<MobEffect> EFFECTS =
			DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CreativeCommon.MODID);
	public static final RegistryObject<MobEffect> EFFECT = EFFECTS.register("toxin", ToxinEffect::new);
	/** {@code creativecommon:antidote}: instant, removes Toxin and Poison. */
	public static final RegistryObject<MobEffect> ANTIDOTE = EFFECTS.register("antidote", AntidoteEffect::new);

	/** Message id {@code creativecommon.toxin}: the {@code death.attack.creativecommon.toxin} lines. */
	public static final DamageSource DAMAGE = new DamageSource(CreativeCommon.NS + ".toxin").bypassArmor();

	public static final TagKey<Item> RAW = ItemTags.create(new ResourceLocation(CreativeCommon.NS, "toxin/raw"));
	public static final TagKey<Item> COOKED = ItemTags.create(new ResourceLocation(CreativeCommon.NS, "toxin/cooked"));

	/** Ruled (OC1). */
	public static final double RAW_CHANCE = 0.25;
	public static final double COOKED_CHANCE = 0.005;
	/** Length and level from food (ruling DF22). */
	public static final int FOOD_TICKS = 30 * 20;
	public static final int FOOD_AMPLIFIER = 0;

	/** Entity types whose Poison becomes Toxin; entries are optional, so a removed mod drops out. */
	public static final TagKey<EntityType<?>> MOB_STRONG =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(CreativeCommon.NS, "toxin/strong"));
	public static final TagKey<EntityType<?>> MOB_WEAK =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(CreativeCommon.NS, "toxin/weak"));
	/** Lengths from mobs (ruling DF27); always level I. */
	public static final int MOB_STRONG_TICKS = 30 * 20;
	public static final int MOB_WEAK_TICKS = 15 * 20;
	/** Ticks a hit counts as the Poison's source: the length of the hurt cooldown that can swallow the biting hit. */
	public static final int MOB_HIT_WINDOW = 10;

	private Toxin() {}

	public static void register(IEventBus modBus) {
		EFFECTS.register(modBus);
	}

	/** Gives {@code entity} Toxin; false when it cannot have it (undead, a cancelled add). */
	public static boolean poison(LivingEntity entity, int ticks, int amplifier) {
		return entity.addEffect(new MobEffectInstance(EFFECT.get(), ticks, amplifier));
	}

	@SubscribeEvent
	public static void onFinish(LivingEntityUseItemEvent.Finish event) {
		LivingEntity entity = event.getEntity();
		if (entity.level.isClientSide || entity instanceof Player p && p.isSpectator()) return;
		ItemStack stack = event.getItem();
		if (stack.isEmpty()) return;
		double chance = stack.is(RAW) ? RAW_CHANCE : stack.is(COOKED) ? COOKED_CHANCE : 0;
		if (chance > 0 && entity.getRandom().nextDouble() < chance) poison(entity, FOOD_TICKS, FOOD_AMPLIFIER);
	}

	@SubscribeEvent
	public static void onApplicable(MobEffectEvent.Applicable event) {
		if (event.getEffectInstance().getEffect() == EFFECT.get() && event.getEntity().getMobType() == MobType.UNDEAD) {
			event.setResult(Event.Result.DENY);
		}
	}

	/**
	 * Late, so Poison another handler already refused (an immunity) stays refused and gives no Toxin either. Spiders ask
	 * this event for Poison and are immune unless a handler allows it, so they are left alone.
	 */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onMobPoison(MobEffectEvent.Applicable event) {
		LivingEntity entity = event.getEntity();
		if (event.getEffectInstance().getEffect() != MobEffects.POISON || entity.level.isClientSide
				|| event.getResult() == Event.Result.DENY || entity instanceof Spider) return;
		int ticks = mobTicks(entity);
		if (ticks > 0) {
			event.setResult(Event.Result.DENY);
			poison(entity, ticks, 0);
		}
	}

	/** Toxin length for Poison that {@code target} is getting from a Toxin mob's recent hit; 0 when none. */
	private static int mobTicks(LivingEntity target) {
		LivingEntity attacker = target.getLastHurtByMob();
		if (attacker == null || target.tickCount - target.getLastHurtByMobTimestamp() > MOB_HIT_WINDOW) return 0;
		EntityType<?> type = attacker.getType();
		return type.is(MOB_STRONG) ? MOB_STRONG_TICKS : type.is(MOB_WEAK) ? MOB_WEAK_TICKS : 0;
	}
}
