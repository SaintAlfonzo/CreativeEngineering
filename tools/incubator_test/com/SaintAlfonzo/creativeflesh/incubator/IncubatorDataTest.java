// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.Map;
import java.util.UUID;

/**
 * Headless checks of the incubator claims, subs, tank, promotion and save/load (creative_flesh.md section 12, FTH-39,
 * FTH-40, FTH-44 logic). Defaults of the [incubators] spec. Run by tools/test_incubators.sh.
 */
public final class IncubatorDataTest {

	static int checks;
	static int fails;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static UUID id(int n) {
		return new UUID(0x1234L, n);
	}

	public static void main(String[] args) {
		CommentedConfig cfg = CommentedConfig.inMemory();
		CFConfig.SPEC.correct(cfg);
		CFConfig.SPEC.setConfig(cfg);

		IncubatorData d = new IncubatorData();
		IncubatorData.Incubator m = d.register(id(1), new BlockPos(8, 64, 8), false);
		check(m.isMain() && m.claim.size() == 9, "small incubator alone: main, 3 x 3 claim");
		for (int i = 2; i <= 7; i++) d.register(id(i), new BlockPos(-8 + 4 * i, 64, 20), false);
		check(m.subs.size() == 6 && d.countedSubs(m).size() == 5, "6 more in the claim: 6 subs, 5 counted");
		check(d.capacity(m) == 700.0, "capacity 200 + 5 x 100 = 700, got " + d.capacity(m));
		check(CFConfig.INCUBATORS.smallSubLimit.get() == 5 && CFConfig.INCUBATORS.promoteCost.get() == 500.0
				&& CFConfig.INCUBATORS.promoteCost.get() < CFConfig.INCUBATORS.promoteFill.get() * d.capacity(m),
				"R63: no incubator spawns at 5 subs, promotion cost 500 fits under 0.9 x 700");
		check(d.gainPerMinute(m) == 7.0, "gain 2 + 5 x 1 = 7 per minute");
		check(d.spawnCap(m) == 14, "spawned cap 4 + 5 x 2 = 14");
		check(d.claimerAt(new BlockPos(-15, 64, -15)) == m && d.claimerAt(new BlockPos(-17, 64, 8)) == null,
				"claim covers chunks -1..1 only");

		IncubatorData.Incubator other = d.register(id(9), new BlockPos(40, 64, 8), false);
		check(other.isMain() && other.claim.size() == 6, "a main next door takes only its 6 free chunks (no overlap)");

		d.addLf(m, 1000);
		check(m.lf == 700.0, "LF capped at capacity");
		check(!d.spend(m, 800) && m.lf == 700.0, "spend over the tank takes nothing");
		check(d.spend(m, 100) && m.lf == 600.0 && m.spent == 100.0, "spend debits and counts as spent");

		d.recordSpawn(d.byId(id(2)), id(100), 25);
		check(d.aliveSpawned(m) == 1, "a sub's spawn counts in the main's cap");
		Map.Entry<IncubatorData.Incubator, Double> e = d.forgetSpawn(id(100));
		check(e != null && e.getKey().id.equals(id(2)) && e.getValue() == 25.0 && d.aliveSpawned(m) == 0,
				"forgetSpawn names the spawner and the cost");

		CompoundTag saved = d.save(new CompoundTag());
		IncubatorData back = IncubatorData.load(saved);
		IncubatorData.Incubator mb = back.byId(id(1));
		check(mb != null && mb.lf == 600.0 && mb.subs.size() == 6 && mb.claim.size() == 9
				&& back.claimerAt(new BlockPos(8, 64, 8)) == mb && back.claimerAt(new BlockPos(40, 64, 8)).id.equals(id(9)),
				"save and load keep tank, subs and claims");

		// promotion: the old main becomes the big one's first sub, old subs follow, claim 5 x 5 of free chunks
		IncubatorData.Incubator big = back.promote(mb, id(50), new BlockPos(8, 70, 8), 200);
		check(big.isMain() && big.big && mb.main.equals(id(50)), "promotion: the big one is main, the small one its sub");
		check(big.subs.size() == 7 && big.subs.get(0).equals(id(1)), "old main first, then its 6 subs");
		check(big.lf == 400.0 && big.spent == 300.0 && mb.lf == 0, "tank starts with the old LF minus the cost");
		check(big.claim.size() == 25 - 3, "big claim 5 x 5 minus the 3 chunks the neighbor holds, got " + big.claim.size());
		check(back.capacity(big) == 1000 + 5 * 100, "big capacity with 5 counted small subs");

		// main death: the oldest sub takes over and the rest re-defer
		back.addLf(big, 1000);
		double before = big.lf;
		back.remove(id(50));
		IncubatorData.Incubator heir = back.byId(id(1));
		check(heir.isMain() && heir.claim.size() == 9, "main dies: the oldest sub is the new main with its own claim");
		check(heir.subs.size() == 6, "the other subs re-defer to it (all in its 3 x 3)");
		check(heir.lf == Math.min(before, back.capacity(heir)), "the heir keeps the LF up to its capacity");
		back.remove(id(3));
		check(heir.subs.size() == 5 && back.byId(id(3)) == null, "a dead sub leaves its main's list");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
