// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Grace for new players (EX-16): a player whose first join of the world comes after this update, with almost no
 * playtime yet, gets {@code [temperature.grace] ticks} of playtime (1 hour, counted only while online, so across
 * leaving and rejoining) without temperature damage. Level effects and the HUD work as normal. On that first join a
 * chat message shown only to that player explains it. Players who had already played get no grace. Kept in the
 * player's persisted data (kept through death).
 */
public final class TempGrace {

	private TempGrace() {}

	static final String SEEN = "creativeatmosphere:temp_grace_seen";
	static final String LEFT = "creativeatmosphere:temp_grace_left";

	private static CompoundTag persisted(Player player) {
		CompoundTag data = player.getPersistentData();
		if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
		return data.getCompound(Player.PERSISTED_NBT_TAG);
	}

	/** Forge bus: first join after the update decides grace once. */
	static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		CompoundTag p = persisted(player);
		if (p.getBoolean(SEEN)) return;
		p.putBoolean(SEEN, true);
		EffectParams e = AtmosphereConfig.TEMPERATURE.effects.params();
		if (!e.graceEnabled || e.graceTicks <= 0 || !WorldTemperature.enabled()) return;
		int played = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
		if (played >= e.graceNewPlayerTicks) return;
		p.putInt(LEFT, e.graceTicks);
		player.sendSystemMessage(Component.translatable("creativeatmosphere.temperature.grace",
				Math.max(1, Math.round(e.graceTicks / 1200f))));
	}

	/** Counts {@code ticks} of playtime off the grace; returns what is left. */
	static int tick(Player player, int ticks, EffectParams e) {
		CompoundTag p = persisted(player);
		int left = p.getInt(LEFT);
		if (left <= 0) return 0;
		if (!e.graceEnabled) return 0;
		left = Math.max(0, left - ticks);
		p.putInt(LEFT, left);
		return left;
	}

	public static int left(Player player) {
		return persisted(player).getInt(LEFT);
	}
}
