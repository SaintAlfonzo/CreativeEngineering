// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * {@code [temperature.effects]}, {@code [temperature.grace]} and {@code [temperature.frost]} in
 * creativeatmosphere-common.toml (plan_cold_sweat.md 2.6, EX-9, EX-16, CS-33; rows temperature #6, #27, #33). Built
 * inside {@link TempConfig}'s {@code [temperature]} table; every default is the matching {@link EffectParams#DEFAULTS}
 * field. {@link #params()} is the current snapshot, dropped by {@link TempConfig#onConfig}.
 */
public final class EffectConfig {

	public final ForgeConfigSpec.BooleanValue effects, coldSweatVisuals;
	private final ForgeConfigSpec.DoubleValue slowness, miningPenalty, coldAttackSpeed, hotAttackDamage, jumpFactor, jumpFactorFreezing,
			hungerPerSecond, sprintJumpExtra, bowDrawSlow, speedWarm, speedHot, speedBurning, resistChilly, resistCold,
			resistFreezing, damageHearts;
	private final ForgeConfigSpec.IntValue damageInterval, swapCooldown, safetyCheck, graceTicks, graceNewPlayerTicks, frostTicks;
	private final ForgeConfigSpec.BooleanValue graceEnabled;
	private final ForgeConfigSpec.ConfigValue<List<? extends Integer>> frostDepths;
	public final ForgeConfigSpec.ConfigValue<String> thermometerItem;

	private volatile EffectParams snapshot;

	EffectConfig(ForgeConfigSpec.Builder b) {
		EffectParams d = EffectParams.DEFAULTS;
		b.comment("What the player feels (2.6): one effect per level away from comfortable, set from the body temperature",
				"once a second. A level also has every effect of the milder levels on its side. Shares are 0 to 1.").push("effects");
		effects = b.comment("false: no level effects, penalties, damage or frost overlay (the body still drifts).")
				.define("enabled", true);
		coldSweatVisuals = b.comment("true: Cold Sweat's shivering, ice overlay, view sway and heat blur follow the pack's body",
				"temperature (its own body temperature is held at 0). Restart to apply.").define("coldSweatVisuals", true);
		slowness = dbl(b, "slowness", "Slowness at cold and freezing (the heat levels never slow): movement speed share lost.", d.slowness);
		miningPenalty = dbl(b, "miningPenalty", "Mining Fatigue at cold and hot: mining speed share lost.", d.miningPenalty);
		coldAttackSpeed = dbl(b, "coldAttackSpeed", "Cold: attack speed share lost.", d.coldAttackSpeed);
		hotAttackDamage = dbl(b, "hotAttackDamage", "Hot: attack damage share lost.", d.hotAttackDamage);
		jumpFactor = dbl(b, "jumpFactor", "Cold: jump speed kept (0.92 still clears a block).", d.jumpFactor);
		jumpFactorFreezing = dbl(b, "jumpFactorFreezing", "Freezing: jump speed kept (0.9 still clears a block, 0.88 is the least that does).",
				d.jumpFactorFreezing);
		hungerPerSecond = b.comment("Chilly and warm: food exhaustion added a second (vanilla Hunger I adds 0.1).")
				.defineInRange("hungerPerSecond", d.hungerPerSecond, 0, 4);
		sprintJumpExtra = b.comment("Warm: extra share of the food exhaustion of sprinting and jumping (0.5 = 50% more).")
				.defineInRange("sprintJumpExtra", d.sprintJumpExtra, 0, 10);
		bowDrawSlow = dbl(b, "bowDrawSlow", "Chilly: bow draw speed share lost.", d.bowDrawSlow);
		speedWarm = b.comment("Trade-off (CS-33): movement speed bonus at warm, hot and burning (0.6 = Speed III).")
				.defineInRange("speedWarm", d.speedWarm, 0, 4);
		speedHot = b.defineInRange("speedHot", d.speedHot, 0, 4);
		speedBurning = b.defineInRange("speedBurning", d.speedBurning, 0, 4);
		resistChilly = dbl(b, "resistChilly", "Trade-off (CS-33): damage reduction at chilly, cold and freezing (0.6 = Resistance III), for attacks, explosions, heat and impacts.",
				d.resistChilly);
		resistCold = b.defineInRange("resistCold", d.resistCold, 0, 1);
		resistFreezing = b.defineInRange("resistFreezing", d.resistFreezing, 0, 1);
		damageHearts = b.comment("Hearts of frost damage (freezing) and heat damage (burning) per hit. Can kill on normal and hard",
				"(EX-9); never on peaceful; on easy it stops at half a heart.").defineInRange("damageHearts", d.damageHearts, 0, 20);
		damageInterval = b.comment("Ticks between temperature damage hits.").defineInRange("damageInterval", d.damageInterval, 20, 12000);
		swapCooldown = b.comment("Level effects (CS-106): ticks between two swaps of the level effect; a change inside it is applied",
				"once it ends; join, respawn, gamemode switch and /reload evaluations wait for it too (CS-136, 9 s).").defineInRange("swapCooldown", d.swapCooldown, 0, 12000);
		safetyCheck = b.comment("Ticks between safety checks that put a missing or wrong level effect back (1200 = 1 minute).")
				.defineInRange("safetyCheck", d.safetyCheck, 20, 72000);
		thermometerItem = b.comment("The item that shows exact numbers and acclimation when hovering the temperature icon in the",
				"inventory (carried or in a Curios slot).").define("thermometerItem", "cold_sweat:thermometer");
		b.pop();

		b.comment("Grace for new players (EX-16): no temperature damage for their first hour of playtime (counted across",
				"rejoins); effects and the HUD work as normal. A chat message explains it on that first join.").push("grace");
		graceEnabled = b.define("enabled", d.graceEnabled);
		graceTicks = b.comment("Grace length in ticks of playtime (72000 = 1 hour).").defineInRange("ticks", d.graceTicks, 0, Integer.MAX_VALUE);
		graceNewPlayerTicks = b.comment("A player with less playtime than this (ticks) at their first join after the update is new.")
				.defineInRange("newPlayerTicks", d.graceNewPlayerTicks, 0, Integer.MAX_VALUE);
		b.pop();

		b.comment("Frost on players (row temperature #33) after falling or walking into powder snow or snow layers. Melts at",
				"once at warm or above; changing armor clears it.").push("frost");
		frostDepths = b.comment("Snow reached on the player, in layers (8 to a block): snowy feet, hands, shoulders.")
				.defineList("depths", Arrays.stream(d.frostDepths).boxed().toList(), o -> o instanceof Integer);
		frostTicks = b.comment("Ticks the frost stays after leaving the snow (300 = 15 s).").defineInRange("ticks", d.frostTicks, 0, 72000);
		b.pop();
	}

	private static ForgeConfigSpec.DoubleValue dbl(ForgeConfigSpec.Builder b, String key, String comment, double def) {
		return b.comment(comment).defineInRange(key, def, 0, 1);
	}

	public EffectParams params() {
		EffectParams p = snapshot;
		if (p != null) return p;
		try {
			p = read();
		} catch (IllegalStateException notLoaded) {
			return EffectParams.DEFAULTS;
		}
		snapshot = p;
		return p;
	}

	void drop() {
		snapshot = null;
	}

	private EffectParams read() {
		EffectParams p = new EffectParams();
		p.slowness = slowness.get();
		p.miningPenalty = miningPenalty.get();
		p.coldAttackSpeed = coldAttackSpeed.get();
		p.hotAttackDamage = hotAttackDamage.get();
		p.jumpFactor = jumpFactor.get();
		p.jumpFactorFreezing = jumpFactorFreezing.get();
		p.hungerPerSecond = hungerPerSecond.get();
		p.sprintJumpExtra = sprintJumpExtra.get();
		p.bowDrawSlow = bowDrawSlow.get();
		p.speedWarm = speedWarm.get();
		p.speedHot = speedHot.get();
		p.speedBurning = speedBurning.get();
		p.resistChilly = resistChilly.get();
		p.resistCold = resistCold.get();
		p.resistFreezing = resistFreezing.get();
		p.damageHearts = damageHearts.get();
		p.damageInterval = damageInterval.get();
		p.swapCooldown = swapCooldown.get();
		p.safetyCheck = safetyCheck.get();
		p.graceEnabled = graceEnabled.get();
		p.graceTicks = graceTicks.get();
		p.graceNewPlayerTicks = graceNewPlayerTicks.get();
		p.frostDepths = frostDepths.get().stream().mapToInt(Integer::intValue).toArray();
		p.frostTicks = frostTicks.get();
		return p;
	}
}
