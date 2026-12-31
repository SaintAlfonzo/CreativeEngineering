// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.fog;

import java.util.List;
import java.util.Map;

import com.SaintAlfonzo.creativecompat.Checks;

public final class FogRulesTest {

	private FogRulesTest() {}

	public static void run() {
		Checks.eq("colors", FogRules.colors(List.of("minecraft:nether_wastes=5A0C08", "bad", "a:b=12345", "a:b=000000", "a:b=0000ff")),
				Map.of("minecraft:nether_wastes", 0x5A0C08, "a:b", 0xFF));
		Checks.eq("distances", FogRules.distances(List.of("minecraft:basalt_deltas=64", "bad", "a:b=", "a:b=12345", "a:b=80", "a:b=96")),
				Map.of("minecraft:basalt_deltas", 64, "a:b", 96));
		Checks.eq("full at 8 chunks", FogRules.span(96, 128, 256), new FogRules.Span(96, 128));
		Checks.eq("an earlier start", FogRules.span(64, 128, 256), new FogRules.Span(64, 128));
		Checks.eq("the same at render distance 8", FogRules.span(96, 128, 128), new FogRules.Span(96, 128));
		Checks.eq("a short render distance: the last quarter fades", FogRules.span(96, 128, 64), new FogRules.Span(48, 64));
		Checks.eq("end 0: full at the render distance", FogRules.span(96, 0, 256), new FogRules.Span(96, 256));
		Checks.eq("a set end past the drawn world", FogRules.span(96, 512, 128), new FogRules.Span(96, 128));
		Checks.eq("vanilla's fog is replaced", FogRules.keepsOther(FogRules.vanillaEnd(256), 256, 128), false);
		Checks.eq("lava and blindness stay", FogRules.keepsOther(5, 128, 128), true);
		Checks.eq("a wider fog is replaced", FogRules.keepsOther(500, 128, 128), false);
		FogRules.Span span = new FogRules.Span(FogRules.END_START * 96 * 16, 96 * 16);
		float off = 0;
		for (int blocks = 0; blocks < 3000; blocks++) off = Math.max(off, Math.abs(FogRules.near(span, blocks) - FogRules.far(span, blocks)));
		Checks.eq("the End's distant fog follows the game's curve, within 1.1%", off < 0.011F, true);
		Checks.eq("clear at the outer islands, full at 96 chunks", List.of(FogRules.far(span, 998), FogRules.far(span, 1537)), List.of(0.0F, 1.0F));
	}
}
