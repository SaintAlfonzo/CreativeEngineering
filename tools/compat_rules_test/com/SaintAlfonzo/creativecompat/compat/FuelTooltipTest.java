// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.Checks;

public final class FuelTooltipTest {

	private FuelTooltipTest() {}

	public static void run() {
		Checks.eq("coal", FuelTooltip.count(1600), "8");
		Checks.eq("planks", FuelTooltip.count(300), "1.5");
		Checks.eq("one item", FuelTooltip.count(200), "1");
		Checks.eq("nothing", FuelTooltip.count(0), null);
		Checks.eq("less than a tenth", FuelTooltip.count(5), null);
		Checks.eq("unknown burn time", FuelTooltip.count(-1), null);
	}
}
