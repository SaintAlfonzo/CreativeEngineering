// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** HullShapes against the cross sections of the real models (Create Deco train_hull.json, Design n' Decor .obj files). */
public final class HullShapesTest {

	private static int ok, failed;

	private static void check(boolean good, String what) {
		if (good) ok++;
		else failed++;
		System.out.println((good ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) throws Exception {
		String createDeco = args[0];
		String designDecor = args[1];
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();

		double hullHalf = jsonHalfWidth(createDeco, "assets/createdeco/models/block/train_hull.json");
		double[][] boiler = objSection(designDecor, "assets/design_decor/models/block/boilers/model.obj");
		double[][] large = objSection(designDecor, "assets/design_decor/models/block/boilers/large.obj");
		check(boiler.length == 8, "normal boiler model: " + boiler.length + " sides");
		check(large.length == 16, "large boiler model: " + large.length + " sides");
		check(Math.abs(hullHalf - 16) < 1e-3 && Math.abs(reach(boiler) - 16) < 0.01,
				"hull and normal boiler are 2 blocks wide (half " + hullHalf + " and " + reach(boiler) + " px)");
		check(Math.abs(reach(large) - 32) < 0.01, "large boiler is 4 blocks wide (half " + reach(large) + " px)");

		for (Axis axis : Axis.values()) {
			VoxelShape hull = HullShapes.hull(axis);
			for (Axis a : Axis.values()) {
				double lo = a == axis ? 0 : -0.5, hi = a == axis ? 1 : 1.5;
				check(hull.min(a) == lo && hull.max(a) == hi, "hull along " + axis + ": " + a + " " + hull.min(a) + " to " + hull.max(a));
			}
			double off = worst(boiler, 16, (x, y) -> inside(hull, axis, x / 16 + 0.5, y / 16 + 0.5));
			check(off < 1, "hull along " + axis + ": hitbox within " + Math.round(off * 100) / 100.0 + " px of the model, " + hull.toAabbs().size() + " boxes");

			// the nine blocks of a large boiler together are the model, and each part starts in its own block
			double offLarge = worst(large, 32, (x, y) -> {
				for (int a = -1; a <= 1; a++) {
					for (int b = -1; b <= 1; b++) {
						BlockPos at = across(axis, a, b);
						VoxelShape part = HullShapes.largePart(axis, at.getX(), at.getY(), at.getZ());
						if (inside(part, axis, x / 16 + 0.5 - a, y / 16 + 0.5 - b)) return true;
					}
				}
				return false;
			});
			check(offLarge < 1, "large boiler along " + axis + ": hitbox within " + Math.round(offLarge * 100) / 100.0 + " px of the model");
			check(HullShapes.largePart(axis, 0, 0, 0) == Shapes.block(), "large boiler along " + axis + ": the middle is a full block");

			// structure(): cardinal and corner blocks find the middle (end rods stand in for structure blocks, a lightning
			// rod for the large boiler)
			Map<BlockPos, BlockState> world = new HashMap<>();
			BlockPos middle = new BlockPos(5, 5, 5);
			world.put(middle, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.get(Direction.AxisDirection.NEGATIVE, axis)));
			for (Direction side : Direction.values()) {
				if (side.getAxis() == axis) continue;
				world.put(middle.relative(side), rod(side.getOpposite()));
				Direction next = side.getClockWise(axis);
				world.put(middle.relative(side).relative(next), rod(next.getOpposite()));
			}
			check(world.size() == 9, "8 structure blocks along " + axis);
			BlockGetter level = level(world);
			boolean right = true;
			for (BlockPos pos : world.keySet()) {
				if (pos.equals(middle)) continue;
				BlockPos d = pos.subtract(middle);
				right &= HullShapes.structure(world.get(pos), level, pos) == HullShapes.largePart(axis, d.getX(), d.getY(), d.getZ());
			}
			check(right, "structure blocks along " + axis + " take their own part");
			BlockPos corner = across(axis, 1, 1).offset(middle);
			AABB bounds = HullShapes.structure(world.get(corner), level, corner).bounds();
			BlockPos side = across(axis, 1, 0).offset(middle);
			AABB sideBounds = HullShapes.structure(world.get(side), level, side).bounds();
			System.out.println("     side part " + sideBounds + ", corner part " + bounds);
			world.remove(middle);
			check(HullShapes.structure(rod(Direction.UP), level, middle.below()) == Shapes.block(), "no middle: a full block");
		}
		System.out.println("     hull along z: " + HullShapes.hull(Axis.Z).toAabbs());
		System.out.println(failed == 0 ? "ALL " + ok + " OK" : failed + " FAILED");
		System.exit(failed == 0 ? 0 : 1);
	}

	private static BlockState rod(Direction facing) {
		return Blocks.END_ROD.defaultBlockState().setValue(DirectionalBlock.FACING, facing);
	}

	private static BlockPos across(Axis axis, int a, int b) {
		return switch (axis) {
			case X -> new BlockPos(0, a, b);
			case Y -> new BlockPos(a, 0, b);
			case Z -> new BlockPos(a, b, 0);
		};
	}

	private interface Section { boolean at(double x, double y); }

	private static boolean inside(VoxelShape shape, Axis axis, double a, double b) {
		for (AABB box : shape.toAabbs()) {
			double a0 = axis == Axis.X ? box.minY : box.minX, a1 = axis == Axis.X ? box.maxY : box.maxX;
			double b0 = axis == Axis.Z ? box.minY : box.minZ, b1 = axis == Axis.Z ? box.maxY : box.maxZ;
			if (a >= a0 && a < a1 && b >= b0 && b < b1) return true;
		}
		return false;
	}

	/** The farthest any point on one side only (model or hitbox) lies from the model's outline, in px. */
	private static double worst(double[][] polygon, int half, Section shape) {
		double worst = 0;
		for (double x = -half - 2 + 0.125; x < half + 2; x += 0.25) {
			for (double y = -half - 2 + 0.125; y < half + 2; y += 0.25) {
				double signed = Double.NEGATIVE_INFINITY;
				for (int i = 0; i < polygon.length; i++) {
					double[] p = polygon[i], q = polygon[(i + 1) % polygon.length];
					double ex = q[0] - p[0], ey = q[1] - p[1], len = Math.hypot(ex, ey);
					signed = Math.max(signed, ((x - p[0]) * ey - (y - p[1]) * ex) / len);
				}
				if (signed < 0 != shape.at(x, y)) worst = Math.max(worst, Math.abs(signed));
			}
		}
		return worst;
	}

	private static double reach(double[][] polygon) {
		double out = 0;
		for (double[] p : polygon) out = Math.max(out, Math.max(Math.abs(p[0]), Math.abs(p[1])));
		return out;
	}

	private static String read(String jar, String entry) throws Exception {
		try (ZipFile zip = new ZipFile(jar); InputStream in = zip.getInputStream(zip.getEntry(entry))) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	private static double jsonHalfWidth(String jar, String entry) throws Exception {
		JsonArray elements = JsonParser.parseString(read(jar, entry)).getAsJsonObject().getAsJsonArray("elements");
		double out = 0;
		for (JsonElement e : elements) {
			JsonObject o = e.getAsJsonObject();
			for (int i = 0; i < 2; i++) out = Math.max(out, o.getAsJsonArray("to").get(i).getAsDouble() - 8);
		}
		return out;
	}

	/** The outline of an .obj prism along y, in px from its middle, counter-clockwise; vertices inside it are left out. */
	private static double[][] objSection(String jar, String entry) throws Exception {
		List<double[]> points = new ArrayList<>();
		for (String line : read(jar, entry).split("\n")) {
			if (!line.startsWith("v ")) continue;
			String[] n = line.trim().split("\\s+");
			points.add(new double[]{Double.parseDouble(n[1]) * 16 - 8, Double.parseDouble(n[3]) * 16 - 8});
		}
		double far = points.stream().mapToDouble(p -> Math.hypot(p[0], p[1])).max().orElse(0);
		List<double[]> outline = new ArrayList<>();
		for (double[] p : points) {
			if (Math.hypot(p[0], p[1]) < far - 0.5) continue;
			if (outline.stream().noneMatch(o -> Math.hypot(o[0] - p[0], o[1] - p[1]) < 0.1)) outline.add(p);
		}
		outline.sort((p, q) -> Double.compare(Math.atan2(p[1], p[0]), Math.atan2(q[1], q[0])));
		return outline.toArray(new double[0][]);
	}

	private static BlockGetter level(Map<BlockPos, BlockState> world) {
		return new BlockGetter() {
			@Override public BlockEntity getBlockEntity(BlockPos pos) { return null; }
			@Override public BlockState getBlockState(BlockPos pos) { return world.getOrDefault(pos, Blocks.AIR.defaultBlockState()); }
			@Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
			@Override public int getHeight() { return 384; }
			@Override public int getMinBuildHeight() { return -64; }
		};
	}
}
