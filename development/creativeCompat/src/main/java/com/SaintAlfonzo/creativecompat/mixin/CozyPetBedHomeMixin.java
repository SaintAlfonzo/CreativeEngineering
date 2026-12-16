// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatHomes;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlockEntity;
import java.util.Optional;
import net.cozy.cozysimprovedcats.entity.state.CatHomeService;
import net.cozy.cozysimprovedcats.entity.state.CatWorldState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Domestication Innovation pet bed counts as a cat home ({@link CatHomes}). */
@Mixin(value = CatHomeService.class, remap = false)
public abstract class CozyPetBedHomeMixin {

	@Inject(method = "validBed", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativecompat$petBed(ServerLevel level, BlockPos pos,
			CallbackInfoReturnable<Optional<CatWorldState.Home>> cir) {
		if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null
				&& level.getBlockEntity(pos) instanceof PetBedBlockEntity bed) {
			cir.setReturnValue(CatHomes.home(level, bed));
		}
	}
}
