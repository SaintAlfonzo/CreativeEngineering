// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.death;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;

/** Offline check of EndDeath's rule and KeepScope: tools/test_end_death.sh. */
public final class EndDeathTest {

	private static int checks;
	private static int failed;

	private EndDeathTest() {}

	private static void check(String what, boolean got, boolean want) {
		checks++;
		if (got == want) return;
		failed++;
		System.out.println("FAIL " + what + ": got " + got + ", want " + want);
	}

	public static void main(String[] args) throws Exception {
		rule();
		killed();
		scope();
		System.out.println(failed == 0 ? "ALL " + checks + " OK" : failed + " FAILED of " + checks);
	}

	/** Kept only with the switch on, in the End, with a dragon fight never won, the gamerule off and a real player. */
	private static void rule() {
		for (int bits = 0; bits < 64; bits++) {
			boolean config = (bits & 1) != 0;
			boolean inEnd = (bits & 2) != 0;
			boolean hasFight = (bits & 4) != 0;
			boolean killed = (bits & 8) != 0;
			boolean gamerule = (bits & 16) != 0;
			boolean fake = (bits & 32) != 0;
			check("rule " + Integer.toBinaryString(bits), EndDeath.keeps(config, inEnd, hasFight, killed, gamerule, fake), bits == 7);
		}
	}

	/** A new world has all 20 gateways, whatever PreviouslyKilled says; every kill takes one, until none is left. */
	private static void killed() {
		for (int left = 0; left <= 20; left++) {
			ListTag gateways = new ListTag();
			for (int i = 0; i < left; i++) gateways.add(IntTag.valueOf(i));
			CompoundTag fight = new CompoundTag();
			fight.put("Gateways", gateways);
			fight.putBoolean("PreviouslyKilled", true);
			check(left + " gateways left", EndDeath.killed(fight), left < 20);
		}
	}

	private static void scope() throws InterruptedException {
		KeepScope.clear();
		check("no scope", KeepScope.keeping(), false);
		KeepScope.pop();
		check("pop without a scope", KeepScope.keeping(), false);

		KeepScope.push(true);
		check("kept death", KeepScope.keeping(), true);
		KeepScope.push(false);
		check("another player's death inside it", KeepScope.keeping(), false);
		KeepScope.push(true);
		check("a kept one inside that", KeepScope.keeping(), true);
		KeepScope.pop();
		check("back in the other player's", KeepScope.keeping(), false);
		KeepScope.pop();
		check("back in the first", KeepScope.keeping(), true);

		boolean[] seen = {true, false};
		Thread other = new Thread(() -> {
			seen[0] = KeepScope.keeping();
			KeepScope.push(true);
			seen[1] = KeepScope.keeping();
			KeepScope.clear();
		});
		other.start();
		other.join();
		check("another thread does not see it", seen[0], false);
		check("another thread has its own", seen[1], true);
		check("still open here", KeepScope.keeping(), true);

		KeepScope.push(true);
		KeepScope.clear();
		check("cleared by the server tick", KeepScope.keeping(), false);
		KeepScope.pop();
		KeepScope.push(false);
		check("normal death after it", KeepScope.keeping(), false);
		KeepScope.pop();
	}
}
