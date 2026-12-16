// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlock;
import net.cozy.cozysimprovedcats.goals.CatNavigation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A cat's path home ends on the pet bed, not beside it ({@code m_60713_} is BlockState.is). */
@Mixin(value = CatNavigation.class, remap = false)
public abstract class CozyPetBedPathMixin {

	@Redirect(method = "createHomePath(Lnet/minecraft/core/BlockPos;II)Lnet/minecraft/world/level/pathfinder/Path;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;m_60713_(Lnet/minecraft/world/level/block/Block;)Z",
					remap = false), remap = false)
	private boolean creativecompat$petBed(BlockState state, Block catBed) {
		return state.is(catBed) || state.getBlock() instanceof PetBedBlock;
	}
}
