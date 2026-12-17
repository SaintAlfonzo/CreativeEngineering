// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Draws tracks into {@link TrainMapPixels} (Create 6 TrainMapManager.renderPhase and highlightYDifferences): a colored line with
 * a darker lower edge and a black outline; the higher of two crossing tracks stays on top and shades the other. Every track is
 * drawn once per phase.
 */
final class TrackPainter {
	static final int OUTLINES = 0;
	static final int STRAIGHTS = 1;
	static final int CURVES = 2;

	private static final int BLACK = 0xFF000000;
	private static final int PORTAL_FRAME = 0xFF4C2D5B;
	private static final int PORTAL = 0xFFFF7FD6;

	private final TrainMapPixels map;
	private final TrainMapColor color;
	private final int minY;
	private final List<int[]> crossings = new ArrayList<>();

	TrackPainter(TrainMapPixels map, TrainMapColor color, int minY) {
		this.map = map;
		this.color = color;
		this.minY = minY;
	}

	/** A track's height as alpha: never so low that the pixel is gone. */
	int height(double y) {
		return Mth.clamp(32 + Mth.floor((y - minY) / 4), 0, 255);
	}

	private void line(int x, int z, int height) {
		int there = map.heightAt(x, z);
		if (there > 0 && there != height) crossings.add(new int[] {x, z});
		if (there <= height) map.set(x, z, TrainMapPixels.withHeight(height, color.track));
	}

	void portal(int phase, Vec3 at) {
		int x = Mth.floor(at.x);
		int z = Mth.floor(at.z);
		if (phase == OUTLINES) {
			map.fill(x - 3, z - 2, x + 3, z + 2, BLACK);
			map.fill(x - 2, z - 3, x + 2, z + 3, BLACK);
		}
		if (phase != STRAIGHTS) return;
		int height = height(at.y);
		for (int xi = x - 2; xi <= x + 2; xi++) {
			for (int zi = z - 2; zi <= z + 2; zi++) {
				int there = map.heightAt(xi, zi);
				if (there > 0 && there != height) crossings.add(new int[] {xi, zi});
				boolean frame = Mth.square(xi - x) + Mth.square(zi - z) > 2;
				if (there <= height) map.set(xi, zi, TrainMapPixels.withHeight(height, frame ? PORTAL_FRAME : PORTAL));
			}
		}
	}

	void straight(int phase, Vec3 from, Vec3 to) {
		if (phase == CURVES) return;
		int dirX = Mth.sign(to.x - from.x);
		int dirZ = Mth.sign(to.z - from.z);
		// a node sits on the edge between two blocks: an eighth inward is inside the track's own block
		double x1 = from.x + dirX * 0.125;
		double z1 = from.z + dirZ * 0.125;
		double x2 = to.x - dirX * 0.125;
		double z2 = to.z - dirZ * 0.125;
		int x = Mth.floor(x1);
		int z = Mth.floor(z1);
		double length = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1));
		boolean diagonal = dirX != 0 && dirZ != 0;
		if (phase == OUTLINES && !diagonal) {
			int minX = Math.min(x, Mth.floor(x2));
			int minZ = Math.min(z, Mth.floor(z2));
			int maxX = Math.max(x, Mth.floor(x2));
			int maxZ = Math.max(z, Mth.floor(z2));
			map.fill(minX - 1, minZ, maxX + 1, maxZ, BLACK);
			map.fill(minX, minZ - 1, maxX, maxZ + 1, BLACK);
			return;
		}
		double rise = length == 0 ? 0 : (to.y - from.y) / length;
		for (int step = 0; step <= length; step++, x += dirX, z += dirZ) {
			if (phase == OUTLINES) {
				map.fill(x - 1, z, x + 1, z + 1, BLACK);
				map.fill(x, z - 1, x, z + 2, BLACK);
				continue;
			}
			int height = height(from.y + step * rise);
			line(x, z, height);
			if (diagonal && map.heightAt(x, z + 1) < height) map.set(x, z + 1, TrainMapPixels.withHeight(height, color.edge));
		}
	}

	/** @param cells the curve's pixels from {@code x, z} to the track's height over {@code y} */
	void curve(int phase, int x0, int y0, int z0, Map<TrackCurve.Cell, Double> cells) {
		if (phase == STRAIGHTS) return;
		cells.forEach((cell, up) -> {
			int x = x0 + cell.x();
			int z = z0 + cell.z();
			if (phase == OUTLINES) {
				map.fill(x - 1, z, x + 1, z, BLACK);
				map.fill(x, z - 1, x, z + 1, BLACK);
			} else {
				line(x, z, curveHeight(y0, up));
			}
		});
		if (phase == OUTLINES) return;
		// the darker edge below each step of the line
		cells.forEach((cell, up) -> {
			int x = x0 + cell.x();
			int z = z0 + cell.z() + 1;
			int height = curveHeight(y0, up);
			if (!continues(x + 1, z, height) && !continues(x - 1, z, height)) return;
			int there = map.heightAt(x, z);
			if (there > 0 && there != height) crossings.add(new int[] {x, z - 1});
			if (there >= height) return;
			map.set(x, z, TrainMapPixels.withHeight(height, color.edge));
			if (map.isEmpty(x + 1, z)) map.set(x + 1, z, BLACK);
			if (map.isEmpty(x - 1, z)) map.set(x - 1, z, BLACK);
			if (map.isEmpty(x, z + 1)) map.set(x, z + 1, BLACK);
		});
	}

	private int curveHeight(int y0, double up) {
		return height(Mth.floor(y0 + up + 0.5));
	}

	private boolean continues(int x, int z, int height) {
		return map.is(x, z, color.track) && Math.abs(map.heightAt(x, z) - height) <= 1;
	}

	/** After the last phase: the shade beside a track that crosses over another. */
	void shadeCrossings() {
		for (int[] at : crossings) {
			int height = map.heightAt(at[0], at[1]);
			if (height == 0) continue;
			for (int x = at[0] - 2; x <= at[0] + 2; x++) {
				for (int z = at[1] - 2; z <= at[1] + 2; z++) {
					if (map.heightAt(x, z) >= height) continue;
					if (map.is(x, z, color.track)) map.set(x, z, TrainMapPixels.withHeight(height, color.edge));
					else if (map.is(x, z, color.edge)) map.set(x, z, TrainMapPixels.withHeight(height, color.shadow));
				}
			}
		}
	}
}
