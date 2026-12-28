// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.SoapyAir;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Supplementaries' bellows through a wet sponge beside a soap block wash what they blow at ({@link SoapyAir}). */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.block.tiles.BellowsBlockTile", remap = false)
public abstract class BellowsSoapyAirMixin {

	@Inject(method = "pushEntities", at = @At("HEAD"), remap = false)
	private void creativecompat$wash(Direction facing, float period, float range, Level level, CallbackInfo ci) {
		SoapyAir.blow(level, ((BlockEntity) (Object) this).getBlockPos(), facing, (int) range, true);
	}
}
