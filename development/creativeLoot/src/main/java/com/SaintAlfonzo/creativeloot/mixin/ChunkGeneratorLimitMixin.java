// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import com.SaintAlfonzo.creativeloot.treasure.SearchLimit;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Structure searches of maps look at no candidate outside their {@link SearchLimit}. Around the call of
 * getStructureGeneratingAt in the ring walk, so Creative Worldgen's hooks inside that method stay as they are; every
 * other search has no limit and goes on as before.
 */
@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class ChunkGeneratorLimitMixin {

	@Shadow(remap = false)
	private static Pair<BlockPos, Holder<Structure>> m_223198_(Set<Holder<Structure>> structures, LevelReader level, StructureManager manager,
			boolean skipKnown, StructurePlacement placement, ChunkPos chunk) {
		throw new AssertionError();
	}

	@Redirect(method = "m_223188_(Ljava/util/Set;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/StructureManager;IIIZJ"
			+ "Lnet/minecraft/world/level/levelgen/structure/placement/RandomSpreadStructurePlacement;)Lcom/mojang/datafixers/util/Pair;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;m_223198_(Ljava/util/Set;"
					+ "Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/StructureManager;Z"
					+ "Lnet/minecraft/world/level/levelgen/structure/placement/StructurePlacement;Lnet/minecraft/world/level/ChunkPos;)"
					+ "Lcom/mojang/datafixers/util/Pair;"), require = 1, remap = false)
	private static Pair<BlockPos, Holder<Structure>> creativeloot$withinLimit(Set<Holder<Structure>> structures, LevelReader level,
			StructureManager manager, boolean skipKnown, StructurePlacement placement, ChunkPos chunk) {
		SearchLimit limit = SearchLimit.current();
		if (limit == null) return m_223198_(structures, level, manager, skipKnown, placement, chunk);
		if (!limit.wants(placement.getLocatePos(chunk))) return null;
		Pair<BlockPos, Holder<Structure>> found = m_223198_(structures, level, manager, skipKnown, placement, chunk);
		return found != null && limit.reaches(found.getFirst()) ? found : null;
	}
}
