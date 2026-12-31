// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food;

import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.List;

/** Which tooltip lines count as an effect's own, so no food names an effect twice (hostile-delight #10). */
public final class FoodEffectLinesTest {
	private static int fails, checks;

	private static void drawn(boolean want, Component line, String what) {
		checks++;
		List<Component> tooltip = new ArrayList<>(List.of(Component.literal("Some Food"), Component.literal("Can be eaten when full"), line));
		if (FoodEffectTooltip.drawn(tooltip, MobEffects.MOVEMENT_SPEED) != want) {
			fails++;
			System.out.println("FAIL " + what + ": " + line.getString() + ", expected " + (want ? "the Speed line" : "another line"));
		}
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Component name = Component.translatable("effect.minecraft.speed");
		Component level = Component.translatable("potion.withAmplifier", name, Component.translatable("potion.potency.1"));
		Component timed = Component.translatable("potion.withDuration", level, "0:30");
		// Farmer's Delight and its addons
		drawn(true, name, "name");
		drawn(true, level, "level");
		drawn(true, timed, "level and time");
		// Fruits Delight and Barbeque's Delight: "%1$s with %2$s%% chance"; the cans
		drawn(true, Component.translatable("fruitsdelight.tooltip.chance", timed, 20), "Fruits Delight chance");
		drawn(true, Component.translatable("tooltip.creativedelight.can.chance", timed, 20), "can chance");
		drawn(true, CanServingsTooltip.line(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 2), 0.3f), "our own line");
		// Vinery and other plain text
		for (String s : new String[] {"Speed", "Speed II", "Speed (0:30)", "Speed III (12:05)", " Speed II (1:00:00)", "Speed (0:30) (20%)", "Speed II (0:30) with 20% chance"})
			drawn(true, Component.literal(s), "plain text");

		for (String s : new String[] {"Speedy (0:30)", "Speed Multiplier: 120%", "Slowness (0:30)", "Cures Speed", "Speed and Strength", ""})
			drawn(false, Component.literal(s), "plain text");
		drawn(false, Component.translatable("potion.withDuration", Component.translatable("effect.minecraft.slowness"), "0:30"), "another effect");
		// a flavor's line names the flavor's own effect, not the food's
		drawn(false, Component.translatable("creativedelight.flavor.line", Component.literal("Garlic"), timed), "flavor line");
		drawn(false, Component.literal("Garlic: ").append(timed), "flavor line in parts");

		checks++;
		if (FoodEffectTooltip.drawn(List.of(Component.literal("Speed")), MobEffects.MOVEMENT_SPEED)) {
			fails++;
			System.out.println("FAIL the item's name counted as a line");
		}
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
