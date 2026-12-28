// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatSleepGoal;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.HomeRoutine;
import net.cozy.cozysimprovedcats.goals.CatHomeGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A cat with a home naps 15 s after 5 minutes awake; here each tick of that nap lasts {@link CatSleepGoal#napStep}
 * ticks (PET-43). The saved nap clock refuses more than 300, so the count stays and its steps get longer. The second
 * {@code napTicks()} in {@code tick} is the one counted down.
 */
@Mixin(value = CatHomeGoal.class, remap = false)
public abstract class CozyHomeNapMixin {

	@Shadow(remap = false)
	@Final
	private ImprovedCatEntity cat;

	@Redirect(method = "m_8037_", remap = false, at = @At(value = "INVOKE", ordinal = 1, remap = false,
			target = "Lnet/cozy/cozysimprovedcats/entity/state/HomeRoutine;napTicks()I"))
	private int creativecompat$longNap(HomeRoutine routine) {
		return routine.napTicks() + (cat.tickCount % CatSleepGoal.napStep() == 0 ? 0 : 1);
	}
}
