// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

import java.util.BitSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Which points of Detail Armor Bar's list come from effects (effects #26): base value, then the modifiers in order. */
public final class EffectArmorPointsTest {
	private static final UUID CHEST = new UUID(0, 1), FROST = new UUID(0, 2), CURIO = new UUID(0, 3), WINE = new UUID(0, 4);
	private static int fails, checks;

	private static AttributeModifier mod(UUID id, double amount) {
		return new AttributeModifier(id, "test", amount, Operation.ADDITION);
	}

	private static void check(String what, String want, double base, AttributeModifier... modifiers) {
		checks++;
		BitSet got = EffectArmorPoints.marked(base, List.of(modifiers), Set.of(CHEST), Set.of(FROST, WINE));
		if (!got.toString().equals(want)) {
			fails++;
			System.out.println("FAIL " + what + ": " + got + ", expected " + want);
		}
	}

	public static void main(String[] args) {
		check("no modifiers", "{}", 0);
		check("an effect alone", "{0, 1, 2, 3}", 0, mod(FROST, 4));
		check("worn armor is not in this part of the list", "{0, 1, 2, 3}", 0, mod(CHEST, 6), mod(FROST, 4));
		check("a curio before the effect keeps its icon", "{2, 3, 4, 5}", 0, mod(CURIO, 2), mod(FROST, 4));
		check("a curio after the effect", "{0, 1, 2, 3}", 0, mod(FROST, 4), mod(CURIO, 2));
		check("base points come first", "{1, 2}", 1, mod(WINE, 2));
		check("two effects around a curio", "{0, 1, 5}", 0, mod(FROST, 2), mod(CURIO, 3), mod(WINE, 1));
		check("a started point is a whole one", "{2}", 0, mod(CURIO, 1.5), mod(FROST, 0.5));
		check("negative armor takes no place", "{0}", 0, mod(CURIO, -3), mod(FROST, -2), mod(WINE, 1));
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
