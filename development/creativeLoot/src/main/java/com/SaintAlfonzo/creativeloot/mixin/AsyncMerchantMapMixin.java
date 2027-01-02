// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import brightspark.asynclocator.AsyncLocator;
import com.SaintAlfonzo.creativeloot.treasure.CappedLocate;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Maps villagers sell search at most {@code searchLimitBlocks} far ({@link CappedLocate}), not 100 steps of the set's spacing. */
@Pseudo
@Mixin(targets = "brightspark.asynclocator.logic.MerchantLogic", remap = false)
public abstract class AsyncMerchantMapMixin {

	@Redirect(method = "lambda$updateMapAsync$4", at = @At(value = "INVOKE", target = "Lbrightspark/asynclocator/AsyncLocator;locate("
			+ "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)"
			+ "Lbrightspark/asynclocator/AsyncLocator$LocateTask;"), remap = false)
	private static AsyncLocator.LocateTask<BlockPos> creativeloot$cappedTag(ServerLevel level, TagKey<Structure> tag, BlockPos from, int radius, boolean skipKnown) {
		return CappedLocate.tag(level, tag, from, skipKnown);
	}

	@Redirect(method = "lambda$updateMapAsync$6", at = @At(value = "INVOKE", target = "Lbrightspark/asynclocator/AsyncLocator;locate("
			+ "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)"
			+ "Lbrightspark/asynclocator/AsyncLocator$LocateTask;"), remap = false)
	private static AsyncLocator.LocateTask<Pair<BlockPos, Holder<Structure>>> creativeloot$cappedSet(ServerLevel level, HolderSet<Structure> wanted, BlockPos from,
			int radius, boolean skipKnown) {
		return CappedLocate.set(level, wanted, from, skipKnown);
	}
}
