// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Alex's Mobs 1.21.1: {@code ServerEvents.onEntityJoinWorld} (on {@code LivingSpawnEvent.SpecialSpawn}) may give a
 * wandering trader an elephant; {@code EntityElephant.canSpawnWithTraderHere} reads blocks of the live level there.
 * A structure template that places a trader (Towns and Towers' {@code kaisyn:village/exclusives/wandering_trader_camp/
 * villagers/trader_0} to {@code trader_9}) fires that event on a chunk worker while the trader's chunk generates, so the
 * read waits for the chunk that is waiting for it: the server freezes (server-stability #2, jstacks in
 * perf/runs/r1203d/s18_res/crash/SQ-EFB-09/ and r1204e/s01_res/crash/SQ-EFB-10/).
 *
 * <p>Off the server thread, or where the chunk is not loaded and full, the check answers false (no elephant for that
 * trader) instead of reading the level. Traders that spawn in loaded chunks (the vanilla trader spawner) keep their
 * elephant chance. Pseudo: the mod may be removed.
 */
@Pseudo
@Mixin(targets = "com.github.alexthe666.alexsmobs.entity.EntityElephant", remap = false)
public abstract class AmElephantTraderGenMixin {

	@Inject(method = "canSpawnWithTraderHere", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecommon$notDuringGeneration(CallbackInfoReturnable<Boolean> cir) {
		Entity self = (Entity) (Object) this;
		if (!(self.level instanceof ServerLevel level)) return;
		BlockPos pos = self.blockPosition();
		if (!level.getServer().isSameThread()
				|| level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
			cir.setReturnValue(false);
		}
	}
}
