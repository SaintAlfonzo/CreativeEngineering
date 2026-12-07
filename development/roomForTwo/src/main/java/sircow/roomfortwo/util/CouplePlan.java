// SPDX-License-Identifier: GPL-3.0-only
// Where couples sleep tonight (row room-for-two-fork #5, rulings PFR-12, PFR-15, PFR-16 in
// feature_writeup/plan_performance.md). Villager couples (married or engaged) each keep their own bed; each night they
// share one of the two, or sleep apart one night in five. The roll comes from the couple and the night alone, so both
// partners reach the same answer without saving anything. A villager married or engaged to a player sleeps in the
// player's spawn bed, and in the player's bed for the night when that bed is within 48 blocks of the spawn bed.
// Pure apart from BlockPos, so tools/test_room_for_two.sh can run it.
package sircow.roomfortwo.util;

import java.util.UUID;
import net.minecraft.core.BlockPos;

public final class CouplePlan {
	public static final double APART_CHANCE = 0.20;
	public static final int PLAYER_BED_RANGE = 48;
	// Partners' beds farther apart than this are not shared (the walk could fail and make the villager give up its own
	// home); owner question, see room-for-two-fork #5.
	public static final int SHARE_RANGE = 48;
	// A player's spawn bed farther than this from the spouse's own bed is not used, for the same reason.
	public static final int SPAWN_BED_RANGE = 128;

	public enum Night { APART, LOWER_BED, HIGHER_BED }

	private CouplePlan() {
	}

	// Night number of a level's day time: changes at sunrise (day time 0, 24000, ...), so one night keeps one number.
	public static long night(long dayTime) {
		return Math.floorDiv(dayTime, 24000L);
	}

	// Tonight's plan for a villager couple; LOWER_BED is the bed of the partner with the lower UUID. Same answer for
	// (a, b) and (b, a).
	public static Night tonight(UUID a, UUID b, long night) {
		UUID lo = a.compareTo(b) <= 0 ? a : b;
		UUID hi = lo == a ? b : a;
		long h = mix(lo.getMostSignificantBits() ^ mix(lo.getLeastSignificantBits() ^ mix(hi.getMostSignificantBits()
			^ mix(hi.getLeastSignificantBits() ^ mix(night)))));
		double roll = (h >>> 11) * 0x1.0p-53;
		if (roll < APART_CHANCE) {
			return Night.APART;
		}
		return (h & 1L) == 0L ? Night.LOWER_BED : Night.HIGHER_BED;
	}

	// The bed a villager couple member walks to tonight: its own, or the partner's.
	public static BlockPos villagerBed(UUID self, BlockPos ownBed, UUID partner, BlockPos partnerBed, long night) {
		if (partnerBed == null || !within(ownBed, partnerBed, SHARE_RANGE)) {
			return ownBed;
		}
		Night plan = tonight(self, partner, night);
		if (plan == Night.APART) {
			return ownBed;
		}
		boolean selfLower = self.compareTo(partner) <= 0;
		return (plan == Night.LOWER_BED) == selfLower ? ownBed : partnerBed;
	}

	// The bed a player's spouse walks to: the player's bed when the player sleeps within 48 blocks of the spawn bed,
	// else the spawn bed; its own bed when the spawn bed is missing or too far from it.
	public static BlockPos playerSpouseBed(BlockPos ownBed, BlockPos spawnBed, BlockPos playerSleepingBed) {
		if (spawnBed == null || !within(ownBed, spawnBed, SPAWN_BED_RANGE)) {
			return ownBed;
		}
		if (playerSleepingBed != null && within(spawnBed, playerSleepingBed, PLAYER_BED_RANGE)) {
			return playerSleepingBed;
		}
		return spawnBed;
	}

	public static boolean within(BlockPos a, BlockPos b, int blocks) {
		return a.distSqr(b) <= (double)blocks * blocks;
	}

	// SplitMix64 finalizer.
	private static long mix(long z) {
		z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
		z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
		return z ^ (z >>> 31);
	}
}
