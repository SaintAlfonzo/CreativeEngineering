// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin;

import com.SaintAlfonzo.creativeengineering.electrified.Embeds;

import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.metal.EnergyConnectorBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The wire end of a connector embedded at the end of an electrified row: where a Feedthrough's wire meets it (electrified/Embeds, R79). */
@Mixin(value = EnergyConnectorBlockEntity.class, remap = false)
public abstract class EnergyConnectorOffsetMixin {

	@Inject(method = "getConnectionOffset", at = @At("HEAD"), cancellable = true)
	private void creativeengineering$embedded(ConnectionPoint here, ConnectionPoint other, WireType type, CallbackInfoReturnable<Vec3> cir) {
		Vec3 offset = Embeds.offset((BlockEntity) (Object) this);
		if (offset != null) cir.setReturnValue(offset);
	}
}
