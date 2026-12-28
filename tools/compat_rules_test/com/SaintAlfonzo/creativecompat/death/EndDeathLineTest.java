// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.death;

import java.util.UUID;

import com.SaintAlfonzo.creativecompat.Checks;

import net.minecraft.server.level.ServerPlayer;

/** The line after a kept death: PlayerList.respawn gives the new player the old one's id after the Clone event. */
public final class EndDeathLineTest {

	private EndDeathLineTest() {}

	public static void run() throws ReflectiveOperationException {
		ServerPlayer player = player(new UUID(1, 2), 100);
		ServerPlayer other = player(new UUID(3, 4), 7);
		EndDeath.tellLater(player);
		player.setId(7);
		Checks.eq("another player, same id as before", EndDeath.tellNow(other), false);
		Checks.eq("told after the id changed", EndDeath.tellNow(player), true);
		Checks.eq("told once", EndDeath.tellNow(player), false);
	}

	private static ServerPlayer player(UUID uuid, int id) throws ReflectiveOperationException {
		ServerPlayer player = Checks.bare(ServerPlayer.class);
		player.setUUID(uuid);
		player.setId(id);
		return player;
	}
}
