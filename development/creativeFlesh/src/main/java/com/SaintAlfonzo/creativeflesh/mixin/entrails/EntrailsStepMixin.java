// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.entrails;

import architectspalette.content.blocks.entrails.DrippyBlock;
import architectspalette.content.blocks.entrails.DrippySlabBlock;
import architectspalette.content.blocks.entrails.DrippyVerticalSlabBlock;
import com.SaintAlfonzo.creativeflesh.entrails.Entrails;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Entrails slow a walker like Porous Flesh (plan_flesh_that_hates.md 3.7, R11): BOP's {@code FleshBlock.stepOn}
 * multiplies horizontal motion by 0.95. Adds {@code stepOn} ({@code m_141947_}, empty in {@code Block}) to Architects'
 * Palette's Entrails classes; the vanilla {@code StairBlock} of the set hands {@code stepOn} to the Entrails block.
 */
@Mixin(value = {DrippyBlock.class, DrippySlabBlock.class, DrippyVerticalSlabBlock.class}, remap = false)
public abstract class EntrailsStepMixin {

	public void m_141947_(Level level, BlockPos pos, BlockState state, Entity entity) {
		entity.setDeltaMovement(entity.getDeltaMovement().multiply(Entrails.STEP_SLOWDOWN, 1.0, Entrails.STEP_SLOWDOWN));
	}
}
