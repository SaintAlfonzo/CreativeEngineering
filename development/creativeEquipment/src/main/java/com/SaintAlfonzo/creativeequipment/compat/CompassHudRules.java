// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import java.util.Locale;

/**
 * Where the worn compass is drawn and how its distance reads (creative-compat-publish #52). Plain Java, checked by
 * tools/test_pack_slots.sh; drawn by compat/client/CompassHud.
 */
public final class CompassHudRules {

	private CompassHudRules() {
	}

	/** Item x of vanilla's offhand box from the screen's middle: the place one slot left of the hotbar. */
	private static final int ONE_SLOT_LEFT = -117;
	private static final int SLOT = 20;
	/** From this many blocks on the distance is given in km. */
	private static final int KM_FROM = 10000;

	/**
	 * x of the compass item. One more slot left when that place is taken: by the offhand box (right-handed, offhand not
	 * empty), or, left-handed, by the Thermometer's gauge and the attack indicator, which vanilla and Creative Atmosphere
	 * put on that side.
	 */
	public static int itemX(int screenWidth, boolean leftHanded, boolean offhandEmpty) {
		boolean taken = leftHanded || !offhandEmpty;
		return screenWidth / 2 + ONE_SLOT_LEFT - (taken ? SLOT : 0);
	}

	/** Same row as the hotbar's items. */
	public static int itemY(int screenHeight) {
		return screenHeight - 19;
	}

	/** Blocks between two points seen from above, as the needle points: "85 m", "12.3 km". */
	public static String distance(double dx, double dz) {
		long blocks = Math.round(Math.sqrt(dx * dx + dz * dz));
		return blocks < KM_FROM ? blocks + " m" : String.format(Locale.ROOT, "%.1f km", blocks / 1000.0);
	}
}
