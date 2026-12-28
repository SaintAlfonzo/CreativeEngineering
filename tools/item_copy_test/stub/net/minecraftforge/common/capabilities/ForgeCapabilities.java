package net.minecraftforge.common.capabilities;

import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandler;

/** Test stub: Forge gets these through a class transformer that only runs in the game. */
public class ForgeCapabilities {
	public static final Capability<IEnergyStorage> ENERGY = new Capability<>("energy");
	public static final Capability<IFluidHandler> FLUID_HANDLER = new Capability<>("fluid");
	public static final Capability<IFluidHandlerItem> FLUID_HANDLER_ITEM = new Capability<>("fluid_item");
	public static final Capability<IItemHandler> ITEM_HANDLER = new Capability<>("item");
}
