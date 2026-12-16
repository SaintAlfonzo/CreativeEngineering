// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetNet;
import com.github.alexthe668.domesticationinnovation.server.block.WaywardLanternBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A Wayward Lantern brings back the pets in {@link PetNet}. DI's own tick still serves requests from before that. */
@Mixin(value = WaywardLanternBlockEntity.class, remap = false)
public abstract class DiLanternMixin {

	@Inject(method = "tick", at = @At("HEAD"), remap = false)
	private static void creativecompat$bringBack(Level level, BlockPos pos, BlockState state, WaywardLanternBlockEntity lantern, CallbackInfo ci) {
		if (level instanceof ServerLevel server) PetNet.lanternTick(server, pos);
	}
}
