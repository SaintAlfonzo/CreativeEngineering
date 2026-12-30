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
		Checks.eq("far terrain", FogRules.span(96, 192, 128, true), new FogRules.Span(96, 192));
		Checks.eq("full at the render distance", FogRules.span(96, 192, 128, false), new FogRules.Span(64, 128));
		Checks.eq("long render distance", FogRules.span(96, 192, 256, false), new FogRules.Span(96, 192));
		Checks.eq("start past the end", FogRules.span(300, 192, 256, false), new FogRules.Span(191, 192));
		Checks.eq("vanilla's fog is replaced", FogRules.keepsOther(FogRules.vanillaEnd(128), 128, 192), false);
		Checks.eq("lava and blindness stay", FogRules.keepsOther(5, 128, 192), true);
		Checks.eq("a wider fog is replaced", FogRules.keepsOther(500, 128, 192), false);
		FogRules.Span span = FogRules.span(96, 192, 128, true);
		float off = 0;
		for (int blocks = 0; blocks < 400; blocks++) off = Math.max(off, Math.abs(FogRules.near(span, blocks) - FogRules.far(span, blocks)));
		Checks.eq("distant terrain has near terrain's fog, within 1.1%", off < 0.011F, true);
		Checks.eq("both clear at the start and full at the end", List.of(FogRules.near(span, 96), FogRules.far(span, 96), FogRules.near(span, 192), FogRules.far(span, 193)),
				List.of(0.0F, 0.0F, 1.0F, 1.0F));
	}
}
