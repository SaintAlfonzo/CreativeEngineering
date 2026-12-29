// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatSleepGoal;
import com.SaintAlfonzo.creativecompat.pets.PetGuard;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import net.cozy.cozysimprovedcats.entity.state.HomeRoutine;
import net.cozy.cozysimprovedcats.goals.CatHomeGoal;
import net.cozy.cozysimprovedcats.entity.state.CatWorldState;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A cat with a home naps 15 s after 5 minutes awake; here each tick of that nap lasts {@link CatSleepGoal#napStep}
 * ticks (PET-43). The saved nap clock refuses more than 300, so the count stays and its steps get longer. The second
 * {@code napTicks()} in {@code tick} is the one counted down. Also holds the guard's warning while the owner is away.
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

	/** A cat on guard marks nothing while its owner is away, like the other pets (owner). */
	@Inject(method = "warn", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$ownerAway(ServerLevel level, CatWorldState.Home home, CallbackInfo ci) {
		if (ModList.get().isLoaded("domesticationinnovation") && !PetGuard.ownerNear(cat, home.location().pos())) ci.cancel();
	}
}
