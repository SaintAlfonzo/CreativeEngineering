// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import brightspark.asynclocator.AsyncLocator;
import com.SaintAlfonzo.creativeloot.treasure.CappedLocate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Eyes of ender search at most {@code searchLimitBlocks} far; with nothing in reach the eye drops back instead of being lost. */
@Pseudo
@Mixin(targets = "brightspark.asynclocator.logic.EnderEyeItemLogic", remap = false)
public abstract class AsyncEnderEyeMixin {

	@Redirect(method = "locateAsync", at = @At(value = "INVOKE", target = "Lbrightspark/asynclocator/AsyncLocator;locate("
			+ "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)"
			+ "Lbrightspark/asynclocator/AsyncLocator$LocateTask;"), remap = false)
	private static AsyncLocator.LocateTask<BlockPos> creativeloot$cappedEye(ServerLevel level, TagKey<Structure> tag, BlockPos from, int radius, boolean skipKnown,
			ServerLevel sameLevel, Player player, EyeOfEnder eye, EnderEyeItem item) {
		CappedLocate.keepEye(eye);
		return CappedLocate.tag(level, tag, from, skipKnown);
	}
}
