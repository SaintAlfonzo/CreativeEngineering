// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;


import com.SaintAlfonzo.creativecommon.effect.PhantomFear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.world.level.levelgen.PhantomSpawner;

/**
 * Phantoms come after a number of sleepless nights in a row ([phantoms] sleeplessNights, TODO mob-and-block-tweaks #14).
 * {@code PhantomSpawner.tick} ({@code m_7995_}) reads the player's Time Since Rest from their statistics ({@code getStats},
 * {@code m_8951_}), clamps it ({@code Mth.clamp}, {@code m_14045_}) and rolls it against a fixed 72000; each is its only
 * call there. The value going in is made from the counted nights instead. The statistic itself is untouched.
 */
@Mixin(PhantomSpawner.class)
public abstract class PhantomSpawnerRestMixin {

	/** The player whose statistics were read last. */
	@Unique
	private ServerPlayer creativecommon$player;

	@Redirect(method = "m_7995_", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/server/level/ServerPlayer;m_8951_()Lnet/minecraft/stats/ServerStatsCounter;"))
	private ServerStatsCounter creativecommon$whoseRest(ServerPlayer player) {
		creativecommon$player = player;
		return player.getStats();
	}

	@ModifyArg(method = "m_7995_", remap = false, index = 0,
			at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraft/util/Mth;m_14045_(III)I"))
	private int creativecommon$sleeplessNights(int ticksSinceRest) {
		ServerPlayer player = creativecommon$player;
		creativecommon$player = null;
		return player == null ? ticksSinceRest : PhantomFear.spawnerRest(player);
	}
}
