// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.dyeing.WorldDye;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Supplementaries' "dye blocks" tweak ({@code [tweaks.dye_blocks]}) swaps any block in a Moonlight color set for its
 * dyed sibling and drops the block entity: a sack lost its contents, a banner its patterns, a bed changed one half.
 * {@link WorldDye} answers the click instead. It carries block entities over where that was shown safe, and passes
 * everywhere else, so the click falls through to the block's own use (a canvas sign dyes its text, like any sign).
 */
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.events.overrides.DyeBehavior", remap = false)
public abstract class SupplementariesDyeBlocksMixin {

	@Inject(method = "tryPerformingAction", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeengineering$dyeWithContents(Level level, Player player, InteractionHand hand, ItemStack stack,
													 BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		cir.setReturnValue(WorldDye.dye(level, player, hand, stack, hit));
	}
}
