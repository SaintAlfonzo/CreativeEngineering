// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin;

import com.SaintAlfonzo.creativeengineering.coke.SawdustSoak;

import blusunrize.immersiveengineering.common.blocks.stone.CokeOvenBlockEntity;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The coke oven's container slot takes sawdust, by hand and by hopper, and soaks it with creosote ({@link SawdustSoak}). */
@Mixin(value = CokeOvenBlockEntity.class, remap = false)
public abstract class CokeOvenSawdustMixin {

	@Shadow
	public FluidTank tank;

	@Shadow
	@Final
	private NonNullList<ItemStack> inventory;

	@Inject(method = "isStackValid", at = @At("HEAD"), cancellable = true)
	private void creativeengineering$sawdust(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (slot == CokeOvenBlockEntity.EMPTY_CONTAINER_SLOT && SawdustSoak.is(stack)) cir.setReturnValue(true);
	}

	@Inject(method = "tickServer", at = @At("TAIL"))
	private void creativeengineering$soak(CallbackInfo ci) {
		if (tank.getFluidAmount() > 0 && SawdustSoak.tick(tank, inventory)) ((BlockEntity) (Object) this).setChanged();
	}
}
