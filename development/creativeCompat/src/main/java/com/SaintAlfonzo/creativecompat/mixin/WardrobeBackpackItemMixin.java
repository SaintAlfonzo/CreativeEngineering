// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Wardrobe's backpacks are for looks: an empty one does not open. One that still holds things opens, to take them out;
 * nothing goes in any more (WardrobeBackpackSlotMixin, WardrobeBackpackItemHandlerMixin, WardrobeBackpackBlockEntityMixin). */
@Mixin(targets = {"net.mcreator.warbrode.item.BackpackItem", "net.mcreator.warbrode.item.LargeBackpackItem", "net.mcreator.warbrode.item.TravelBackpackItem"}, remap = false)
public abstract class WardrobeBackpackItemMixin {

	@Inject(method = "m_7203_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$emptyStaysShut(Level level, Player player, InteractionHand hand,
			CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
		ItemStack stack = player.getItemInHand(hand);
		IItemHandler items = stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
		if (items == null) return;
		for (int i = 0; i < items.getSlots(); i++) {
			if (!items.getStackInSlot(i).isEmpty()) return;
		}
		cir.setReturnValue(InteractionResultHolder.pass(stack));
	}
}
