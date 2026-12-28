// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatCare;
import net.cozy.cozysimprovedcats.entity.behavior.CatAttackRecovery;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Cozy tests for wheat a second time before it forgives: every peace item counts ({@code m_150930_} is ItemStack.is). */
@Mixin(value = CatAttackRecovery.class, remap = false)
public abstract class CozyRecoveryItemsMixin {

	@Redirect(method = "recover", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"))
	private boolean creativecompat$peaceItem(ItemStack stack, Item wheat) {
		return stack.is(CatCare.PEACE);
	}
}
