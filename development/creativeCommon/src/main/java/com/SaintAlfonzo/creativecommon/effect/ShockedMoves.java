// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Server side of "no walking": a shocked player may still slide a little (the packets sent before the client knew, the
 * push of the shock itself), and then horizontal movement on foot is refused. Only a player standing on an ordinary
 * block is checked: belts, pistons, ice, water, vehicles and contraptions move players who do not walk.
 */
public final class ShockedMoves {

	/** Blocks a player may cover after each shock or push. */
	private static final double SLIDE = 3.0;

	private static final Map<ServerPlayer, Double> LEFT = new WeakHashMap<>();

	private ShockedMoves() {}

	static void allow(ServerPlayer player) {
		LEFT.put(player, SLIDE);
	}

	/** False when the step from the player's position to ({@code x}, {@code z}) is walking that Shocked stops. */
	public static boolean mayMove(ServerPlayer player, double x, double z) {
		if (Shocked.acting(player) < ShockRules.WALK || player.isCreative() || player.isSpectator() || carried(player)) return true;
		double dx = x - player.getX(), dz = z - player.getZ();
		double step = Math.sqrt(dx * dx + dz * dz);
		if (step < 1.0E-3) return true;
		double left = LEFT.getOrDefault(player, SLIDE) - step;
		if (left < 0) return false;
		LEFT.put(player, left);
		return true;
	}

	private static boolean carried(ServerPlayer player) {
		if (!player.isOnGround() || player.isPassenger() || player.isInWater() || player.isInLava()) return true;
		BlockPos below = new BlockPos(player.getX(), player.getY() - 0.2, player.getZ());
		BlockState state = player.level.getBlockState(below);
		return state.isAir() || state.hasBlockEntity() || state.getBlock().getFriction() > 0.6F
				|| player.level.getBlockState(player.blockPosition()).hasBlockEntity();
	}
}
