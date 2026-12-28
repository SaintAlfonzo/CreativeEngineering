// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatGifts;
import com.SaintAlfonzo.creativecompat.pets.MountBedBlock;
import com.SaintAlfonzo.creativecompat.pets.PetRevival;
import com.github.alexthe668.domesticationinnovation.server.block.PetBedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Any way a pet bed goes: player, explosion, piston, command (PetBedBlock declares no onRemove, so this adds one).
 * Horses, pets to DI too, link to the 2x2 beds only (PET-36), and a cat in a bed remembers it for its morning gifts.
 */
@Mixin(value = PetBedBlock.class, remap = false)
public abstract class DiPetBedRemovedMixin extends BaseEntityBlock {

	protected DiPetBedRemovedMixin(Properties properties) {
		super(properties);
	}

	/** {@code m_7892_} is entityInside. */
	@Inject(method = "m_7892_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$inBed(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
		if (entity instanceof AbstractHorse && !(state.getBlock() instanceof MountBedBlock)) {
			ci.cancel();
			return;
		}
		CatGifts.inBed(level, pos, entity);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
		if (!state.is(newState.getBlock()) && level instanceof ServerLevel server) PetRevival.bedRemoved(server, pos);
		super.onRemove(state, level, pos, newState, moved);
	}
}
