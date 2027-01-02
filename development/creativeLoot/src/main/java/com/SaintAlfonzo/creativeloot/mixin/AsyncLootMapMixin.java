// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import brightspark.asynclocator.AsyncLocator;
import com.SaintAlfonzo.creativeloot.treasure.CappedLocate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Loot maps that search from their chest (destinations outside {@code [treasure_maps]}) have the same limit as villagers' maps. */
@Pseudo
@Mixin(targets = "brightspark.asynclocator.logic.ExplorationMapFunctionLogic", remap = false)
public abstract class AsyncLootMapMixin {

	@Redirect(method = "updateMapAsync", at = @At(value = "INVOKE", target = "Lbrightspark/asynclocator/AsyncLocator;locate("
			+ "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)"
			+ "Lbrightspark/asynclocator/AsyncLocator$LocateTask;"), remap = false)
	private static AsyncLocator.LocateTask<BlockPos> creativeloot$capped(ServerLevel level, TagKey<Structure> tag, BlockPos from, int radius, boolean skipKnown) {
		return CappedLocate.tag(level, tag, from, skipKnown);
	}
}
