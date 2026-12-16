// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import javax.annotation.Nullable;

import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

/**
 * Create's tanks and pipes as sources (plan_cold_sweat.md 2.10, row temperature #13). Loaded only with Create
 * (FluidHeat checks ModList first). A tank block gives off heat only as far as the fluid level reaches it: one lava
 * bucket in a big tank warms only the bottom layer's share; every block full of fluid counts in full.
 */
final class CreateFluids {

	private CreateFluids() {}

	static byte classify(BlockEntity be) {
		if (be instanceof FluidTankBlockEntity) return 3;
		if (be instanceof SmartBlockEntity smart && smart.getBehaviour(FluidTransportBehaviour.TYPE) != null) return 4;
		return 0;
	}

	@Nullable
	static double[] tank(BlockEntity be, HeatParams h) {
		if (!(be instanceof FluidTankBlockEntity tank)) return null;
		FluidTankBlockEntity controller = tank.getControllerBE();
		if (controller == null) return null;
		IFluidTank inv = controller.getTankInventory();
		FluidStack fs = inv.getFluid();
		if (fs.isEmpty() || inv.getCapacity() <= 0) return null;
		double t = FluidHeat.at(be.getLevel(), be.getBlockPos(), fs.getFluid());
		if (Double.isNaN(t)) return null;
		int height = Math.max(1, controller.getHeight());
		double layers = (double) fs.getAmount() / inv.getCapacity() * height;
		int layer = be.getBlockPos().getY() - controller.getBlockPos().getY();
		double strength = Math.max(0, Math.min(1, layers - layer));
		if (strength <= 0) return null;
		return new double[] {t, strength * h.pipeShare};
	}

	@Nullable
	static double[] pipe(BlockEntity be, HeatParams h) {
		if (!(be instanceof SmartBlockEntity smart)) return null;
		FluidTransportBehaviour pipe = smart.getBehaviour(FluidTransportBehaviour.TYPE);
		if (pipe == null) return null;
		for (Direction d : Direction.values()) {
			FluidStack fs = pipe.getProvidedOutwardFluid(d);
			if (fs == null || fs.isEmpty()) continue;
			double t = FluidHeat.at(be.getLevel(), be.getBlockPos(), fs.getFluid());
			if (!Double.isNaN(t)) return new double[] {t, h.pipeShare};
		}
		return null;
	}
}
