// SPDX-License-Identifier: GPL-3.0-only
// After Create: Waxed Up 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation.spray;

import java.util.function.Consumer;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

/** A spray mixture: vanilla's water sprites with a tint. */
public class SprayFluidType extends FluidType {
	private static final ResourceLocation STILL = new ResourceLocation("block/water_still");
	private static final ResourceLocation FLOWING = new ResourceLocation("block/water_flow");

	private final int tint;

	public SprayFluidType(int tint) {
		super(Properties.create().density(1100).viscosity(1400).temperature(315));
		this.tint = tint;
	}

	@Override
	public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
		consumer.accept(new IClientFluidTypeExtensions() {
			@Override
			public ResourceLocation getStillTexture() {
				return STILL;
			}

			@Override
			public ResourceLocation getFlowingTexture() {
				return FLOWING;
			}

			@Override
			public int getTintColor() {
				return tint;
			}
		});
	}
}
