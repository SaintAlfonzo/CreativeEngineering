// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.compat;

import com.cazsius.solcarrot.tracking.CapabilityHandler;
import com.cazsius.solcarrot.tracking.FoodList;
import com.cazsius.solcarrot.tracking.MaxHealthHandler;
import net.minecraft.server.level.ServerPlayer;

/**
 * Carrot Edition half of {@code /solrp reset <players> carrot}. Touches Carrot classes: call only when solcarrot is
 * loaded.
 */
public final class CarrotReset {
	/** What {@code /foodlist clear} does, plus a health update so earned bonus hearts go at once. */
	public static void clear(ServerPlayer p) {
		FoodList.get(p).clearFood();
		CapabilityHandler.syncFoodList(p);
		MaxHealthHandler.updateFoodHPModifier(p);
	}

	private CarrotReset() {}
}
