// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair;

import com.SaintAlfonzo.creativeatmosphere.voidair.VoidRules.Countdown;
import com.SaintAlfonzo.creativeatmosphere.voidair.VoidRules.Rule;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The void air rules (misc-gameplay #7): lines, places, the countdown, the bubbles, the pack's config copy. */
public final class VoidRulesTest {
	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	private static Rule rule(int i) {
		return VoidRules.parse(VoidRules.DEFAULTS.get(i));
	}

	/** Ticks until the air is gone and until the first three hits, as VoidAir counts them. */
	private static List<Integer> run(Rule rule, int max) {
		Countdown c = new Countdown();
		List<Integer> out = new ArrayList<>();
		int air = max;
		for (int tick = 1; out.size() < 4 && tick < 100000; tick++) {
			boolean had = air > 0;
			air = c.drain(air, max, rule);
			if (had && air <= 0) out.add(tick);
			if (c.hurts(air, rule)) out.add(tick);
		}
		return out;
	}

	public static void main(String[] args) throws Exception {
		Rule nether = rule(0), overworld = rule(1), end = rule(2);
		check(nether.covers(128.0, 0, false) && !nether.covers(127.9, 0, false), "Nether: on the roof (Y 128) and up only");
		check(!nether.covers(20.0, 0, true), "Nether: a loop mark does not matter to an 'above' rule");
		check(overworld.covers(-64.1, -64, false) && !overworld.covers(-64.0, -64, false), "Overworld: below the bottom only");
		check(overworld.covers(400.0, -64, true), "Overworld: still counts at the top of the loop");
		check(end.covers(200.0, 0, false) && end.covers(-30.0, 0, false), "End: everywhere");

		check(run(nether, 300).equals(List.of(600, 639, 679, 719)),
				"Nether: 30 s, then every 2 s: " + run(nether, 300));
		check(run(overworld, 300).equals(run(nether, 300)), "Overworld as the Nether");
		check(run(end, 300).equals(List.of(900, 959, 1019, 1079)), "End: 45 s, then every 3 s: " + run(end, 300));
		check(run(end, 600).get(0) == 900, "End: 45 s with a larger air supply too: " + run(end, 600));
		check(nether.damage() == 1.0F && overworld.damage() == 1.0F && end.damage() == 2.0F, "damage: half a heart, half a heart, one heart");

		Countdown c = new Countdown();
		for (int i = 0; i < 39; i++) c.hurts(0, nether);
		c.rest();
		check(!c.hurts(0, nether), "breathing again restarts the wait for the next hit");
		check(c.drain(0, 300, end) == 0 && c.drain(-5, 300, end) == -5, "empty air stays");
		check(run(VoidRules.parse("a:b; all; 1; 1; 1"), 300).get(0) == 20, "air faster than one a tick");

		for (int air = 0; air <= 300; air++) {
			// ForgeGui.renderAir: full = ceil((air - 2) * 10 / 300), partial = ceil(air * 10 / 300) - full
			int full = Math.max(0, (int) Math.ceil((air - 2) * 10.0D / 300.0D)), all = (int) Math.ceil(air * 10.0D / 300.0D);
			check(VoidRules.fullBubbles(air, 300) == full && VoidRules.bubbles(air, 300) == all, "bubbles at " + air);
		}

		for (String bad : List.of("", "minecraft:the_end; all; 45; 2", "the_end; all; 45; 2; 3", "a:b; above; 1; 1; 1", "a:b; all 5; 1; 1; 1",
				"a:b; under 3; 1; 1; 1", "a:b; below x; 1; 1; 1", "a:b; all; -1; 1; 1", "a:b; all; NaN; 1; 1", "a:b; all; 1; -1; 1")) {
			check(!VoidRules.valid(bad), "not a rule: " + bad);
		}
		check(!VoidRules.valid(5) && VoidRules.valid("a:b;below -20.5;0;0;0"), "valid");
		List<String> problems = new ArrayList<>();
		check(VoidRules.parseAll(List.of("x", VoidRules.DEFAULTS.get(2)), problems::add).size() == 1 && problems.size() == 1, "a bad line is reported and left out");

		CommentedConfig config = new TomlParser().parse(Files.readString(Path.of(args[0], "configs_edited/root_config/creativeatmosphere-common.toml")));
		check(VoidRules.DEFAULTS.equals(config.get("void_air.rules")), "configs_edited rules are the defaults");
		check(config.<Boolean>get("void_air.enabled") && config.getInt("void_air.endVoidY") == 0, "configs_edited: on, End void from Y 0");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
