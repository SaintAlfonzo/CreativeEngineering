// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin;

import com.SaintAlfonzo.creativeengineering.coke.CokeContainerSlot;

import blusunrize.immersiveengineering.common.gui.CokeOvenMenu;

import net.minecraft.world.inventory.Slot;
import net.minecraftforge.items.SlotItemHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The coke oven screen's third slot ({@code addSlot}, {@code m_38897_}) also takes sawdust ({@link CokeContainerSlot}). */
@Mixin(value = CokeOvenMenu.class, remap = false)
public abstract class CokeOvenMenuMixin {

	@ModifyArg(method = "<init>", index = 0, at = @At(value = "INVOKE", ordinal = 2, remap = false,
			target = "Lblusunrize/immersiveengineering/common/gui/CokeOvenMenu;m_38897_(Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/world/inventory/Slot;"))
	private Slot creativeengineering$containerSlot(Slot slot) {
		return slot instanceof SlotItemHandler s ? new CokeContainerSlot(s.getItemHandler(), s.getSlotIndex(), s.x, s.y) : slot;
	}
}
