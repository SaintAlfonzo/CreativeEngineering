// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mobs.witchhat;

/**
 * Pure numbers of the witch hats (row {@code temperature #81}, plan_cold_sweat.md 11.4, CS-75; defaults CS-147; the
 * defense per hat: {@code gear-tuning #7}, R75 and D100 of plan_scratchpad_1214), tested headless by {@code tools/test_temperature.sh} (MobRulesTest). No Minecraft classes.
 */
public final class WitchHatRules {
	private WitchHatRules() {}

	/** Novice hat (id apprentice_witch_hat): the defense of a leather helmet, 10% less magic damage. */
	public static final int APPRENTICE_DEFENSE = 1;
	public static final float APPRENTICE_MAGIC_CUT = 0.10F;
	public static final int APPRENTICE_ENCHANTABILITY = 3;
	/** Leather helmet durability multiplier (5 x 11 = 55), CS-147. */
	public static final int APPRENTICE_DURABILITY_MULT = 5;
	/** Master hats, 25% less magic damage. Gold and diamond match their helmets, amethyst sits between them. */
	public static final int GOLD_DEFENSE = 2;
	public static final int AMETHYST_DEFENSE = 2;
	public static final int DIAMOND_DEFENSE = 3;
	public static final float AMETHYST_TOUGHNESS = 1.0F;
	public static final float DIAMOND_TOUGHNESS = 2.0F;
	public static final float MASTER_MAGIC_CUT = 0.25F;
	public static final int MASTER_ENCHANTABILITY = 8;
	/** Iron helmet durability multiplier (15 x 11 = 165), CS-147. */
	public static final int MASTER_DURABILITY_MULT = 15;

	/** Magic damage after a worn hat with this cut (0 for no hat). */
	public static float magicDamage(float amount, float cut) {
		return amount * (1.0F - cut);
	}

	/**
	 * Whether a hit is a Poison or Wither tick: Wither damage, or magic damage dealt by a ticking effect that is not an
	 * instant one ({@code ticking}, {@code instant}: the effect ticking on the entity now). Poison ticks and Instant Damage
	 * share vanilla's magic damage source; Instant Damage is one-off magic, cut by percent.
	 */
	public static boolean isTick(boolean wither, boolean magic, boolean ticking, boolean instant) {
		return wither || magic && ticking && !instant;
	}

	/**
	 * Magic tick damage (Poison, Wither) is thinned, not reduced: with a cut c a fraction c of the ticks is blocked, spread
	 * evenly (row temperature #81; a 25% cut passes 3 ticks of every 4). Returns true when this tick is blocked; the hat
	 * then takes 1 durability. {@code acc} is the entity's one-element carry, 0 at first.
	 */
	public static boolean blockTick(float[] acc, float cut) {
		acc[0] += cut;
		if (acc[0] >= 0.999F) {
			acc[0] -= 1.0F;
			return true;
		}
		return false;
	}
}
