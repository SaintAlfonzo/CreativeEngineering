// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.melting.MeltSection;
import com.SaintAlfonzo.creativeatmosphere.melting.Melting;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * How many melting targets a chunk section holds ({@link MeltSection}): counted once, when a source first asks, then kept
 * by every block change (LevelChunkSection.setBlockState, {@code m_62991_}: water freezing, snowfall, a placed block, a
 * melt). A section written as a whole (recalcBlockCounts, {@code m_63018_}) or after a tag reload is counted again.
 */
@Mixin(value = LevelChunkSection.class, remap = false)
public abstract class MeltSectionMixin implements MeltSection {

	/** Targets held; -1 = not counted. */
	@Unique
	private int creativeatmosphere$targets = -1;
	/** {@link Melting#generation} of the count. */
	@Unique
	private int creativeatmosphere$generation;

	@Override
	public int creativeatmosphere$meltTargets() {
		if (creativeatmosphere$targets < 0 || creativeatmosphere$generation != Melting.generation()) {
			creativeatmosphere$generation = Melting.generation();
			creativeatmosphere$targets = Melting.countTargets((LevelChunkSection) (Object) this);
		}
		return creativeatmosphere$targets;
	}

	@Inject(method = "m_62991_", at = @At("RETURN"), remap = false, require = 1)
	private void creativeatmosphere$track(int x, int y, int z, BlockState state, boolean lock,
			CallbackInfoReturnable<BlockState> cir) {
		if (creativeatmosphere$targets < 0) return; // nobody asked yet (world generation, sections with no source near)
		BlockState old = cir.getReturnValue();
		if (old == state) return;
		int n = creativeatmosphere$targets + (Melting.isTarget(state) ? 1 : 0) - (Melting.isTarget(old) ? 1 : 0);
		creativeatmosphere$targets = n; // below 0 (a write that went around this): counted again
	}

	@Inject(method = "m_63018_", at = @At("HEAD"), remap = false, require = 1)
	private void creativeatmosphere$forget(CallbackInfo ci) {
		creativeatmosphere$targets = -1;
	}
}
