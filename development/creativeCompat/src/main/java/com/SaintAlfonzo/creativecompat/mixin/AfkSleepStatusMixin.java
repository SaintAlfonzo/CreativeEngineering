// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.afk.AfkTests;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * AFK players count as asleep, but only while at least one player really sleeps (afk/AfkTests, misc-gameplay #11, D113):
 * one AFK player never ends the night alone, and does not hold it up. The level's player list is kept from {@code update}
 * (the live list), so a player who turns AFK later counts too. SRG names, {@code remap = false}.
 */
@Mixin(value = SleepStatus.class, remap = false)
public abstract class AfkSleepStatusMixin {

	@Shadow
	private int f_143999_; // sleepingPlayers

	@Shadow
	public abstract int m_144010_(int percent); // sleepersNeeded

	@Unique
	private List<ServerPlayer> creativecompat$players;

	@Inject(method = "m_144007_", at = @At("HEAD"), remap = false, require = 1)
	private void creativecompat$keepPlayers(List<ServerPlayer> players, CallbackInfoReturnable<Boolean> cir) {
		creativecompat$players = players;
	}

	@Inject(method = "m_144002_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$afkSleeping(int percent, CallbackInfoReturnable<Boolean> cir) {
		int afk = creativecompat$afk();
		if (f_143999_ > 0 && afk > 0) cir.setReturnValue(f_143999_ + afk >= m_144010_(percent));
	}

	@Inject(method = "m_144004_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$afkDeepSleeping(int percent, List<ServerPlayer> players, CallbackInfoReturnable<Boolean> cir) {
		int afk = creativecompat$afk();
		if (afk == 0) return;
		int deep = (int) players.stream().filter(Player::isSleepingLongEnough).count();
		if (deep > 0) cir.setReturnValue(deep + afk >= m_144010_(percent));
	}

	@Unique
	private int creativecompat$afk() {
		if (creativecompat$players == null) return 0;
		int n = 0;
		for (ServerPlayer player : creativecompat$players) if (AfkTests.countsAsleep(player)) n++;
		return n;
	}
}
