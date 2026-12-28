// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.CosmeticFit;
import lain.mods.cos.impl.inventory.ContainerCosArmor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shift-click armor and cosmetic Curios items (#55) on the Cosmetic Armor screen fills its cosmetic slot first (creative-compat-publish #43); the mod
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
		int to = creativecompat$free(stack);
		if (to < 0) return;
		ItemStack before = stack.copy();
		if (!this.moveItemStackTo(stack, to, to + 1, false)) return;
		if (stack.isEmpty()) from.set(ItemStack.EMPTY);
		else from.setChanged();
		from.onTake(player, stack);
		cir.setReturnValue(before);
	}

	/** The free cosmetic slot for this armor piece or cosmetic Curios item (compat/CosmeticFit), helmet first, or -1. */
	@Unique
	private int creativecompat$free(ItemStack stack) {
		EquipmentSlot type = Mob.getEquipmentSlotForItem(stack);
		for (int to = 46; to <= 49; to++) {
			EquipmentSlot slot = EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, 49 - to);
			if ((slot == type || CosmeticFit.fits(stack, slot)) && !this.slots.get(to).hasItem()) return to;
		}
		return -1;
	}
}
