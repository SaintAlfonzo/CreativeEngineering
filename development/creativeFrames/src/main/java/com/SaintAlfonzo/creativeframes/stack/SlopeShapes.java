// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.stack;

import com.copycatsplus.copycats.CCShapes;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableAABB;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The boxes of the copycat slopes as high as the slopes are drawn (plan CF31): Copycats+ stacks its steps to half of that. */
public final class SlopeShapes {

	private static final Map<CCShapes.MutableShape, VoxelShape> FULL = new ConcurrentHashMap<>();

	private SlopeShapes() {}

	public static VoxelShape full(CCShapes.MutableShape shape) {
		return FULL.computeIfAbsent(shape, SlopeShapes::make);
	}

	private static VoxelShape make(CCShapes.MutableShape shape) {
		CCShapes.MutableShape out = shape.copy();
		List<MutableAABB> boxes = out.boxes;
		// Of the three directions only the one the steps grow in has boxes of different length
		if (grows(boxes, b -> Math.abs(b.maxX - b.minX))) {
			boolean low = touches(boxes, b -> Math.min(b.minX, b.maxX));
			for (MutableAABB b : boxes) {
				double[] r = twice(b.minX, b.maxX, low);
				b.minX = r[0];
				b.maxX = r[1];
			}
		} else if (grows(boxes, b -> Math.abs(b.maxY - b.minY))) {
			boolean low = touches(boxes, b -> Math.min(b.minY, b.maxY));
			for (MutableAABB b : boxes) {
				double[] r = twice(b.minY, b.maxY, low);
				b.minY = r[0];
				b.maxY = r[1];
			}
		} else if (grows(boxes, b -> Math.abs(b.maxZ - b.minZ))) {
			boolean low = touches(boxes, b -> Math.min(b.minZ, b.maxZ));
			for (MutableAABB b : boxes) {
				double[] r = twice(b.minZ, b.maxZ, low);
				b.minZ = r[0];
				b.maxZ = r[1];
			}
		}
		return out.toShape();
	}

	private static boolean grows(List<MutableAABB> boxes, ToDoubleFunction<MutableAABB> length) {
		double min = boxes.stream().mapToDouble(length).min().orElse(0), max = boxes.stream().mapToDouble(length).max().orElse(0);
		return max - min > 1e-4 && max < 0.51;   // already full: a later Copycats+ version
	}

	private static boolean touches(List<MutableAABB> boxes, ToDoubleFunction<MutableAABB> low) {
		return boxes.stream().allMatch(b -> Math.abs(low.applyAsDouble(b)) < 1e-4);
	}

	private static double[] twice(double a, double b, boolean low) {
		double from = Math.min(a, b), to = Math.max(a, b);
		return low ? new double[] {0, 2 * to} : new double[] {1 - 2 * (1 - from), 1};
	}
}
