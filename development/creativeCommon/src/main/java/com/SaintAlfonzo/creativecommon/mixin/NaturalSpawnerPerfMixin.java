// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfSpawns;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * T2 perf hooks on natural spawning (perf.md 3.8): per category spawnCategoryForChunk (m_47045_) times and counts;
 * the checks inside spawnCategoryForPosition (m_47038_) give attempts and, at the deep level, why they failed:
 * isRightDistanceToPlayerAndSpawnPoint (m_47024_), getRandomSpawnMobAt (m_220429_), isValidSpawnPostitionForType
 * (m_220421_), isValidPositionForMob (m_46991_); spawns are read from the addFreshEntityWithPassengers (m_47205_)
 * argument without changing it.
 */
@Mixin(value = NaturalSpawner.class, remap = false)
public abstract class NaturalSpawnerPerfMixin {
	@Inject(method = "m_47045_", remap = false, require = 0, at = @At("HEAD"))
	private static void creativecommon$perfCategoryStart(MobCategory category, ServerLevel level, LevelChunk chunk,
			NaturalSpawner.SpawnPredicate predicate, NaturalSpawner.AfterSpawnCallback callback, CallbackInfo ci) {
		PerfSpawns.categoryStart(category, level, chunk);
	}

	@Inject(method = "m_47045_", remap = false, require = 0, at = @At("RETURN"))
	private static void creativecommon$perfCategoryEnd(MobCategory category, ServerLevel level, LevelChunk chunk,
			NaturalSpawner.SpawnPredicate predicate, NaturalSpawner.AfterSpawnCallback callback, CallbackInfo ci) {
		PerfSpawns.categoryEnd(chunk);
	}

	@Inject(method = "m_47024_", remap = false, require = 0, at = @At("RETURN"))
	private static void creativecommon$perfDistance(ServerLevel level, ChunkAccess chunk, BlockPos.MutableBlockPos pos, double dist,
			CallbackInfoReturnable<Boolean> cir) {
		PerfSpawns.distanceChecked(cir.getReturnValueZ());
	}

	@Inject(method = "m_220429_", remap = false, require = 0, at = @At("RETURN"))
	private static void creativecommon$perfSpawnEntry(ServerLevel level, StructureManager structures, ChunkGenerator generator,
			MobCategory category, RandomSource random, BlockPos pos, CallbackInfoReturnable<Optional<MobSpawnSettings.SpawnerData>> cir) {
		Optional<MobSpawnSettings.SpawnerData> o = cir.getReturnValue();
		if (o == null || o.isEmpty()) PerfSpawns.noSpawnEntry();
	}

	@Inject(method = "m_220421_", remap = false, require = 0, at = @At("RETURN"))
	private static void creativecommon$perfPlacement(ServerLevel level, MobCategory category, StructureManager structures,
			ChunkGenerator generator, MobSpawnSettings.SpawnerData data, BlockPos.MutableBlockPos pos, double dist,
			CallbackInfoReturnable<Boolean> cir) {
		PerfSpawns.placementChecked(data, cir.getReturnValueZ());
	}

	@Inject(method = "m_46991_", remap = false, require = 0, at = @At("RETURN"))
	private static void creativecommon$perfMobCheck(ServerLevel level, Mob mob, double dist, CallbackInfoReturnable<Boolean> cir) {
		PerfSpawns.mobChecked(mob, cir.getReturnValueZ());
	}

	@ModifyArg(method = "m_47038_", remap = false, require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;m_47205_(Lnet/minecraft/world/entity/Entity;)V"))
	private static Entity creativecommon$perfSpawned(Entity mob) {
		PerfSpawns.spawned(mob);
		return mob;
	}
}
