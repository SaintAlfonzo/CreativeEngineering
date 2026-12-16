// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.surface.IceLandings;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Immersive Weathering's icicle columns look through the snow around their lower segments (row temperature #139). */
@Pseudo
@Mixin(targets = "com.ordana.immersive_weathering.blocks.IcicleBlock", remap = false)
public abstract class IwIcicleSnowMixin {

	@Redirect(method = {"isValidIciclePlacement", "calculateIcicleThickness"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/LevelReader;m_8055_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"),
			remap = false)
	private static BlockState creativeatmosphere$raw(LevelReader level, BlockPos pos) {
		return IceLandings.raw(level, pos);
	}
}
