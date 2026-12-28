// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.SurfaceHeights;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The chunk's saved surface height (temperature/SurfaceHeights, plan_cold_sweat.md 2.5): one int on every chunk object,
 * proto and full, {@link SurfaceHeights#UNKNOWN} until set.
 */
@Mixin(value = ChunkAccess.class, remap = false)
public abstract class ChunkAccessSurfaceMixin implements SurfaceHeights.Holder {

	@Unique
	private volatile int creativeatmosphere$surfaceY = SurfaceHeights.UNKNOWN;

	@Override
	public int creativeatmosphere$surfaceY() {
		return creativeatmosphere$surfaceY;
	}

	@Override
	public void creativeatmosphere$setSurfaceY(int y) {
		creativeatmosphere$surfaceY = y;
	}
}
