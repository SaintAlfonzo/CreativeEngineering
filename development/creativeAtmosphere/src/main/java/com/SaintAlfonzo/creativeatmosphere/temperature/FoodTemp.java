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
 * Chilled (down 1 level, never past its bottom), each for 3 minutes, in {@code food/spicy} Spicy for 30 s (CA-15, CA-16,
 * row temperature #130): half a heart of {@link #SPICY_BURN} every 3 s past armor and shields, no damage from fire, lava or
 * heatstroke, the heat penalties canceled, and the body rising to mid hot ({@link ClothingRules#spicyStep}). The three are
 * mob effects so the client sees them (the penalty handlers run on both sides). The offset is
 * {@link ClothingRules#foodOffset}; Cold Sweat's own food temperatures arrive here through the bridge.
 */
public final class FoodTemp {

	private FoodTemp() {}

	public static final TagKey<Item> WARM = tag("food/warm"), COLD = tag("food/cold"), SPICY = tag("food/spicy");

	static RegistryObject<MobEffect> warmed, chilled, spicy;

	/** Spicy's burning, acid from the inside (CA-16): past armor and so past shields; no fire damage, so nothing fireproof stops it. */
	public static final net.minecraft.world.damagesource.DamageSource SPICY_BURN =
			new net.minecraft.world.damagesource.DamageSource(CreativeAtmosphere.MOD_ID + ".spicy_burn").bypassArmor();

	private static TagKey<Item> tag(String path) {
		return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(CreativeAtmosphere.MOD_ID, path));
	}

	static void register() {
		warmed = TempEffects.EFFECTS.register("warmed", () -> new FoodEffect(MobEffectCategory.BENEFICIAL, 0xE8A040));
		chilled = TempEffects.EFFECTS.register("chilled", () -> new FoodEffect(MobEffectCategory.BENEFICIAL, 0x9CD0F0));
		spicy = TempEffects.EFFECTS.register("spicy", () -> new SpicyEffect(0xD8401C));
	}

	private static boolean has(LivingEntity e, @Nullable RegistryObject<MobEffect> r) {
		return r != null && r.isPresent() && !e.getActiveEffectsMap().isEmpty() && e.hasEffect(r.get());
	}

	public static boolean spicy(LivingEntity e) {
		return has(e, spicy);
	}

	/** Seconds of Spicy left, this one included; 0 without it. */
	static int spicySeconds(LivingEntity e) {
		MobEffectInstance i = spicy(e) ? e.getEffect(spicy.get()) : null;
		return i == null ? 0 : Math.max(1, (i.getDuration() + 19) / 20);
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
		boolean w = amplifier(e, warmed) == 0, c = amplifier(e, chilled) == 0;
		if (!w && !c) return 0;
		return ClothingRules.foodOffset(body, w, c, WorldTemperature.params());
	}

	/** Server: a finished eat or drink applies the item's food temperature. */
	static void onFinish(LivingEntityUseItemEvent.Finish event) {
		LivingEntity e = event.getEntity();
		if (e.level.isClientSide || !(e instanceof Player)) return;
		ItemStack stack = event.getItem();
		UseAnim anim = stack.getUseAnimation();
		if (anim != UseAnim.EAT && anim != UseAnim.DRINK) return;
		int ticks = WorldTemperature.params().foodTicks;
		if (stack.is(SPICY)) give(e, spicy, WorldTemperature.params().spicyTicks);
		else if (stack.is(WARM)) apply(e, true, ticks);
		else if (stack.is(COLD)) apply(e, false, ticks);
	}

	/** Spicy holds fire immunity (CA-15): no damage from fire, lava, hot floors and heatstroke. Server side, before armor. */
	static void onAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
		LivingEntity e = event.getEntity();
		if (e.level.isClientSide) return;
		if ((event.getSource().isFire() || event.getSource() == TempEffects.HEATSTROKE) && has(e, spicy)) event.setCanceled(true);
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

	/** Warmed and Chilled. */
	static class FoodEffect extends MobEffect {

		FoodEffect(MobEffectCategory category, int color) {
			super(category, color);
		}

		/** Milk does not wash out a meal's warmth or spice. */
		@Override
		public List<ItemStack> getCurativeItems() {
			return new ArrayList<>();
		}
	}

	/** Spicy: burns now and then, and re-applies the level effect's attribute changes when it comes and goes. */
	static final class SpicyEffect extends FoodEffect {

		SpicyEffect(int color) {
			super(MobEffectCategory.NEUTRAL, color);
		}

		@Override
		public boolean isDurationEffectTick(int duration, int amplifier) {
			return EffectRules.spicyHit(duration, WorldTemperature.params());
		}

		@Override
		public void applyEffectTick(LivingEntity entity, int amplifier) {
			float amount = (float) WorldTemperature.params().spicyDamage;
			if (!entity.level.isClientSide && amount > 0) entity.hurt(SPICY_BURN, amount);
		}

		@Override
		public void addAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
			super.addAttributeModifiers(entity, map, amplifier);
			LevelEffect.refresh(entity, map);
		}

		@Override
		public void removeAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
			super.removeAttributeModifiers(entity, map, amplifier);
			LevelEffect.refresh(entity, map);
		}
	}
}
