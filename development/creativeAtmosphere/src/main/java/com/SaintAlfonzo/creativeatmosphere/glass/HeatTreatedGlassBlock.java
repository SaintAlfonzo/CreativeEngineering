// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.glass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Heat-treated glass, {@code creativeatmosphere:heat_treated_glass} (row temperature #35, plan_cold_sweat.md 3.9
 * CSD-1): plain glass in every way except that heat never dirties or shatters it (it sits in
 * {@code #creativeatmosphere:heat_proof_glass}, read by {@link GlassHeat}). Client side it gives off a white diamond
 * sparkle now and then.
 */
public class HeatTreatedGlassBlock extends GlassBlock {

	public HeatTreatedGlassBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(5) != 0) return;
		// one spark just outside a random face, drifting slowly
		double x = pos.getX() + random.nextDouble();
		double y = pos.getY() + random.nextDouble();
		double z = pos.getZ() + random.nextDouble();
		switch (random.nextInt(3)) {
			case 0 -> x = pos.getX() + (random.nextBoolean() ? -0.05 : 1.05);
			case 1 -> y = pos.getY() + (random.nextBoolean() ? -0.05 : 1.05);
			default -> z = pos.getZ() + (random.nextBoolean() ? -0.05 : 1.05);
		}
		level.addParticle(ParticleTypes.WAX_OFF, x, y, z, 0.0, 0.0, 0.0);
	}
}
