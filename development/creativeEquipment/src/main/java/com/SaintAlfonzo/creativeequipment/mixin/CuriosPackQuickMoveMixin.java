// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.compat.PackSlots;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/**
 * Shift-click order of the pack's slots in the Curios screen (compat/PackSlotRules.ORDERS: a quiver to the quiver slot,
 * then belt, then back; a spyglass to its slot, then belt; masks and goggles to Eyes, pipes to Mouth, then Head). Curios
 * fills its slots in slot-type priority order; moving the presets would reorder every other item, so only items with an
 * order take this path. Any other click, or no free slot of the order, falls through to Curios. m_7648_ = quickMoveStack.
 */
@Mixin(value = CuriosContainer.class, remap = false)
public abstract class CuriosPackQuickMoveMixin {

	@Inject(method = "m_7648_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$packOrder(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack moved = PackSlots.quickMove((AbstractContainerMenu) (Object) this, index);
		if (moved != null) cir.setReturnValue(moved);
	}
}
