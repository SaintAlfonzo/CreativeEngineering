// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingFallEvent;

/**
 * Fall damage by the block landed on (row {@code blockrunner #21}) and in the End (row {@code misc-gameplay #14},
 * ruling CA-12). Soft blocks take half the damage, dust 65%, spongy blocks 75%; leaf piles halve it per 8 layers, all
 * the layers landed in counted. Snow has its own rule ({@link SnowPileMotion#fallDistance}). A fall whose damage a
 * block already lowers or raises (hay, honey, beds, pointed dripstone) keeps that block's factor alone. In the End
 * every living thing falls {@code endSafeBlocks} further before damage starts and takes {@code endFactor} of it.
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
			if (e.level.dimension() == Level.END) {
				event.setDistance((float) Math.max(0.0, event.getDistance() - cfg.endSafeBlocks.get()));
				m *= cfg.endFactor.get().floatValue();
			}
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

	/**
	 * A crouching player jumps as high in low gravity as elsewhere: jump power by the square root of the gravity
	 * (height is power squared over twice the gravity). Everything else jumps higher there by the lower gravity alone.
	 */
	public static float crouchJump(LivingEntity e, float power) {
		if (!(e instanceof Player) || !e.isShiftKeyDown() || e.level.dimension() != Level.END
				|| e.hasEffect(MobEffects.SLOW_FALLING) || !AtmosphereConfig.SURFACE.falls.crouchJump.get()) return power;
		double g = e.getAttributeValue(ForgeMod.ENTITY_GRAVITY.get()) / 0.08;
		return g > 0.0 && g < 1.0 ? (float) (power * Math.sqrt(g)) : power;
	}
}
