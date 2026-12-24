// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Unloaded chunks leave memory in a dimension without players (TODO performance-and-server #33).
 *
 * <p>A chunk with a ticking block entity puts a ticker in the level's list ({@code Level.blockEntityTickers}). On unload
 * the ticker is only marked removed; {@code Level.tickBlockEntities} takes it off the list. {@code ServerLevel.tick}
 * stops calling that 300 ticks after the last player or forced chunk is gone, so during a pregen on an empty server
 * every ticker stayed and held its whole chunk (scratch run r1224: 2500 of 16129 chunks). Here the marked tickers are
 * dropped once every 100 server ticks while the dimension has no players. Nothing is ticked that was not before.
 */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class IdleLevelTickerCleanupMixin extends Level {

	/** Never called: only there so the class can read its parent's list. */
	private IdleLevelTickerCleanupMixin(WritableLevelData data, ResourceKey<Level> dimension, Holder<DimensionType> type,
			Supplier<ProfilerFiller> profiler, boolean client, boolean debug, long seed, int maxUpdates) {
		super(data, dimension, type, profiler, client, debug, seed, maxUpdates);
	}

	@Inject(method = "m_8793_", remap = false, require = 1, at = @At("RETURN")) // tick
	private void creativecommon$dropRemovedTickers(BooleanSupplier hasTime, CallbackInfo ci) {
		if (!this.players().isEmpty() || this.getServer().getTickCount() % 100 != 0) return;
		this.blockEntityTickers.removeIf(TickingBlockEntity::isRemoved);
	}
}
