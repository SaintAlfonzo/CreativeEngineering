// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.SaintAlfonzo.creativeworldgen.CWGConfig;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * The least distance between two waystones of structures (villages, waystone ruins; ruling R20 of
 * plan_scratch_fixes_1213.md, row structures/rates-and-groups #11): {@code [worldgen] waystoneDistance} in place of the
 * 100 blocks fixed in Waystones' {@code SinglePoolElementMixin}. That mixin remembers every waystone piece placed since
 * the game started and skips a new one near an old one. {@code WorldgenMixinPlugin} turns its distance call into
 * {@link #distanceSquared} (marker mixin {@code WaystoneSpacingMixin}); its own comparison stays.
 *
 * Two faults of its list weigh more with a larger distance and are fixed here: a piece on a chunk border, read back from
 * the save between its chunks, blocked its own second half; and the list outlived the world, so the next world opened in
 * the same session lost its waystones near the same coordinates.
 */
public final class WaystoneSpacing {

	private static final Logger LOGGER = LogUtils.getLogger();
	/** Waystones' limit: it skips the piece when the squared distance is below this. */
	public static final double THEIR_LIMIT = 10000.0;

	private WaystoneSpacing() {}

	/** 0 (too near) or a distance past Waystones' limit, by our distance. */
	public static double distanceSquared(BlockPos placed, Vec3i pos) {
		return tooNear(placed.distSqr(pos), CWGConfig.WORLDGEN.waystoneDistance.get()) ? 0.0 : THEIR_LIMIT;
	}

	/** Exactly 0 is the same piece, placed chunk by chunk. */
	static boolean tooNear(double squared, int distance) {
		return squared > 0.0 && squared < (double) distance * distance;
	}

	/** Registered only with Waystones loaded. */
	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		try {
			Field f = SinglePoolElement.class.getDeclaredField("generatedWaystones");
			f.setAccessible(true);
			((Set<?>) f.get(null)).clear();
		} catch (ReflectiveOperationException | RuntimeException e) {
			LOGGER.warn("[creativeworldgen] Waystones' list of placed waystones not cleared: {}", e.toString());
		}
	}
}
