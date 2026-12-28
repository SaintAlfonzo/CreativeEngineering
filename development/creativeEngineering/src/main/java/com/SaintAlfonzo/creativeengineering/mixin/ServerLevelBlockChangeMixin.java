// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin;

import com.SaintAlfonzo.creativeengineering.electrified.BlockChanges;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells electrified rows about block changes; toggled doors send no neighbor updates. {@code onBlockStateChange} is {@code m_6559_}. */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class ServerLevelBlockChangeMixin {

	@Inject(method = "m_6559_", at = @At("HEAD"))
	private void creativeengineering$rowChanged(BlockPos pos, BlockState old, BlockState now, CallbackInfo ci) {
		BlockChanges.changed((ServerLevel) (Object) this, pos, now);
	}
}
