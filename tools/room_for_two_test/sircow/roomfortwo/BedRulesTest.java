// SPDX-License-Identifier: GPL-3.0-only
// Headless checks of the Room For Two fork's bed rules, run by tools/test_room_for_two.sh:
//   BedSlots (row room-for-two-fork #3, PFR-11): first sleeper right, left or face-up by the roll; the second takes
//   the clicked side, a face-up sleeper rolls over and stays; a third sleeper is refused (#7, PFR-19).
//   CouplePlan (rows #5, PFR-15, PFR-16): 20 % apart nights, both partners agree, the 48-block player-bed rule, the
//   share and spawn-bed guards, night numbering.
package sircow.roomfortwo;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import sircow.roomfortwo.util.BedSlots;
import sircow.roomfortwo.util.CouplePlan;
import sircow.roomfortwo.util.JoinRule;
import sircow.roomfortwo.util.SleepingHitbox;

public class BedRulesTest {
	static int fails = 0;

	static void check(boolean ok, String what) {
		System.out.println((ok ? "ok   " : "FAIL ") + what);
		if (!ok) {
			fails++;
		}
	}

	public static void main(String[] args) {
		// --- BedSlots: first sleeper
		for (int roll = 0; roll < 3; roll++) {
			BedSlots b = new BedSlots();
			b.enter(1, true, roll);
			int want = roll == 0 ? BedSlots.RIGHT : roll == 1 ? BedSlots.LEFT : BedSlots.MIDDLE;
			check(b.slotOf(1) == want, "first sleeper, roll " + roll + " -> slot " + b.slotOf(1) + " (clicked side ignored)");
		}
		// face-up first sleeper rolls over
		for (boolean left : new boolean[] {true, false}) {
			BedSlots b = new BedSlots();
			b.enter(1, false, 2);
			b.enter(2, left, 0);
			int clicked = left ? BedSlots.LEFT : BedSlots.RIGHT;
			int other = left ? BedSlots.RIGHT : BedSlots.LEFT;
			check(b.slotOf(2) == clicked && b.slotOf(1) == other, "face-up sleeper rolls to the other side when the second clicks " + (left ? "left" : "right"));
			b.retain(id -> id != 2);
			check(b.slotOf(1) == other && !b.isEmpty(), "rolled sleeper stays on its side when the second leaves");
			b.enter(3, !left, 2);
			check(b.slotOf(3) == clicked && b.slotOf(1) == other, "a new second sleeper takes the free side (no new roll)");
		}
		// second sleeper next to a side sleeper
		{
			BedSlots b = new BedSlots();
			b.enter(1, false, 0);
			b.enter(2, true, 2);
			check(b.slotOf(1) == BedSlots.RIGHT && b.slotOf(2) == BedSlots.LEFT, "second clicks the free side and gets it");
			BedSlots c = new BedSlots();
			c.enter(1, false, 0);
			c.enter(2, false, 2);
			check(c.slotOf(2) == BedSlots.LEFT, "second clicks the taken side and gets the free one");
			Map<Integer, Integer> slots = c.slots();
			check(slots.size() == 2 && slots.get(1) == 0 && slots.get(2) == 1, "sync map " + slots);
		}
		// a bed holds two (PFR-19, row #7)
		{
			BedSlots b = new BedSlots();
			b.enter(1, false, 0);
			b.enter(2, true, 0);
			boolean third = b.enter(3, true, 0);
			check(!third && b.slotOf(3) == -1 && b.count() == 2, "third sleeper refused, bed keeps two");
			BedSlots m = new BedSlots();
			m.enter(1, false, 2);
			m.enter(2, true, 0);
			check(!m.enter(3, false, 1) && m.slots().size() == 2, "third refused after a face-up roll-over too");
			b.retain(id -> id != 2);
			check(b.slotOf(1) == BedSlots.RIGHT && b.count() == 1, "second leaves: first keeps its side");
			check(b.enter(3, true, 0) && b.slotOf(3) == BedSlots.LEFT, "a new second fits again");
			check(b.enter(1, false, 0) && b.count() == 2, "a sleeper already in the bed re-entering is not a third");
			b.retain(id -> false);
			check(b.isEmpty() && b.slots().isEmpty(), "everyone leaves: bed empty");
			b.enter(5, true, 2);
			check(b.slotOf(5) == BedSlots.MIDDLE, "next first sleeper rolls again");
		}
		{
			BedSlots b = new BedSlots();
			b.enter(1, false, 0);
			b.enter(1, true, 1);
			check(b.slots().size() == 1 && b.slotOf(1) == BedSlots.LEFT, "re-entering keeps one entry");
			check(b.slotOf(42) == -1, "unknown sleeper: -1");
		}
		check(SleepingHitbox.sideOfSlot(BedSlots.MIDDLE) == SleepingHitbox.MIDDLE, "face-up hitbox centered");
		check(!SleepDebug.ON, "debug lines off unless -Droomfortwo.debugSleep=true (shipped jar silent)");

		// --- a player's click on a bed (rows #4, #7, #8: SQ-RFT-09's three bots, PFR-12, PFR-19)
		{
			BedSlots b = new BedSlots();
			check(JoinRule.playerClick(0, false) == JoinRule.Result.JOIN && b.enter(2, false, 0), "bot 1 on an empty bed lies down");
			check(JoinRule.playerClick(b.count(), false) == JoinRule.Result.JOIN && b.enter(6, false, 0) && b.count() == 2,
				"bot 2 joins a bed with one player (players share), first sleeper keeps its slot " + b.slotOf(2));
			check(JoinRule.playerClick(b.count(), false) == JoinRule.Result.FULL, "bot 3: full bed, occupied message, nobody kicked");
			check(JoinRule.playerClick(1, true) == JoinRule.Result.KICK, "a bed with an unrelated villager: kick it out");
			check(JoinRule.playerClick(1, false) == JoinRule.Result.JOIN, "a bed with the player's partner: join");
			check(JoinRule.playerClick(2, true) == JoinRule.Result.FULL, "a full bed with an unrelated villager: still nobody kicked");
		}

		// --- CouplePlan
		UUID a = new UUID(0x1234L, 0x5678L);
		UUID b = new UUID(0x9abcL, 0xdef0L);
		Map<CouplePlan.Night, Integer> counts = new EnumMap<>(CouplePlan.Night.class);
		boolean symmetric = true;
		int nights = 200000;
		for (long n = 0; n < nights; n++) {
			CouplePlan.Night ab = CouplePlan.tonight(a, b, n);
			symmetric &= ab == CouplePlan.tonight(b, a, n);
			counts.merge(ab, 1, Integer::sum);
		}
		check(symmetric, "both partners roll the same night");
		double apart = counts.getOrDefault(CouplePlan.Night.APART, 0) / (double)nights;
		double lower = counts.getOrDefault(CouplePlan.Night.LOWER_BED, 0) / (double)nights;
		check(Math.abs(apart - 0.20) < 0.005, "apart " + apart + " of nights (PFR-15: 20 %)");
		check(Math.abs(lower - 0.40) < 0.005, "lower partner's bed " + lower + " of nights (rest split evenly)");
		BlockPos bedA = new BlockPos(0, 64, 0);
		BlockPos bedB = new BlockPos(10, 64, 0);
		boolean agree = true;
		boolean sawShare = false;
		boolean sawApart = false;
		for (long n = 0; n < 200; n++) {
			BlockPos ta = CouplePlan.villagerBed(a, bedA, b, bedB, n);
			BlockPos tb = CouplePlan.villagerBed(b, bedB, a, bedA, n);
			if (CouplePlan.tonight(a, b, n) == CouplePlan.Night.APART) {
				agree &= ta.equals(bedA) && tb.equals(bedB);
				sawApart = true;
			} else {
				agree &= ta.equals(tb);
				sawShare = true;
			}
		}
		check(agree && sawShare && sawApart, "couple picks one bed on shared nights, their own on apart nights");
		check(CouplePlan.villagerBed(a, bedA, b, new BlockPos(49, 64, 0), firstShared(a, b)).equals(bedA), "partner bed 49 blocks away: not shared");
		BlockPos near48 = new BlockPos(48, 64, 0);
		BlockPos t48a = CouplePlan.villagerBed(a, bedA, b, near48, firstShared(a, b));
		BlockPos t48b = CouplePlan.villagerBed(b, near48, a, bedA, firstShared(a, b));
		check(t48a.equals(t48b), "partner bed 48 blocks away: shared");
		BlockPos own = new BlockPos(0, 64, 0);
		BlockPos spawn = new BlockPos(30, 64, 0);
		check(CouplePlan.playerSpouseBed(own, spawn, null).equals(spawn), "player spouse: spawn bed by default");
		check(CouplePlan.playerSpouseBed(own, spawn, new BlockPos(30, 64, 48)).equals(new BlockPos(30, 64, 48)), "player asleep 48 blocks from the spawn bed: joins (PFR-16)");
		check(CouplePlan.playerSpouseBed(own, spawn, new BlockPos(30, 64, 49)).equals(spawn), "player asleep 49 blocks from the spawn bed: stays in the spawn bed");
		check(CouplePlan.playerSpouseBed(own, null, new BlockPos(1, 64, 1)).equals(own), "no spawn bed: own bed");
		check(CouplePlan.playerSpouseBed(own, new BlockPos(129, 64, 0), null).equals(own), "spawn bed 129 blocks from own bed: own bed");
		check(CouplePlan.playerSpouseBed(own, new BlockPos(128, 64, 0), null).equals(new BlockPos(128, 64, 0)), "spawn bed 128 blocks away: used");
		check(CouplePlan.night(0) == 0 && CouplePlan.night(23999) == 0 && CouplePlan.night(24000) == 1 && CouplePlan.night(36000) == 1,
			"night number changes at sunrise only");
		System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static long firstShared(UUID a, UUID b) {
		long n = 0;
		while (CouplePlan.tonight(a, b, n) == CouplePlan.Night.APART) {
			n++;
		}
		return n;
	}
}
