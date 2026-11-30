// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.conversion;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Standing conversion (FTH plan 4.1, R10): a mob in {@code #creativeflesh:flesh_converts/standing} (villager, witch,
 * wandering trader, pillager) standing on {@code #creativeflesh:conversion_ground} in the Visceral Heap shakes and, after
 * {@code standConvertTicks}, becomes a Flesh Pillager (pillagers) or a Flesh Humanoid; the old mob is discarded.
 * Checked every {@code standCheckTicks} per mob (offset by entity id). Off flesh or out of the Heap the timer is dropped;
 * back on flesh it starts from zero.
 *
 * <p>The timer is {@link #TIMER} in the entity's persistent data (saved with the mob, so a conversion carries over a
 * save and reload). Shake: {@link ConversionNet.Converting} to trackers when it starts and stops and on start of
 * tracking.
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StandingConversion {

	/** Ticks spent on flesh so far (persistent data, saved). */
	public static final String TIMER = "creativeflesh.standConvert";

	private StandingConversion() {}

	@SubscribeEvent
	public static void onTick(LivingEvent.LivingTickEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level.isClientSide()) return;
		int interval = CFConfig.CONVERSION.standCheckTicks.get();
		if ((entity.tickCount + entity.getId()) % interval != 0) return;
		if (!entity.getType().is(FleshConversions.STANDING) || !entity.isAlive()) return;
		CompoundTag data = entity.getPersistentData();
		boolean converting = data.contains(TIMER);
		if (!CFConfig.CONVERSION.standing.get() || !FleshConversions.onFleshInHeap(entity)) {
			if (converting) stop(entity, data);
			return;
		}
		if (!converting) {
			data.putInt(TIMER, 0);
			ConversionNet.sendConverting(entity, true);
			return;
		}
		int ticks = data.getInt(TIMER) + interval;
		if (ticks < CFConfig.CONVERSION.standConvertTicks.get()) {
			data.putInt(TIMER, ticks);
			return;
		}
		stop(entity, data);
		FleshConversions.convert(entity, FleshConversions.standingTargetOf(entity), true);
	}

	private static void stop(LivingEntity entity, CompoundTag data) {
		data.remove(TIMER);
		ConversionNet.sendConverting(entity, false);
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity target
				&& target.getPersistentData().contains(TIMER)) {
			ConversionNet.sendConverting(player, target, true);
		}
	}
}
