// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.mixin;

import com.SaintAlfonzo.creativeelements.temperature.SurfaceHeights;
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
	private volatile int creativeelements$surfaceY = SurfaceHeights.UNKNOWN;

	@Override
	public int creativeelements$surfaceY() {
		return creativeelements$surfaceY;
	}

	@Override
	public void creativeelements$setSurfaceY(int y) {
		creativeelements$surfaceY = y;
	}
}
