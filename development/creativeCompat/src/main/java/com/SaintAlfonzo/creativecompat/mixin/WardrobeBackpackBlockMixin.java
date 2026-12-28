// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A placed Wardrobe backpack that is empty does not open (see WardrobeBackpackItemMixin). Sneaking with an empty hand
 * still picks it up. Decided on the server: the client does not know the contents. */
@Mixin(targets = {"net.mcreator.warbrode.block.BackpackBlockBlock", "net.mcreator.warbrode.block.LargeBackpackBlockBlock", "net.mcreator.warbrode.block.TravelBackpackBlockBlock"}, remap = false)
public abstract class WardrobeBackpackBlockMixin {

	@Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$emptyStaysShut(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		if (level.isClientSide || player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) return;
		if (level.getBlockEntity(pos) instanceof Container items && items.isEmpty()) cir.setReturnValue(InteractionResult.PASS);
	}
}
