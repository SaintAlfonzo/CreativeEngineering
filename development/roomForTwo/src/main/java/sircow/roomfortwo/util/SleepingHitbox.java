// SPDX-License-Identifier: GPL-3.0-only
// The sleeping-villager hitbox of Room For Two (rows room-for-two-fork #2, #3). Numbers from upstream 0.2.0's
// EntityMixin (MIT, see NOTICE-upstream-MIT.txt): grown by 0.175 / 0.075 / 0.175, moved up 0.2, 0.2 toward the bed's
// head and 0.2 to the sleeper's side of the bed. Pure apart from forSleeper, so tools/test_room_for_two.sh can run it.
package sircow.roomfortwo.util;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public final class SleepingHitbox {
	public static final double GROW_XZ = 0.175;
	public static final double GROW_Y = 0.075;
	public static final double SHIFT = 0.2;
	// Sides of the bed, seen from the sleeper's head toward the bed's foot: FIRST is the side of the bed facing's
	// clockwise direction (slot 0 renders there), SECOND the other (slot 1), MIDDLE the center line (the face-up
	// sleeper of row #3, BedSlots.MIDDLE).
	public static final int FIRST = 1;
	public static final int SECOND = -1;
	public static final int MIDDLE = 0;

	private SleepingHitbox() {
	}

	// The bed slot's side, as LivingEntityRendererMixin and GameRendererMixin pick it (slot % 2; BedSlots.MIDDLE face-up).
	public static int sideOfSlot(int slot) {
		if (slot == BedSlots.MIDDLE) {
			return MIDDLE;
		}
		return slot % 2 == 0 ? FIRST : SECOND;
	}

	public static AABB forSleeper(AABB box, LivingEntity sleeper) {
		return grow(box, sleeper.getBedOrientation(), sideOfSlot(BedOccupancyTracker.getSlot(sleeper)));
	}

	// box: the awake-size box at the sleeping position; facing: the bed's FACING (foot to head). A missing or vertical
	// facing keeps the box as it is, as upstream did.
	public static AABB grow(AABB box, Direction facing, int side) {
		if (facing == null || !facing.getAxis().isHorizontal()) {
			return box;
		}
		Direction sideways = facing.getClockWise();
		return box.inflate(GROW_XZ, GROW_Y, GROW_XZ).move(
			(double)facing.getStepX() * SHIFT + (double)sideways.getStepX() * SHIFT * side,
			SHIFT,
			(double)facing.getStepZ() * SHIFT + (double)sideways.getStepZ() * SHIFT * side
		);
	}
}
