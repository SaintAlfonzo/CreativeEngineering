// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.registries.RegistryObject;

/**
 * Food temperature (plan_cold_sweat.md 2.13, row temperature #19): eating or drinking an item in
 * {@code #creativeatmosphere:food/warm} gives Warmed (up 1 level, never past comfortable's top), in {@code food/cold}
 * Chilled (down 1 level, never past its bottom), in {@code food/spicy} Spicy (up 2 levels, no cap; it cancels every heat
 * penalty except damage), each for 3 minutes. Since row temperature #71 (CS-63, CS-118) Spicy is a short spell (30 s)
 * in which any heat damage is taken as burning damage at 2x, and a longer Heat Immunity (3 minutes) runs with it,
 * stopping lava, fire and other heat damage but not Spicy's burning ({@link EffectRules#heatHit}). The three are mob effects so the client sees them (the penalty handlers run on both sides). The offset is
 * {@link ClothingRules#foodOffset}; Cold Sweat's own food temperatures arrive here through the bridge.
 */
public final class FoodTemp {

	private FoodTemp() {}

	public static final TagKey<Item> WARM = tag("food/warm"), COLD = tag("food/cold"), SPICY = tag("food/spicy");

	static RegistryObject<MobEffect> warmed, chilled, spicy, heatImmunity;

	/** Spicy's burning (row temperature #71): what heat damage becomes while Spicy runs; Heat Immunity does not stop it. */
	public static final net.minecraft.world.damagesource.DamageSource SPICY_BURN =
			new net.minecraft.world.damagesource.DamageSource(CreativeAtmosphere.MOD_ID + ".spicy_burn").bypassArmor();

	private static TagKey<Item> tag(String path) {
		return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(CreativeAtmosphere.MOD_ID, path));
	}

	static void register() {
		warmed = TempEffects.EFFECTS.register("warmed", () -> new FoodEffect(MobEffectCategory.BENEFICIAL, 0xE8A040, false));
		chilled = TempEffects.EFFECTS.register("chilled", () -> new FoodEffect(MobEffectCategory.BENEFICIAL, 0x9CD0F0, false));
		spicy = TempEffects.EFFECTS.register("spicy", () -> new FoodEffect(MobEffectCategory.NEUTRAL, 0xD8401C, true));
		heatImmunity = TempEffects.EFFECTS.register("heat_immunity", () -> new FoodEffect(MobEffectCategory.BENEFICIAL, 0xF0B030, false));
	}

	private static boolean has(LivingEntity e, @Nullable RegistryObject<MobEffect> r) {
		return r != null && r.isPresent() && !e.getActiveEffectsMap().isEmpty() && e.hasEffect(r.get());
	}

	public static boolean spicy(LivingEntity e) {
		return has(e, spicy);
	}

	/**
	 * Row temperature #102 (CS-137): Cold Sweat's Warmth and Frigidness (Hearth, Boiler, Icebox) are merged into Warmed
	 * and Chilled. The Hearth's kind is level II (amplifier 1) and acts as Warmth did ({@link ClothingRules#thermal}:
	 * a flat 2.5 levels on the target, capped at warm or chilly); a meal's is level I (amplifier 0), the food offset.
	 * While both run the Hearth's shows and the meal's waits under it (vanilla's hidden effect).
	 */
	public static final int HEARTH_AMPLIFIER = 1;

	private static final ResourceLocation CS_WARMTH = new ResourceLocation("cold_sweat", "warmth");
	private static final ResourceLocation CS_FRIGIDNESS = new ResourceLocation("cold_sweat", "frigidness");

	private static int amplifier(LivingEntity e, @Nullable RegistryObject<MobEffect> r) {
		if (r == null || !r.isPresent()) return -1;
		MobEffectInstance i = e.getEffect(r.get());
		return i == null ? -1 : i.getAmplifier();
	}

	/** Warmed from a Hearth or Boiler (was Cold Sweat's Warmth). */
	public static boolean hearthWarmed(LivingEntity e) {
		return amplifier(e, warmed) >= HEARTH_AMPLIFIER;
	}

	/** Chilled from an Icebox or Hearth (was Cold Sweat's Frigidness). */
	public static boolean hearthChilled(LivingEntity e) {
		return amplifier(e, chilled) >= HEARTH_AMPLIFIER;
	}

	/** Cold Sweat's Warmth or Frigidness on a player becomes Warmed or Chilled II for the same time (row temperature #102). */
	static void onApplicable(net.minecraftforge.event.entity.living.MobEffectEvent.Applicable event) {
		LivingEntity e = event.getEntity();
		if (e.level.isClientSide || !(e instanceof Player)) return;
		MobEffectInstance inst = event.getEffectInstance();
		ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getKey(inst.getEffect());
		boolean warm = CS_WARMTH.equals(id);
		if (!warm && !CS_FRIGIDNESS.equals(id)) return;
		event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
		RegistryObject<MobEffect> r = warm ? warmed : chilled;
		if (r == null || !r.isPresent()) return;
		// in a room with the Hearth the room itself is warm (design_temperature_rooms.md D6); its fuel still burns for e
		if (Rooms.heatedByMachine(e.level, new net.minecraft.core.BlockPos(e.getEyePosition()))) return;
		e.addEffect(new MobEffectInstance(r.get(), Math.max(1, inst.getDuration()), HEARTH_AMPLIFIER, false, false, true));
	}

	/** The offset food adds to this body value now (the meal's level I Warmed or Chilled; row temperature #102). */
	public static double offset(LivingEntity e, double body) {
		boolean w = amplifier(e, warmed) == 0, c = amplifier(e, chilled) == 0, s = has(e, spicy);
		if (!w && !c && !s) return 0;
		return ClothingRules.foodOffset(body, w, c, s, WorldTemperature.params());
	}

	/** Server: a finished eat or drink applies the item's food temperature. */
	static void onFinish(LivingEntityUseItemEvent.Finish event) {
		LivingEntity e = event.getEntity();
		if (e.level.isClientSide || !(e instanceof Player)) return;
		ItemStack stack = event.getItem();
		UseAnim anim = stack.getUseAnimation();
		if (anim != UseAnim.EAT && anim != UseAnim.DRINK) return;
		int ticks = WorldTemperature.params().foodTicks;
		if (stack.is(SPICY)) {
			TempParams p = WorldTemperature.params();
			give(e, spicy, p.spicyTicks);
			if (p.heatImmunityTicks > 0) give(e, heatImmunity, p.heatImmunityTicks);
		}
		else if (stack.is(WARM)) apply(e, true, ticks);
		else if (stack.is(COLD)) apply(e, false, ticks);
	}

	/**
	 * Heat damage (fire, lava, hot floor, heatstroke) while Spicy or Heat Immunity runs (row temperature #71): Spicy
	 * takes it as burning damage at spicyBurn times; Heat Immunity stops it. Server side, before armor.
	 */
	static void onAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
		LivingEntity e = event.getEntity();
		if (e.level.isClientSide) return;
		net.minecraft.world.damagesource.DamageSource src = event.getSource();
		if (src == SPICY_BURN) return;
		boolean heat = src.isFire() || src == TempEffects.HEATSTROKE;
		boolean s = has(e, spicy), immune = has(e, heatImmunity);
		switch (EffectRules.heatHit(heat, s, immune)) {
			case STOPPED -> event.setCanceled(true);
			case BURN -> {
				event.setCanceled(true);
				float amount = (float) (event.getAmount() * WorldTemperature.params().spicyBurnFactor);
				if (amount > 0) e.hurt(SPICY_BURN, amount);
			}
			default -> {}
		}
	}

	/** Warmed or Chilled for {@code ticks}; one replaces the other (Cold Sweat foods use this too). */
	public static void apply(LivingEntity e, boolean warm, int ticks) {
		if (ticks <= 0) return;
		RegistryObject<MobEffect> off = warm ? chilled : warmed;
		// a meal ends the other meal effect, not a Hearth's (level II, row temperature #102)
		if (amplifier(e, off) == 0) e.removeEffect(off.get());
		give(e, warm ? warmed : chilled, ticks);
	}

	private static void give(LivingEntity e, @Nullable RegistryObject<MobEffect> r, int ticks) {
		if (r == null || !r.isPresent()) return;
		e.addEffect(new MobEffectInstance(r.get(), ticks, 0, false, false, true));
	}

	/** Warmed, Chilled or Spicy. Spicy re-applies the level effect's attribute changes when it comes and goes. */
	static final class FoodEffect extends MobEffect {
		private final boolean refresh;

		FoodEffect(MobEffectCategory category, int color, boolean refresh) {
			super(category, color);
			this.refresh = refresh;
		}

		@Override
		public void addAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
			super.addAttributeModifiers(entity, map, amplifier);
			if (refresh) LevelEffect.refresh(entity, map);
		}

		@Override
		public void removeAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
			super.removeAttributeModifiers(entity, map, amplifier);
			if (refresh) LevelEffect.refresh(entity, map);
		}

		/** Milk does not wash out a meal's warmth or spice. */
		@Override
		public List<ItemStack> getCurativeItems() {
			return new ArrayList<>();
		}
	}
}
