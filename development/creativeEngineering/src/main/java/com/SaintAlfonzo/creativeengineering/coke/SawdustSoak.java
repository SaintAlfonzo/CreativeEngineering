// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.coke;

import com.SaintAlfonzo.creativeengineering.items.CreativeEngineeringItems;

import blusunrize.immersiveengineering.common.register.IEFluids;
import blusunrize.immersiveengineering.common.register.IEItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Sawdust in the coke oven's container slot ({@code sawmill-and-components #17}, rules in {@link SoakRules}): it takes up to
 * 50 mB of the tank's creosote each and comes out as Creosote Soaked Sawdust; buckets keep Immersive Engineering's own
 * way. Only the oven does this ({@code mixin/CokeOvenSawdustMixin}, {@code CokeOvenMenuMixin}): sawdust is no fluid
 * container anywhere else. What a half full one holds is saved in the item, in the form of Forge's item tanks.
 */
public final class SawdustSoak {

	/** The oven's slots: an empty container in, the filled one out. */
	private static final int IN = 2, OUT = 3;
	private static final String TAG = "Fluid";

	private SawdustSoak() {}

	public static boolean is(ItemStack stack) {
		return stack.is(IEItems.Ingredients.DUST_WOOD.get());
	}

	/** Creosote each sawdust of the stack holds, in mB. */
	static int held(ItemStack sawdust) {
		CompoundTag tag = sawdust.getTagElement(TAG);
		return tag == null ? 0 : FluidStack.loadFluidStackFromNBT(tag).getAmount();
	}

	/** One tick of the oven's master block; true when the inventory or the tank changed. */
	public static boolean tick(FluidTank tank, NonNullList<ItemStack> inventory) {
		ItemStack in = inventory.get(IN);
		if (in.isEmpty() || !is(in) || tank.getFluid().getFluid() != IEFluids.CREOSOTE.getStill()) return false;
		ItemStack soaked = new ItemStack(CreativeEngineeringItems.CREOSOTE_SOAKED_SAWDUST.get());
		ItemStack out = inventory.get(OUT);
		boolean room = out.isEmpty() || ItemHandlerHelper.canItemStacksStack(out, soaked) && out.getCount() < out.getMaxStackSize();
		int held = held(in);
		SoakRules.Step step = SoakRules.step(tank.getFluidAmount(), held, in.getCount(), room);
		if (step.drain() <= 0 && !step.done()) return false;
		tank.drain(step.drain(), FluidAction.EXECUTE);
		if (step.done()) {
			if (out.isEmpty()) inventory.set(OUT, soaked);
			else out.grow(1);
			in.shrink(1);
			if (in.isEmpty()) inventory.set(IN, ItemStack.EMPTY);
		} else {
			in.getOrCreateTag().put(TAG, new FluidStack(IEFluids.CREOSOTE.getStill(), held + step.drain()).writeToNBT(new CompoundTag()));
		}
		return true;
	}

	/** "Creosote: 30 / 50 mB" on a half full sawdust. */
	public static void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.getItemStack();
		if (!stack.hasTag() || !is(stack)) return;
		int held = held(stack);
		if (held > 0) {
			event.getToolTip().add(Component.translatable("creativeengineering.sawdust.creosote", held, SoakRules.FULL)
					.withStyle(ChatFormatting.GRAY));
		}
	}
}
