// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import com.SaintAlfonzo.creativecommon.CreativeCommon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Toxin (TODO ocean-foods #1, #2; ruling OC1 in plan_1.3.1.md 0.1). Eating a food in {@code #creativecommon:toxin/raw}
 * (raw poisonous fish, Creative Delight fills the tag) gives Toxin at {@link #RAW_CHANCE}; one in
 * {@code #creativecommon:toxin/cooked} (cooked, or in a dish) at {@link #COOKED_CHANCE}. The food's own effects stay.
 * Undead are immune, as to Poison.
 * <p>
 * Common API: {@link #poison}.
 */
public final class Toxin {

	private static final DeferredRegister<MobEffect> EFFECTS =
			DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CreativeCommon.MODID);
	public static final RegistryObject<MobEffect> EFFECT = EFFECTS.register("toxin", ToxinEffect::new);

	/** Message id {@code creativecommon.toxin}: the {@code death.attack.creativecommon.toxin} lines. */
	public static final DamageSource DAMAGE = new DamageSource(CreativeCommon.NS + ".toxin").bypassArmor();

	public static final TagKey<Item> RAW = ItemTags.create(new ResourceLocation(CreativeCommon.NS, "toxin/raw"));
	public static final TagKey<Item> COOKED = ItemTags.create(new ResourceLocation(CreativeCommon.NS, "toxin/cooked"));

	/** Ruled (OC1). */
	public static final double RAW_CHANCE = 0.25;
	public static final double COOKED_CHANCE = 0.005;
	/** Length and level from food; not ruled, agent default (10 s from the older fugu ruling, level I). */
	public static final int FOOD_TICKS = 10 * 20;
	public static final int FOOD_AMPLIFIER = 0;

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
}
