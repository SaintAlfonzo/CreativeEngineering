// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.compat.QuiverSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.common.inventory.container.CuriosContainer;

/**
 * Shift-click of a #curios:quiver item in the Curios screen tries the quiver slot, then belt, then back (temperature
 * #101, CS-180). Curios fills Curios slots in slot-type priority order, where back (80) comes before belt (180); moving
 * the presets would reorder every other item, so only quiver items take this path (compat/QuiverSlot#quickMove). Any
 * other click, or no free slot of the three, falls through to Curios. m_7648_ = quickMoveStack.
 */
@Mixin(value = CuriosContainer.class, remap = false)
public abstract class CuriosQuiverQuickMoveMixin {

	@Inject(method = "m_7648_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$quiverOrder(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack moved = QuiverSlot.quickMove((AbstractContainerMenu) (Object) this, index);
		if (moved != null) cir.setReturnValue(moved);
	}
}
