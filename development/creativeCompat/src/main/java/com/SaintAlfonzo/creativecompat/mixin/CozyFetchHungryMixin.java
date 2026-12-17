// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatCare;
import net.cozy.cozysimprovedcats.entity.behavior.CatBowlSeeking;
import net.cozy.cozysimprovedcats.entity.behavior.CatFetching;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A hungry cat fetches a Yarn Ball too, unless it has found food. Cozy's cats never fetch from hunger 50 down until fed
 * to 80, and an unfed cat is there within a day.
 */
@Mixin(value = CatFetching.class, remap = false)
public abstract class CozyFetchHungryMixin {

	@Redirect(method = "prepare", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/cozy/cozysimprovedcats/entity/behavior/CatBowlSeeking;wantsFood()Z"))
	private boolean creativecompat$onlyWithFoodFound(CatBowlSeeking seeking) {
		return CatCare.goesToEat(seeking);
	}
}
