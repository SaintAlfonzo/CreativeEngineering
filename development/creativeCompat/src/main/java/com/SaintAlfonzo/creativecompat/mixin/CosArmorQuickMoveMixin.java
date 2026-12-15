// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import lain.mods.cos.impl.inventory.ContainerCosArmor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shift-click armor on the Cosmetic Armor screen fills its cosmetic slot first (creative-compat-publish #43); the mod
 * wears it as real armor. With the cosmetic slot taken the mod's own order follows. Slots: 9 to 45 the player's
 * inventory, hotbar and offhand, 46 to 49 the cosmetic helmet to boots. Applied only with Cosmetic Armor Reworked
 * (CompatMixinPlugin). SRG: m_7648_ = quickMoveStack.
 */
@Mixin(value = ContainerCosArmor.class, remap = false)
public abstract class CosArmorQuickMoveMixin extends AbstractContainerMenu {

	private CosArmorQuickMoveMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Inject(method = "m_7648_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$cosmeticFirst(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (index < 9 || index > 45) return;
		Slot from = this.slots.get(index);
		ItemStack stack = from.getItem();
		if (stack.isEmpty()) return;
		EquipmentSlot type = Mob.getEquipmentSlotForItem(stack);
		if (type.getType() != EquipmentSlot.Type.ARMOR) return;
		int to = 49 - type.getIndex();
		if (this.slots.get(to).hasItem()) return;
		ItemStack before = stack.copy();
		if (!this.moveItemStackTo(stack, to, to + 1, false)) return;
		if (stack.isEmpty()) from.set(ItemStack.EMPTY);
		else from.setChanged();
		from.onTake(player, stack);
		cir.setReturnValue(before);
	}
}
