// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import brightspark.asynclocator.AsyncLocator;
import com.SaintAlfonzo.creativeloot.treasure.CappedLocate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dolphins lead to wrecks and ruins at most {@code searchLimitBlocks} away. Their call sits in a mixin of Async Locator, which
 * no other mixin can reach, so it is told apart by the structure tag only dolphins search.
 */
@Pseudo
@Mixin(targets = "brightspark.asynclocator.AsyncLocator", remap = false)
public abstract class AsyncDolphinMixin {

	@Inject(method = "locate(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)"
			+ "Lbrightspark/asynclocator/AsyncLocator$LocateTask;", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeloot$cappedDolphin(ServerLevel level, TagKey<Structure> tag, BlockPos from, int radius, boolean skipKnown,
			CallbackInfoReturnable<AsyncLocator.LocateTask<BlockPos>> cir) {
		if (tag == StructureTags.DOLPHIN_LOCATED) cir.setReturnValue(CappedLocate.tag(level, tag, from, skipKnown));
	}
}
