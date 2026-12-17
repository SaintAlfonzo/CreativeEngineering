// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.UUID;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How a carriage is put together from the sheet's 16 x 16 pieces (Create 6 TrainMapManager.drawTrains). */
final class CarriageSprite {
	static final int PIECE = 16;
	/** Pixels from one middle piece to the next, per turn. */
	private static final int[] STEP_X = {0, 1, 2, 2, 3, -2, -2, -1};
	private static final int[] STEP_Y = {3, 2, 2, 1, 0, 1, 2, 2};
	private static final int COLORS = 16;
	private static final int COLORS_PER_ROW = 4;
	private static final float SQRT_5 = Mth.sqrt(5);
	private static final float SQRT_8 = 2 * Mth.SQRT_OF_TWO;

	/** Eighths of a half turn. */
	final int turn;
	final int pieces;

	CarriageSprite(int turn, int length) {
		this.turn = turn;
		double middle = switch (turn) {
			case 0, 4 -> (length - 2) / 3.0;
			case 2, 6 -> (length - (5 - SQRT_8)) / SQRT_8;
			default -> (length - (5 - SQRT_5)) / SQRT_5;
		};
		pieces = Math.max(2, 2 + Mth.floor(middle + 0.5));
	}

	static int turn(Vec3 front, Vec3 rear) {
		return Mth.positiveModulo(Mth.floor(0.5 + Math.toDegrees(Math.atan2(rear.x - front.x, rear.z - front.z)) / 22.5), 8);
	}

	/** Create 0.5.1 has no color per train to pick, so it follows from the train's id. */
	static int color(UUID train) {
		return Math.floorMod(train.hashCode(), COLORS);
	}

	float pivotX() {
		return 7.5F + (pieces - 3) * STEP_X[turn] / 2F;
	}

	float pivotY() {
		return 6.5F + (pieces - 3) * STEP_Y[turn] / 2F;
	}

	int x(int piece) {
		return step(piece) * STEP_X[turn];
	}

	int y(int piece) {
		return step(piece) * STEP_Y[turn] - 3;
	}

	/** The sheet's end pieces already stand one step out. */
	private int step(int piece) {
		return piece == 0 ? 0 : piece == pieces - 1 ? piece - 2 : piece - 1;
	}

	int sheetX(int color) {
		return turn * PIECE + color % COLORS_PER_ROW * 8 * PIECE;
	}

	int sheetY(int color, int piece) {
		int row = piece == 0 ? 1 : piece == pieces - 1 ? 2 : 3;
		return row * PIECE + color / COLORS_PER_ROW * 4 * PIECE;
	}

	/** Whether a point, from the carriage's middle, is on it. */
	boolean contains(double x, double y) {
		int width = 8 + (pieces - 3) * Math.abs(STEP_X[turn]);
		int height = 12 + (pieces - 3) * STEP_Y[turn];
		return Math.abs(x) < width / 2.0 + 1 && Math.abs(y + 3) < height / 2.0 + 1;
	}
}
