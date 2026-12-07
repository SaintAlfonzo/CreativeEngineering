// SPDX-License-Identifier: GPL-3.0-only
// Headless checks of the Room For Two fork's sleeping-villager hitbox (rows room-for-two-fork #2, #3;
// development/roomForTwo/src/main/java/sircow/roomfortwo/util/SleepingHitbox.java), run by tools/test_room_for_two.sh.
//   1. First bed slot: the same box as upstream 0.2.0's EntityMixin (bit for bit) for every bed facing.
//   2. A missing or vertical facing keeps the box.
//   3. Each slot's box lies on the side where LivingEntityRendererMixin draws that slot (vanilla's sleeping rotations
//      plus upstream's +-0.25 translate, through PoseStack); upstream's box for the second slot did not.
package sircow.roomfortwo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import sircow.roomfortwo.util.SleepingHitbox;

public class SleepingHitboxTest {
	static int fails = 0;

	static void check(boolean ok, String what) {
		System.out.println((ok ? "ok   " : "FAIL ") + what);
		if (!ok) {
			fails++;
		}
	}

	// Upstream 0.2.0 EntityMixin.roomfortwo$getExpandedSleepingBox, as recovered from the jar.
	static AABB upstream(AABB box, Direction facing) {
		AABB grown = box.inflate(0.175, 0.075, 0.175);
		if (facing == null || !facing.getAxis().isHorizontal()) {
			return box;
		}
		Direction sideways = facing.getCounterClockWise();
		return grown.move((double)facing.getStepX() * 0.2 + (double)sideways.getStepX() * -0.2, 0.2,
			(double)facing.getStepZ() * 0.2 + (double)sideways.getStepZ() * -0.2);
	}

	// LivingEntityRenderer.sleepDirectionToRotation (1.19.2).
	static float sleepRotation(Direction d) {
		switch (d) {
			case SOUTH: return 90.0F;
			case WEST: return 0.0F;
			case NORTH: return 270.0F;
			case EAST: return 180.0F;
			default: return 0.0F;
		}
	}

	// World offset of upstream's slot translate inside LivingEntityRenderer.setupRotations for a sleeping entity.
	static Vec3 renderOffset(Direction facing, int slot) {
		PoseStack pose = new PoseStack();
		pose.mulPose(Vector3f.YP.rotationDegrees(sleepRotation(facing)));
		pose.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
		pose.mulPose(Vector3f.YP.rotationDegrees(270.0F));
		pose.translate(slot % 2 == 0 ? -0.25 : 0.25, 0.0, -0.15F - (float)(slot / 2) * 0.4F);
		Vector4f origin = new Vector4f(0, 0, 0, 1);
		origin.transform(pose.last().pose());
		return new Vec3(origin.x(), origin.y(), origin.z());
	}

	static double sideways(Vec3 v, Direction facing) {
		Direction cw = facing.getClockWise();
		return v.x * cw.getStepX() + v.z * cw.getStepZ();
	}

	public static void main(String[] args) {
		// a sleeping villager: 0.2 x 0.2 pose box at the head block's center, y + 0.6875
		Vec3 pos = new Vec3(10.5, 64.6875, -3.5);
		AABB base = new AABB(pos.x - 0.1, pos.y, pos.z - 0.1, pos.x + 0.1, pos.y + 0.2, pos.z + 0.1);
		for (Direction facing : Direction.Plane.HORIZONTAL) {
			AABB ours = SleepingHitbox.grow(base, facing, SleepingHitbox.FIRST);
			check(ours.equals(upstream(base, facing)), facing + ": first slot box equals upstream 0.2.0");
			for (int slot = 0; slot < 4; slot++) {
				AABB box = SleepingHitbox.grow(base, facing, SleepingHitbox.sideOfSlot(slot));
				double boxSide = sideways(box.getCenter().subtract(base.getCenter()), facing);
				double drawnSide = sideways(renderOffset(facing, slot), facing);
				check(Math.signum(boxSide) == Math.signum(drawnSide) && Math.abs(drawnSide) > 0.2,
					facing + " slot " + slot + ": box side " + boxSide + " matches drawn side " + (float)drawnSide);
				if (slot == 1) {
					double upstreamSide = sideways(upstream(base, facing).getCenter().subtract(base.getCenter()), facing);
					check(Math.signum(upstreamSide) != Math.signum(drawnSide),
						facing + " slot 1: upstream box was on the other side (" + upstreamSide + ")");
				}
			}
			AABB middle = SleepingHitbox.grow(base, facing, SleepingHitbox.MIDDLE);
			check(Math.abs(sideways(middle.getCenter().subtract(base.getCenter()), facing)) < 1e-9, facing + ": middle box centered");
		}
		check(SleepingHitbox.grow(base, null, SleepingHitbox.FIRST) == base, "no facing: box unchanged");
		check(SleepingHitbox.grow(base, Direction.UP, SleepingHitbox.FIRST) == base, "facing up: box unchanged");
		check(SleepingHitbox.sideOfSlot(0) == SleepingHitbox.FIRST && SleepingHitbox.sideOfSlot(1) == SleepingHitbox.SECOND
			&& SleepingHitbox.sideOfSlot(2) == SleepingHitbox.FIRST && SleepingHitbox.sideOfSlot(3) == SleepingHitbox.SECOND, "slot parity -> side");
		System.out.println(fails == 0 ? "ALL OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}
}
