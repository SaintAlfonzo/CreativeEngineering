// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.graph;

import java.util.Locale;

/**
 * The server's checks on a travel request, in the order they are made (brief misc_2026-12-17 section 13, the message
 * table). The game side fills {@link Facts}; this class only orders them, so the order is tested headless. The first
 * failing check is the answer; its key is what {@code /cpaths travel} prints.
 */
public final class TravelCheck {

	public enum Result {
		OK, OFF, NOT_LINKED, TOO_FAR, CHARTING, TRAVELING, FATIGUE, DIMENSION, VEHICLE, NO_TARGET, UNDISCOVERED, OTHER_NETWORK,
		NO_ACCESS, SIGN_GONE, UNSAFE;

		public String key() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * What the game found. {@code from*} is the sign the player travels from, {@code target*} the chosen one.
	 *
	 * @param active        the addon is on (the server has the donor file)
	 * @param fromLinked    the start sign is a sign on a network
	 * @param atStart       the player is within reach of the start sign
	 * @param charting      the player is charting a path
	 * @param traveling     a travel of this player is already under way
	 * @param fatigued      the player has Via Romana's travel fatigue
	 * @param dimensionOk   the dimension is in Via Romana 1.1.3's list
	 * @param vehicleOk     no vehicle, or one in Via Romana 1.1.3's list
	 * @param targetKnown   the target is a sign on a network in this dimension
	 * @param discovered    the player discovered the target
	 * @param sameNetwork   start and target are on one network
	 * @param access        the target is a destination this player may see
	 * @param targetStands  the target's sign block is still there
	 * @param safe          a safe place to stand was found next to the target
	 */
	public record Facts(boolean active, boolean fromLinked, boolean atStart, boolean charting, boolean traveling, boolean fatigued,
						boolean dimensionOk, boolean vehicleOk, boolean targetKnown, boolean discovered, boolean sameNetwork,
						boolean access, boolean targetStands, boolean safe) {
	}

	private TravelCheck() {
	}

	public static Result check(Facts f) {
		if (!f.active) return Result.OFF;
		if (!f.fromLinked) return Result.NOT_LINKED;
		if (!f.atStart) return Result.TOO_FAR;
		if (f.charting) return Result.CHARTING;
		if (f.traveling) return Result.TRAVELING;
		if (f.fatigued) return Result.FATIGUE;
		if (!f.dimensionOk) return Result.DIMENSION;
		if (!f.vehicleOk) return Result.VEHICLE;
		if (!f.targetKnown) return Result.NO_TARGET;
		if (!f.discovered) return Result.UNDISCOVERED;
		if (!f.sameNetwork) return Result.OTHER_NETWORK;
		if (!f.access) return Result.NO_ACCESS;
		if (!f.targetStands) return Result.SIGN_GONE;
		if (!f.safe) return Result.UNSAFE;
		return Result.OK;
	}
}
