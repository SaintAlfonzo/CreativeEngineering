// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.coke;

import blusunrize.immersiveengineering.common.gui.IESlot;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/** The coke oven screen's container slot: fluid containers as before, and sawdust ({@link SawdustSoak}). */
public final class CokeContainerSlot extends IESlot.NewFluidContainer {

	public CokeContainerSlot(IItemHandler inv, int id, int x, int y) {
		super(inv, id, x, y, Filter.ANY);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return SawdustSoak.is(stack) || super.mayPlace(stack);
	}
}
