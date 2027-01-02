// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativeloot.CreativeLoot;
import com.SaintAlfonzo.creativeloot.LootConfig;
import com.mojang.datafixers.util.Pair;

import brightspark.asynclocator.AsyncLocator.LocateTask;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * {@code AsyncLocator.locate} for maps that search at once (villagers, loot maps that aren't unread), eyes of ender and
 * dolphins, with the limit of {@code [treasure_maps] searchLimitBlocks} (STP-227, STP-246). The radius of the original call is dropped: it counts steps of the
 * set's spacing. /locate keeps Async Locator's own call. Only loads with Async Locator there.
 */
public final class CappedLocate {

	private CappedLocate() {}

	public static LocateTask<BlockPos> tag(ServerLevel level, TagKey<Structure> tag, BlockPos from, boolean skipKnown) {
		return start(level, tag.location(), from, () -> {
			HolderSet<Structure> wanted = MapSearch.wanted(level, tag);
			Pair<BlockPos, Holder<Structure>> found = wanted == null ? null : search(level, wanted, from, skipKnown);
			return found == null ? null : found.getFirst();
		});
	}

	public static LocateTask<Pair<BlockPos, Holder<Structure>>> set(ServerLevel level, HolderSet<Structure> wanted, BlockPos from, boolean skipKnown) {
		return start(level, wanted, from, () -> search(level, wanted, from, skipKnown));
	}

	/**
	 * An eye that finds nothing drops back: Async Locator only ends its flight, which would lose it. Once a stronghold is
	 * found the game decides anew whether the eye breaks (1 in 5).
	 */
	public static void keepEye(EyeOfEnder eye) {
		ObfuscationReflectionHelper.setPrivateValue(EyeOfEnder.class, eye, true, "f_36954_"); // surviveAfterDeath
	}

	private static Pair<BlockPos, Holder<Structure>> search(ServerLevel level, HolderSet<Structure> wanted, BlockPos from, boolean skipKnown) {
		return MapSearch.limited(level, wanted, from, LootConfig.TREASURE_MAPS.searchLimit(), skipKnown, java.util.List.of(), 0).found();
	}

	private static <T> LocateTask<T> start(ServerLevel level, Object what, BlockPos from, Supplier<T> search) {
		CompletableFuture<T> result = CompletableFuture.supplyAsync(search, MapSearch.executor());
		result.whenComplete((found, error) -> {
			if (error != null && !(error instanceof CancellationException)) CreativeLoot.LOGGER.error("[treasure] the search of a map for {} from {} failed", what, from.toShortString(), error);
		});
		return new LocateTask<>(level.getServer(), result, result);
	}
}
