// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.surface.IceLandings;

import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Snow layers fill standing icicles and ice crystals (rows temperature #138, #139): they are in
 * {@code #snowrealmagic:containables}, and Snow! Real Magic's test for a block entity, which refuses every state of
 * Immersive Weathering's icicle, reads as "refuse" only for the ones that hang.
 */
@Pseudo
@Mixin(targets = "snownee.snow.Hooks", remap = false)
public abstract class SrmIcicleMixin {

	@Redirect(method = {"canContainState", "convert"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;m_155947_()Z"), remap = false, require = 0)
	private static boolean creativeatmosphere$standing(BlockState state) {
		Boolean takes = IceLandings.takesSnow(state);
		return takes == null ? state.hasBlockEntity() : !takes;
	}
}
