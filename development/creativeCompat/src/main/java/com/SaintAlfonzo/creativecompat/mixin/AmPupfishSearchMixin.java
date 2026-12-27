// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Alex's Mobs searches for the world's one devils hole pupfish pool every 200 ticks instead of every 10, until it is
 * found; each try builds a column of terrain noise (mobs/tweaks #17, mob_block_tweaks.md). remap = false.
 */
@Mixin(targets = "com.github.alexthe666.alexsmobs.world.AMWorldData", remap = false)
public abstract class AmPupfishSearchMixin {

	@ModifyConstant(method = "tickPupfish", constant = @Constant(intValue = 10), require = 1, remap = false)
	private int creativecompat$searchEvery(int ticks) {
		return 200;
	}
}
