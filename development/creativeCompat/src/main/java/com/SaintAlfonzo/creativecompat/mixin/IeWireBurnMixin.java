// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecommon.effect.ShockRules;

import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler;
import it.unimi.dsi.fastutil.doubles.DoubleBinaryOperator;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Live wire shocks never burn a wire out, unless the shock drains the energy source to 0 (plan_shocked_electrified.md
 * R106). Immersive Engineering counts what a shock takes from each source toward the transfer on the wires to it,
 * which burns a wire over its rate; this counts it only for a source the shock emptied. Server thread.
 */
@Mixin(value = WireDamageHandler.class, remap = false)
public abstract class IeWireBurnMixin {

	/** Whether the source the shock took from last is empty now; the transfer of its path follows. */
	@Unique
	private boolean creativecompat$drained;

	@Redirect(method = "onCollided", at = @At(value = "INVOKE",
			target = "Lblusunrize/immersiveengineering/api/wires/localhandlers/EnergyTransferHandler$EnergyConnector;extractEnergy(I)V"))
	private void creativecompat$extract(EnergyTransferHandler.EnergyConnector source, int amount) {
		source.extractEnergy(amount);
		creativecompat$drained = ShockRules.burnsWires(source.getAvailableEnergy());
	}

	@Redirect(method = "onCollided", at = @At(value = "INVOKE",
			target = "Lit/unimi/dsi/fastutil/objects/Object2DoubleMap;mergeDouble(Ljava/lang/Object;DLit/unimi/dsi/fastutil/doubles/DoubleBinaryOperator;)D"))
	private double creativecompat$transfer(Object2DoubleMap<Object> transferred, Object connection, double energy,
			DoubleBinaryOperator sum) {
		return creativecompat$drained ? transferred.mergeDouble(connection, energy, sum) : transferred.getDouble(connection);
	}
}
