// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingFallEvent;

/**
 * Fall damage by the block landed on (row {@code blockrunner #21}); the End's falls are {@code gravity.EndGravity}'s.
 * Soft blocks take half the damage, dust 65%, spongy blocks 75%; leaf piles halve it per 8 layers, all the layers landed
 * in counted. Snow has its own rule ({@link SnowPileMotion#fallDistance}). A fall whose damage a block already lowers or
 * raises (hay, honey, beds, pointed dripstone) keeps that block's factor alone.
 */
public final class SoftLanding {

	private SoftLanding() {}

	/** Leaf pile blocks counted above the feet. */
	private static final int MAX_PILE = 16;

	public static void onFall(LivingFallEvent event) {
		try {
			LivingEntity e = event.getEntity();
			if (!AtmosphereConfig.SPEC.isLoaded() || event.getDistance() <= 0.0F) return;
			AtmosphereConfig.Falls cfg = AtmosphereConfig.SURFACE.falls;
			float m = event.getDamageMultiplier();
			if (m == 1.0F) m = (float) factor(e, cfg);
			event.setDamageMultiplier(m);
		} catch (Throwable t) {
			HookFaults.once("SoftLanding", t);
		}
	}

	private static double factor(LivingEntity e, AtmosphereConfig.Falls cfg) {
		Level level = e.level;
		double f = 1.0;
		BlockPos feet = new BlockPos(e.getX(), e.getY() + 1.0E-4, e.getZ());
		BlockPos on = e.getOnPos();
		int layers = 0;
		BlockPos.MutableBlockPos p = feet.mutable();
		if (!PassThrough.openLayers(level.getBlockState(p))) p.set(on);
		for (int n = 0; n < MAX_PILE; n++) {
			BlockState s = level.getBlockState(p);
			if (!PassThrough.openLayers(s)) break;
			layers += Math.max(1, PassThrough.layers(s)[0]);
			p.move(0, 1, 0);
		}
		if (layers > 0) f *= Math.pow(cfg.leafPiles.get(), layers / 8.0);
		SurfaceTier tier = RunSpeed.tierOf(level.getBlockState(on).getBlock());
		if (tier == SurfaceTier.SOFT) f *= cfg.soft.get();
		else if (tier == SurfaceTier.DUST) f *= cfg.dust.get();
		else if (tier == SurfaceTier.SPONGY) f *= cfg.spongy.get();
		return f;
	}
}
