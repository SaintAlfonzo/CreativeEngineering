// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat;

import com.SaintAlfonzo.creativecompat.storage.ShareTagContentsTest;
import com.SaintAlfonzo.creativecompat.client.title.TitlePanoramaTest;
import com.SaintAlfonzo.creativecompat.compat.FuelTooltipTest;
import com.SaintAlfonzo.creativecompat.compat.GoggleRulesTest;
import com.SaintAlfonzo.creativecompat.compat.StoredTerrainRulesTest;
import com.SaintAlfonzo.creativecompat.compat.WaystoneBreakingTest;
import com.SaintAlfonzo.creativecompat.compat.jei.ModShortcutsTest;
import com.SaintAlfonzo.creativecompat.corpse.CorpseHitTest;
import com.SaintAlfonzo.creativecompat.death.EndDeathLineTest;
import com.SaintAlfonzo.creativecompat.fog.FogRulesTest;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/** Offline checks of small rules in Creative Compat: tools/test_compat_rules.sh. */
public final class CompatRulesTest {

	private CompatRulesTest() {}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		FogRulesTest.run();
		StoredTerrainRulesTest.run();
		ModShortcutsTest.run();
		FuelTooltipTest.run();
		GoggleRulesTest.run();
		CorpseHitTest.run();
		EndDeathLineTest.run();
		WaystoneBreakingTest.run();
		TitlePanoramaTest.run();
		ShareTagContentsTest.run();
		Checks.end();
	}
}
