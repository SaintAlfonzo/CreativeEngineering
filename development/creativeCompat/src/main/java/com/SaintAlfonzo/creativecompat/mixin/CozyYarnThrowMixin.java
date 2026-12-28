// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatCare;
import net.cozy.cozysimprovedcats.entity.state.CatFetchTransfers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A thrown Yarn Ball wakes napping cats, which would not see it ({@link CatCare#thrown}). */
@Mixin(value = CatFetchTransfers.class, remap = false)
public abstract class CozyYarnThrowMixin {

	@Inject(method = "throwBall", at = @At("RETURN"), remap = false)
	private static void creativecompat$wakes(ServerLevel level, Player thrower, ItemStack held, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) CatCare.thrown(level, thrower);
	}
}
