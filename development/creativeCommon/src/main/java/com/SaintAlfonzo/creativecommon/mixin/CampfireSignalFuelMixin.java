// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.campfire.CampfireRainInfo;

import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Signal smoke over rain-proof fuel (gameplay/misc #2): vanilla sets a campfire's {@code SIGNAL_FIRE}
 * state when the block below is a hay bale ({@code CampfireBlock#isSmokeSource}, {@code m_51323_}). A block in
 * {@code #creativecommon:campfire/rain_proof_fuel} (coal and charcoal blocks) counts too, so one tag drives both the
 * tall smoke and the rain rule (Creative Delight's CampfireRain). The hay bale stays a source. SRG name with
 * {@code remap = false}; the state updates on placement and on a neighbor update below, as in vanilla.
 */
@Mixin(value = CampfireBlock.class, remap = false)
public abstract class CampfireSignalFuelMixin {

	@Inject(method = "m_51323_", at = @At("RETURN"), cancellable = true)
	private void creativecommon$fuelSmokeSource(BlockState below, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && below.is(CampfireRainInfo.RAIN_PROOF_FUEL)) {
			cir.setReturnValue(true);
		}
	}
}
