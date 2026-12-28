// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Alex's Mobs' gorilla leaf search and grizzly bear beehive search look 16 blocks around instead of 32, a quarter of
 * the blocks (mobs/tweaks #17, mob_block_tweaks.md). The range is the {@code MoveToBlockGoal} constructor argument, so
 * the handler is static (it runs before {@code super(...)}). remap = false.
 */
@Mixin(targets = {
		"com.github.alexthe666.alexsmobs.entity.ai.GorillaAIForageLeaves",
		"com.github.alexthe666.alexsmobs.entity.ai.GrizzlyBearAIBeehive"
}, remap = false)
public abstract class AmSearchRangeMixin {

	@ModifyConstant(method = "<init>", constant = @Constant(intValue = 32), require = 1, remap = false)
	private static int creativecompat$halfRange(int range) {
		return 16;
	}
}
