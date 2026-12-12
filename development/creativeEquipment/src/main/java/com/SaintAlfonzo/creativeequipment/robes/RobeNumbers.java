// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.robes;

import javax.annotation.Nullable;

/**
 * Every number of the Immersive Armors robe and Divine sets (temperature #92, owner ruling in the row's log), and the
 * pure math that uses them. No Minecraft classes, so tools/test_robe_armor.sh checks it headless.
 *
 * <p>Per-piece cuts stack the way Immersive Armors stacks its own per-piece effects: each worn piece multiplies the
 * damage left by (1 - rate). Mobs get the magic cut at {@link #MOB_MAGIC_FACTOR} times the per-piece rate, capped at
 * the full-set cut a player gets.
 */
public final class RobeNumbers {

	private RobeNumbers() {}

	/** Pieces in a full set. */
	public static final int FULL_SET = 4;
	/** Mobs wearing the set: magic cut per piece times this, capped at the full-set cut. */
	public static final int MOB_MAGIC_FACTOR = 2;
	/** Vanilla Smite: extra damage per level against undead. */
	public static final float SMITE_DAMAGE_PER_LEVEL = 2.5F;
	/** Vanilla durability multipliers: leather 5, iron 15 (ArmorMaterials). */
	public static final int LEATHER_DURABILITY = 5;
	public static final int IRON_DURABILITY = 15;
	/** Vanilla defense per slot (feet, legs, chest, head): leather 1/2/3/1, iron 2/5/6/2 (ArmorMaterials). */
	public static final int[] LEATHER_DEFENSE = {1, 2, 3, 1};
	public static final int[] IRON_DEFENSE = {2, 5, 6, 2};
	/** Gold armor's enchantability, the highest of vanilla armor. */
	public static final int GOLD_ENCHANTABILITY = 25;

	/** One set's numbers, keyed by the Immersive Armors material name. */
	public enum Set {
		ROBE("robe", 0.15F, 0.10F, 2, LEATHER_DURABILITY, LEATHER_DEFENSE, GOLD_ENCHANTABILITY, 0),
		DIVINE("divine", 0.25F, 0.15F, 4, IRON_DURABILITY, IRON_DEFENSE, GOLD_ENCHANTABILITY * 2, 600);

		/** ExtendedArmorMaterial#getName(). */
		public final String material;
		/** Magic damage cut per worn piece (Immersive Armors' robe had 0.2). */
		public final float magicPerPiece;
		/** Cut of damage from an undead attacker per worn piece. */
		public final float undeadPerPiece;
		/** Smite levels the full set adds to the wearer's melee and projectile hits. */
		public final int smiteLevels;
		/** Durability multiplier (Immersive Armors: robe 14, Divine 18). */
		public final int durabilityMultiplier;
		/** Defense per slot index, feet to head (Immersive Armors: robe 1/2/3/2 by its order, Divine 3/5/7/3). */
		public final int[] defense;
		/** Enchantability (Immersive Armors: robe 50, Divine 30). */
		public final int enchantability;
		/** Ticks between deflected hits, 0 for none (Immersive Armors' Divine: 1200). */
		public final long deflectCooldownTicks;

		Set(String material, float magicPerPiece, float undeadPerPiece, int smiteLevels, int durabilityMultiplier,
				int[] defense, int enchantability, long deflectCooldownTicks) {
			this.defense = defense;
			this.material = material;
			this.magicPerPiece = magicPerPiece;
			this.undeadPerPiece = undeadPerPiece;
			this.smiteLevels = smiteLevels;
			this.durabilityMultiplier = durabilityMultiplier;
			this.enchantability = enchantability;
			this.deflectCooldownTicks = deflectCooldownTicks;
		}

		/** The set for an ExtendedArmorMaterial name, or null. */
		@Nullable
		public static Set of(@Nullable String material) {
			for (Set s : values()) {
				if (s.material.equals(material)) return s;
			}
			return null;
		}
	}

	/** Share of damage removed when each of {@code pieces} pieces cuts {@code rate}, multiplied piece by piece. */
	public static float stackedCut(float rate, int pieces) {
		int n = Math.max(0, Math.min(pieces, FULL_SET));
		return 1F - (float) Math.pow(1F - Math.min(1F, rate), n);
	}

	/** Magic damage cut of a wearer with {@code pieces} pieces of the set; mobs at the doubled rate, capped. */
	public static float magicCut(Set set, int pieces, boolean mob) {
		float full = stackedCut(set.magicPerPiece, FULL_SET);
		if (!mob) return stackedCut(set.magicPerPiece, pieces);
		return Math.min(full, stackedCut(set.magicPerPiece * MOB_MAGIC_FACTOR, pieces));
	}

	/** Cut of damage from an undead attacker for {@code pieces} pieces. */
	public static float undeadCut(Set set, int pieces) {
		return stackedCut(set.undeadPerPiece, pieces);
	}

	/** Extra damage of the full set's Smite against an undead target; 0 without the full set. */
	public static float smiteBonus(Set set, int pieces) {
		return pieces >= FULL_SET ? set.smiteLevels * SMITE_DAMAGE_PER_LEVEL : 0F;
	}

	/** Whether a deflect is ready: the full set, and the cooldown has run since the last one (or none yet). */
	public static boolean deflectReady(Set set, int pieces, @Nullable Long lastDeflect, long now) {
		if (set.deflectCooldownTicks <= 0 || pieces < FULL_SET) return false;
		return lastDeflect == null || lastDeflect + set.deflectCooldownTicks < now;
	}

	/** Percent for a tooltip, rounded. */
	public static int percent(float share) {
		return Math.round(share * 100F);
	}
}
