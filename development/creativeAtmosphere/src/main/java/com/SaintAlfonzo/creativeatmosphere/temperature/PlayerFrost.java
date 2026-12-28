// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Frost on players (row temperature #33; plan_cold_sweat.md 2.8 "Player frost overlay", FC-2, frost overlay depths):
 * after a player falls or walks into powder snow or snow layers, frost shows on them for about 15 s. Stage by how far
 * up the player the snow reached, in layers (8 to a block): 2 snowy feet, 10 hands, 12 shoulders. It melts at once
 * when the body is warm or above, and changing a piece of armor clears it. Worked out on the server every 5 ticks and
 * sent to the player and everyone tracking them ({@link TempSync.Frost}); the client draws it
 * ({@code client.FrostLayer}, the Minecraft 26.4 Frostbite frost layer).
 */
public final class PlayerFrost {

	private PlayerFrost() {}

	private static final int EVERY = 5;

	private static final class St {
		int stage, ticks;
	}

	private static final Map<UUID, St> STATE = new ConcurrentHashMap<>();

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(PlayerFrost::onTick);
		MinecraftForge.EVENT_BUS.addListener(PlayerFrost::onEquipment);
		MinecraftForge.EVENT_BUS.addListener(PlayerFrost::onStartTracking);
		MinecraftForge.EVENT_BUS.addListener(PlayerFrost::onLogout);
		MinecraftForge.EVENT_BUS.addListener(PlayerFrost::onRespawn);
	}

	private static void onTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % EVERY != 0) return;
		Player player = event.player;
		St st = STATE.computeIfAbsent(player.getUUID(), k -> new St());
		int before = st.stage;
		boolean on = AtmosphereConfig.TEMPERATURE.effects.effects.get() && WorldTemperature.enabled() && !player.isSpectator()
				&& !TestImmunity.immune(player); // test players (row temperature #112)
		if (!on || EffectRules.frostMelts(BodyTemperature.level(player))) {
			st.stage = 0;
		} else {
			EffectParams e = AtmosphereConfig.TEMPERATURE.effects.params();
			int now = EffectRules.frostStage(reachLayers(player), e);
			if (now > 0) {
				st.stage = Math.max(st.stage, now);
				st.ticks = e.frostTicks;
			} else if (st.stage > 0) {
				st.ticks -= EVERY;
				if (st.ticks <= 0) st.stage = 0;
			}
		}
		if (st.stage != before) TempSync.sendFrost(player, st.stage);
	}

	/**
	 * How far up the player the snow reaches, in layers: from the feet to the top of the deep snow pile or the snow
	 * column (snow layers and powder snow) the feet are in. Standing on top of snow layers counts only the part above the walking surface.
	 */
	static double reachLayers(Player player) {
		double feet = player.getY();
		// deep snow piles (surface/SnowPiles, blockrunner #26): the pile's top over the feet
		com.SaintAlfonzo.creativeatmosphere.surface.SnowPiles.Pile pile =
				com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMotion.under(player);
		if (pile != null) return Math.max(0, (pile.top() - feet) * 8.0);
		BlockPos pos = player.blockPosition();
		double top = Double.NaN;
		for (int dy = 0; dy < 3; dy++) {
			BlockPos b = pos.above(dy);
			BlockState s = player.level.getBlockState(b);
			double t;
			if (s.is(Blocks.POWDER_SNOW)) {
				t = b.getY() + 1.0;
			} else if (s.getBlock() instanceof SnowLayerBlock && s.hasProperty(SnowLayerBlock.LAYERS)) {
				t = b.getY() + s.getValue(SnowLayerBlock.LAYERS) / 8.0;
			} else {
				break;
			}
			top = t;
			if (t < b.getY() + 1.0) break;
		}
		return Double.isNaN(top) ? 0 : Math.max(0, (top - feet) * 8.0);
	}

	/** Changing a piece of armor clears the frost (FC-2). Durability changes do not count. */
	private static void onEquipment(LivingEquipmentChangeEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		if (event.getSlot().getType() != EquipmentSlot.Type.ARMOR) return;
		if (event.getFrom().getItem() == event.getTo().getItem()) return;
		St st = STATE.get(player.getUUID());
		if (st != null && st.stage > 0) {
			st.stage = 0;
			TempSync.sendFrost(player, 0);
		}
	}

	private static void onStartTracking(PlayerEvent.StartTracking event) {
		if (!(event.getTarget() instanceof Player target) || !(event.getEntity() instanceof ServerPlayer to)) return;
		St st = STATE.get(target.getUUID());
		if (st != null && st.stage > 0) TempSync.sendFrostTo(to, target, st.stage);
	}

	private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		STATE.remove(event.getEntity().getUUID());
	}

	private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		STATE.remove(event.getEntity().getUUID());
	}
}
