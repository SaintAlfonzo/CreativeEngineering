// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import com.SaintAlfonzo.creativecommon.CommonConfig;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Script API of the gear effect scripts (kubejs/data/creativecommon/kubejs/effects/armor_effects.js, tool_effects.js;
 * armor_effects.md F3, F5, F8).
 */
public final class GearEffects {

	/** Every arrow and trident ({@code mixin.AbstractArrowPickupMixin}). */
	public interface Thrown {
		ItemStack creativecommon$thrownItem();
	}

	/** An effect is put back once this many ticks of it have run, so a worn or held effect syncs twice a second. */
	private static final int REFRESH_EVERY = 10;

	private static long applied;
	private static long skipped;

	private GearEffects() {
	}

	/**
	 * Keeps {@code effect} running on {@code entity} at {@code duration} ticks, put back twice a second (held tools: the
	 * effect ends {@code duration} after the item leaves the hand).
	 */
	public static void keep(LivingEntity entity, MobEffect effect, int duration, int amplifier, boolean visible) {
		keep(entity, effect, duration, amplifier, visible, duration - Math.min(REFRESH_EVERY, duration / 2));
	}

	/**
	 * Keeps {@code effect} running on {@code entity}: given {@code duration} ticks, and again once {@code renewAt} or
	 * fewer are left (worn armor, {@code effects #23}). Every add syncs the effect to the client and re-runs its attribute
	 * modifiers, so nothing is added while one of the same or a higher level has more time left than that.
	 */
	public static void keep(LivingEntity entity, MobEffect effect, int duration, int amplifier, boolean visible, int renewAt) {
		MobEffectInstance now = entity.getEffect(effect);
		if (now != null && !GearRules.needsRenewal(now.getAmplifier(), now.getDuration(), amplifier, renewAt)) {
			skipped++;
			return;
		}
		applied++;
		entity.addEffect(new MobEffectInstance(effect, duration, amplifier, false, visible));
	}

	/**
	 * Script API: keeps an effect of worn armor running at the config's lengths ([effects] armorEffectSeconds,
	 * armorEffectRenewSeconds). {@code passInterval} is the number of ticks between two calls for the same entity (0 or 1
	 * for a call each tick), added to both so the effect never lapses between passes.
	 */
	public static void keepWorn(LivingEntity entity, MobEffect effect, int amplifier, boolean visible, int passInterval) {
		int duration = GearRules.wornDuration(CommonConfig.EFFECTS.armorEffectSeconds.get(), passInterval);
		int renewAt = GearRules.wornRenewAt(CommonConfig.EFFECTS.armorEffectSeconds.get(), CommonConfig.EFFECTS.armorEffectRenewSeconds.get(), passInterval);
		keep(entity, effect, duration, amplifier, visible, renewAt);
	}

	/**
	 * Id of the tool that dealt this hit: the thrown trident itself, else the attacker's main hand item. Empty when the
	 * attacker is not a living entity.
	 */
	public static String hitItem(DamageSource source) {
		if (source.getDirectEntity() instanceof Thrown arrow) {
			ItemStack thrown = arrow.creativecommon$thrownItem();
			if (isThrownTool(thrown)) return id(thrown);
		}
		return source.getEntity() instanceof LivingEntity attacker ? id(attacker.getMainHandItem()) : "";
	}

	private static boolean isThrownTool(ItemStack stack) {
		return stack.getItem() instanceof TridentItem || stack.getUseAnimation() == UseAnim.SPEAR;
	}

	private static String id(ItemStack stack) {
		return stack.isEmpty() ? "" : String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}

	/** Test API: effect adds done and saved since the last call. */
	public static String takeStats() {
		String s = "applied=" + applied + " skipped=" + skipped;
		applied = 0;
		skipped = 0;
		return s;
	}
}
