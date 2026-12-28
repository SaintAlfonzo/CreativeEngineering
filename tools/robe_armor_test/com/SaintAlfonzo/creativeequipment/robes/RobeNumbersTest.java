// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.robes;

import com.SaintAlfonzo.creativeequipment.robes.RobeNumbers.Set;

/**
 * Headless checks of the robe and Divine numbers (temperature #92, RobeNumbers): the owner's per-piece values,
 * piece-by-piece stacking, the doubled and capped mob magic cut, the full-set Smite and the Divine deflect cooldown.
 */
public class RobeNumbersTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static boolean near(float a, float b) {
		return Math.abs(a - b) < 1e-4F;
	}

	public static void main(String[] args) {
		check(Set.ROBE.magicPerPiece == 0.15F && Set.DIVINE.magicPerPiece == 0.25F, "magic per piece: robe 15%, Divine 25%");
		check(Set.ROBE.undeadPerPiece == 0.10F && Set.DIVINE.undeadPerPiece == 0.15F, "undead per piece: robe 10%, Divine 15%");
		check(Set.ROBE.smiteLevels == 2 && Set.DIVINE.smiteLevels == 4, "set Smite: robe II, Divine IV");
		check(Set.ROBE.enchantability == 25 && Set.DIVINE.enchantability == 50, "enchantability: robe 25 (gold), Divine 50");
		check(Set.ROBE.durabilityMultiplier == 5 && Set.DIVINE.durabilityMultiplier == 15, "durability: robe leather (5), Divine iron (15)");
		check(java.util.Arrays.equals(Set.ROBE.defense, new int[] {1, 2, 3, 1}) && java.util.Arrays.equals(Set.DIVINE.defense, new int[] {2, 5, 6, 2}), "defense: robe leather (1/2/3/1), Divine iron (2/5/6/2), feet to head");
		check(Set.DIVINE.deflectCooldownTicks == 600 && Set.ROBE.deflectCooldownTicks == 0, "deflect: Divine every 30 s, robe none");
		check(Set.of("robe") == Set.ROBE && Set.of("divine") == Set.DIVINE && Set.of("slime") == null && Set.of(null) == null,
				"material lookup");

		// player stacking
		check(near(RobeNumbers.magicCut(Set.ROBE, 1, false), 0.15F), "player, 1 robe piece: 15% magic cut");
		check(near(RobeNumbers.magicCut(Set.ROBE, 4, false), 1F - 0.85F * 0.85F * 0.85F * 0.85F), "player, full robe: 1 - 0.85^4");
		check(near(RobeNumbers.magicCut(Set.DIVINE, 4, false), 1F - (float) Math.pow(0.75, 4)), "player, full Divine: 1 - 0.75^4");
		check(RobeNumbers.magicCut(Set.ROBE, 0, false) == 0F, "no pieces, no cut");
		check(near(RobeNumbers.magicCut(Set.ROBE, 9, false), RobeNumbers.magicCut(Set.ROBE, 4, false)), "pieces clamp at 4");

		// mobs: doubled per piece, capped at the full-set cut
		float robeFull = RobeNumbers.magicCut(Set.ROBE, 4, false);
		check(near(RobeNumbers.magicCut(Set.ROBE, 1, true), 0.30F), "mob, 1 robe piece: 30%");
		check(near(RobeNumbers.magicCut(Set.ROBE, 2, true), Math.min(robeFull, 1F - 0.7F * 0.7F)), "mob, 2 robe pieces: about the full set");
		check(near(RobeNumbers.magicCut(Set.ROBE, 4, true), robeFull), "mob, full robe: capped at the player's full set");
		float divineFull = RobeNumbers.magicCut(Set.DIVINE, 4, false);
		check(near(RobeNumbers.magicCut(Set.DIVINE, 2, true), divineFull), "mob, 2 Divine pieces: capped at the full set");
		check(near(RobeNumbers.magicCut(Set.DIVINE, 1, true), 0.5F), "mob, 1 Divine piece: 50%");

		// undead attackers
		check(near(RobeNumbers.undeadCut(Set.ROBE, 1), 0.10F) && near(RobeNumbers.undeadCut(Set.DIVINE, 1), 0.15F), "undead, 1 piece");
		check(near(RobeNumbers.undeadCut(Set.DIVINE, 4), 1F - (float) Math.pow(0.85, 4)), "undead, full Divine: 1 - 0.85^4");

		// Smite
		check(RobeNumbers.smiteBonus(Set.ROBE, 4) == 5F && RobeNumbers.smiteBonus(Set.DIVINE, 4) == 10F, "full set Smite: +5 robe, +10 Divine");
		check(RobeNumbers.smiteBonus(Set.DIVINE, 3) == 0F, "3 pieces: no Smite");

		// Divine deflect
		check(RobeNumbers.deflectReady(Set.DIVINE, 4, null, 0), "full Divine, never deflected: ready");
		check(!RobeNumbers.deflectReady(Set.DIVINE, 4, 1000L, 1600), "600 ticks later: not yet (strictly after)");
		check(RobeNumbers.deflectReady(Set.DIVINE, 4, 1000L, 1601), "601 ticks later: ready");
		check(!RobeNumbers.deflectReady(Set.DIVINE, 3, null, 0), "3 pieces: never");
		check(!RobeNumbers.deflectReady(Set.ROBE, 4, null, 0), "robe: no deflect");

		check(RobeNumbers.percent(0.15F) == 15 && RobeNumbers.percent(0.25F) == 25, "tooltip percents");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		if (fails > 0) System.exit(1);
	}
}
