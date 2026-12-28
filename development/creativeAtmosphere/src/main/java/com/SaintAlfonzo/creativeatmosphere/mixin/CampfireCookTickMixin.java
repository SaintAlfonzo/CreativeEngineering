// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.CampfireOutputs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks the items a campfire pops while it cooks ({@link CampfireOutputs}), so {@code CampfireItemBurnMixin} does not
 * burn the campfire's own output. {@code cookTick} is {@code m_155306_}. Applied only with ItemPhysic
 * (AtmosphereMixinPlugin). SRG names, remap = false.
 */
@Mixin(value = CampfireBlockEntity.class, remap = false)
public abstract class CampfireCookTickMixin {

	@Inject(method = "m_155306_", at = @At("HEAD"), remap = false)
	private static void creativeatmosphere$cookStart(Level level, BlockPos pos, BlockState state, CampfireBlockEntity be, CallbackInfo ci) {
		CampfireOutputs.cooking = true;
	}

	@Inject(method = "m_155306_", at = @At("RETURN"), remap = false)
	private static void creativeatmosphere$cookEnd(Level level, BlockPos pos, BlockState state, CampfireBlockEntity be, CallbackInfo ci) {
		CampfireOutputs.cooking = false;
	}
}
