// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.foundation.utility.VecHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The map pixels of a curved track: Create 6 BezierConnection.rasterise, which 0.5.1 does not have. */
final class TrackCurve {
	/** A column of blocks, from the curve's first track. */
	record Cell(int x, int z) {
	}

	private TrackCurve() {
	}

	/** Cells from {@code turn}'s first track to the height of the track there. */
	static Map<Cell, Double> cells(BezierConnection turn) {
		Vec3 origin = Vec3.atLowerCornerOf(turn.tePositions.getFirst());
		Vec3 up = new Vec3(0, 3 / 16D, 0);
		Vec3 end1 = turn.starts.getFirst().subtract(origin).add(up);
		Vec3 end2 = turn.starts.getSecond().subtract(origin).add(up);
		double handle = turn.getHandleLength();
		return cells(end1, end2, turn.axes.getFirst().scale(handle).add(end1), turn.axes.getSecond().scale(handle).add(end2),
				turn.normals.getFirst(), turn.normals.getSecond(), turn.getSegmentCount(), turn.getStepLUT());
	}

	static Map<Cell, Double> cells(Vec3 end1, Vec3 end2, Vec3 handle1, Vec3 handle2, Vec3 normal1, Vec3 normal2, int segments, float[] lut) {
		Map<Cell, Double> heights = new HashMap<>();
		Vec3 center = end1.add(end2).scale(0.5);
		Cell prev = null;
		Cell prev2 = null;
		Cell prev3 = null;
		for (int i = 0; i < segments; i++) {
			float t = Mth.clamp((i + 0.5F) * lut[i] / segments, 0, 1);
			Vec3 normal = normal1.equals(normal2) ? normal1 : VecHelper.slerp(t, normal1, normal2);
			Vec3 pos = bezier(end1, end2, handle1, handle2, t).add(normal.scale(-0.25));
			BlockPos block = new BlockPos(pos);
			Cell cell = new Cell(block.getX(), block.getZ());
			Double there = heights.get(cell);
			if (there != null && there <= pos.y) continue;
			heights.put(cell, pos.y);
			if (there != null) continue;
			// one pixel wide: a corner of two steps loses its middle cell, the one further out where both could go
			if (prev3 != null) {
				boolean corner = isCorner(prev2, prev, cell);
				boolean cornerBefore = isCorner(prev3, prev2, prev);
				boolean prevFurther = distance(prev, center) > distance(prev2, center);
				if (cornerBefore && (!corner || !prevFurther)) {
					heights.remove(prev2);
					prev2 = prev;
					prev = cell;
					continue;
				}
				if (cornerBefore) {
					heights.remove(prev);
					prev = cell;
					continue;
				}
			}
			prev3 = prev2;
			prev2 = prev;
			prev = cell;
		}
		return heights;
	}

	private static Vec3 bezier(Vec3 p1, Vec3 p2, Vec3 q1, Vec3 q2, float t) {
		double s = 1 - t;
		return p1.scale(s * s * s).add(q1.scale(3 * s * s * t)).add(q2.scale(3 * s * t * t)).add(p2.scale(t * t * t));
	}

	private static double distance(Cell cell, Vec3 to) {
		return to.distanceToSqr(cell.x + 0.5, to.y, cell.z + 0.5);
	}

	private static boolean isCorner(Cell from, Cell via, Cell to) {
		int x1 = via.x - from.x;
		int z1 = via.z - from.z;
		int x2 = to.x - via.x;
		int z2 = to.z - via.z;
		return Math.abs(x1) + Math.abs(z1) == 1 && Math.abs(x2) + Math.abs(z2) == 1 && x1 != x2 && z1 != z2;
	}
}
