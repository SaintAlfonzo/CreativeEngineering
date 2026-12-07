// SPDX-License-Identifier: GPL-3.0-only
// What a player's click on an occupied bed does (rows room-for-two-fork #4, #7, #8; rulings PFR-12, PFR-19 in
// feature_writeup/plan_performance.md): JOIN lies down beside the sleepers; KICK turns the player away and vanilla kicks
// the unrelated villager out; FULL turns the player away with vanilla's bed-occupied message and kicks nobody.
// Pure, so tools/test_room_for_two.sh can run it; SleepPlanner.blocksPlayer and BedBlockMixin read it.
package sircow.roomfortwo.util;

public final class JoinRule {
	public enum Result { JOIN, KICK, FULL }

	private JoinRule() {
	}

	// sleepers: everyone already asleep in the bed (not the clicking player); unrelatedVillager: one of them is a
	// villager that is not the player's MCA partner.
	public static Result playerClick(int sleepers, boolean unrelatedVillager) {
		if (sleepers >= BedSlots.CAPACITY) {
			return Result.FULL;
		}
		return unrelatedVillager ? Result.KICK : Result.JOIN;
	}
}
