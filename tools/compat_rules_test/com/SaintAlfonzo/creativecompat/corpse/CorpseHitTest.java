// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.corpse;

import com.SaintAlfonzo.creativecompat.Checks;

public final class CorpseHitTest {

	private CorpseHitTest() {}

	public static void run() {
		Checks.eq("first hit", CorpseDecay.hit(CorpseDecay.PLAYER, 0, 2), new CorpseDecay.Hit(CorpseDecay.PLAYER, 1, false));
		Checks.eq("second hit", CorpseDecay.hit(CorpseDecay.PLAYER, 1, 2), new CorpseDecay.Hit(CorpseDecay.SKELETON, 0, false));
		Checks.eq("third hit", CorpseDecay.hit(CorpseDecay.SKELETON, 0, 2), new CorpseDecay.Hit(CorpseDecay.SKELETON, 1, false));
		Checks.eq("fourth hit", CorpseDecay.hit(CorpseDecay.SKELETON, 1, 2).gone(), true);
		Checks.eq("wither skeleton", CorpseDecay.hit(CorpseDecay.WITHERED, 1, 2).gone(), true);
		Checks.eq("one hit each", CorpseDecay.hit(CorpseDecay.PLAYER, 0, 1), new CorpseDecay.Hit(CorpseDecay.SKELETON, 0, false));
	}
}
