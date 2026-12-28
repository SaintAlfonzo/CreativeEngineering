// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetRevival;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A pet bed revives the pets {@link PetRevival} filed. DI's own tick still serves requests from before that. */
@Mixin(value = PetBedBlockEntity.class, remap = false)
public abstract class DiPetBedRevivalMixin {

	@Inject(method = "tick", at = @At("HEAD"), remap = false)
	private static void creativecompat$revive(Level level, BlockPos pos, BlockState state, PetBedBlockEntity bed, CallbackInfo ci) {
		if (level instanceof ServerLevel server) PetRevival.bedTick(server, pos, state);
	}
}
