// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.dyeing.BlockOwners;
import net.minecraft.core.BlockPos;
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

/** Soap in the hand works only on blocks the player may edit ({@link BlockOwners}): claims, traders, owned blocks. */
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.events.overrides.SoapBehavior", remap = false)
public abstract class SupplementariesSoapBehaviorMixin {

	@Inject(method = "tryPerformingAction", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$onlyOwn(Level level, Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit,
										CallbackInfoReturnable<InteractionResult> cir) {
		BlockPos pos = hit.getBlockPos();
		if (!BlockOwners.mayEdit(level, player, hand, pos, level.getBlockState(pos))) cir.setReturnValue(InteractionResult.PASS);
	}
}
