// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.conversion.FleshConversions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Where incubator spawns land and how they come out (FTH plan 5.5, 5.10).
 *
 * <ul>
 *   <li>{@link #findFace}: a random flesh face ({@code #creativeflesh:conversion_ground}: BOP Flesh, Porous Flesh,
 *   Entrails) within {@code spawnRadius} of the incubator and inside its main's claim, a floor or a wall (and a ceiling
 *   for {@code ceilingMobs}) with room for the mob on the open side.</li>
 *   <li>{@link #findFallback}: vanilla placement ({@code NaturalSpawner.isSpawnPositionOk}, the mob's spawn rules when
 *   {@code fallbackSpawnRules}) on flesh floor in the claim.</li>
 *   <li>{@link #findFloating}: a Big Incubator's spot, an open column over flesh floor, {@code hoverMin} to
 *   {@code hoverMax} blocks up, {@code wallClearance} blocks of air on the sides (R6).</li>
 *   <li>Emerging: the mob starts inside the face and moves out over {@code emergeTicks} with block particles of the
 *   face, no AI, no physics and no damage meanwhile (the tag {@code creativeflesh.emerging} in its Forge data restores
 *   it if the chunk saves mid-way).</li>
 * </ul>
 */
public final class IncubatorSpawning {

	public static final String EMERGING_TAG = "creativeflesh.emerging";

	/** A spot: where the mob ends up, where it starts (inside the face; == end for no emergence) and the face block. */
	public record Spot(Vec3 end, Vec3 start, @Nullable BlockState face) {}

	private static final class Emerge {
		final ResourceKey<Level> dimension;
		final Vec3 start;
		final Vec3 end;
		final BlockState face;
		final int total;
		int age;

		Emerge(ResourceKey<Level> dimension, Vec3 start, Vec3 end, BlockState face, int total) {
			this.dimension = dimension;
			this.start = start;
			this.end = end;
			this.face = face;
			this.total = total;
		}
	}

	private static final Map<UUID, Emerge> EMERGING = new HashMap<>();

	private IncubatorSpawning() {}

	public static boolean isEmerging(Entity entity) {
		return EMERGING.containsKey(entity.getUUID());
	}

	/**
	 * A random flesh face near {@code origin} inside {@code main}'s claim with room for {@code type}, or null; with
	 * {@code near}, the one of all tries that is nearest to it.
	 */
	@Nullable
	public static Spot findFace(ServerLevel level, IncubatorData data, IncubatorData.Incubator main, BlockPos origin,
			EntityType<?> type, boolean ceiling, @Nullable BlockPos near) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		RandomSource random = level.getRandom();
		int r = cfg.spawnRadius.get();
		EntityDimensions dims = type.getDimensions();
		List<Direction> dirs = new ArrayList<>(List.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST,
				Direction.WEST));
		if (ceiling) dirs.add(Direction.DOWN);
		List<Spot> found = new ArrayList<>();
		for (int t = 0; t < cfg.placementTries.get(); t++) {
			int x = origin.getX() + random.nextInt(2 * r + 1) - r;
			int z = origin.getZ() + random.nextInt(2 * r + 1) - r;
			int y = origin.getY() + random.nextInt(13) - 8;
			BlockPos b = new BlockPos(x, y, z);
			if (data.claimerAt(b) != main || !level.isLoaded(b)) continue;
			BlockState state = level.getBlockState(b);
			if (!state.is(FleshConversions.GROUND)) continue;
			Collections.shuffle(dirs, new java.util.Random(random.nextLong()));
			for (Direction dir : dirs) {
				Spot spot = faceSpot(level, b, dir, dims, state);
				if (spot == null || data.claimerAt(new BlockPos(spot.end())) != main) continue;
				if (near == null) return spot;
				found.add(spot);
				break;
			}
		}
		if (found.isEmpty()) return null;
		return found.get(AwarenessRules.nearest(found.stream().map(s -> new double[]{s.end().x, s.end().y, s.end().z}).toList(),
				near.getX() + 0.5, near.getY() + 0.5, near.getZ() + 0.5));
	}

	@Nullable
	private static Spot faceSpot(ServerLevel level, BlockPos b, Direction dir, EntityDimensions dims, BlockState face) {
		double w = dims.width;
		double h = dims.height;
		Vec3 end;
		Vec3 start;
		switch (dir) {
			case UP -> {
				end = new Vec3(b.getX() + 0.5, b.getY() + 1.0, b.getZ() + 0.5);
				start = end.subtract(0, h, 0);
			}
			case DOWN -> {
				end = new Vec3(b.getX() + 0.5, b.getY() - h, b.getZ() + 0.5);
				start = end.add(0, h, 0);
			}
			default -> {
				double off = 0.5 + w / 2.0 + 0.01;
				end = new Vec3(b.getX() + 0.5 + dir.getStepX() * off, b.getY(), b.getZ() + 0.5 + dir.getStepZ() * off);
				start = end.subtract(dir.getStepX() * w, 0, dir.getStepZ() * w);
			}
		}
		AABB box = dims.makeBoundingBox(end);
		if (!level.noCollision(box) || level.containsAnyLiquid(box)) return null;
		return new Spot(end, start, face);
	}

	/** Vanilla placement on flesh floor inside the claim, or null. */
	@Nullable
	public static Spot findFallback(ServerLevel level, IncubatorData data, IncubatorData.Incubator main, BlockPos origin,
			EntityType<?> type) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		RandomSource random = level.getRandom();
		int r = cfg.spawnRadius.get();
		SpawnPlacements.Type placement = SpawnPlacements.getPlacementType(type);
		for (int t = 0; t < cfg.placementTries.get(); t++) {
			int x = origin.getX() + random.nextInt(2 * r + 1) - r;
			int z = origin.getZ() + random.nextInt(2 * r + 1) - r;
			for (int dy = 6; dy >= -8; dy--) {
				BlockPos pos = new BlockPos(x, origin.getY() + dy, z);
				if (data.claimerAt(pos) != main || !level.isLoaded(pos)) break;
				if (!level.getBlockState(pos.below()).is(FleshConversions.GROUND)) continue;
				if (!NaturalSpawner.isSpawnPositionOk(placement, level, pos, type)) continue;
				Vec3 end = new Vec3(x + 0.5, pos.getY(), z + 0.5);
				if (!level.noCollision(type.getAABB(end.x, end.y, end.z))) continue;
				if (cfg.fallbackSpawnRules.get()
						&& !SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.MOB_SUMMONED, pos, random)) continue;
				return new Spot(end, end, null);
			}
		}
		return null;
	}

	/** An open spot over flesh floor for a floating Big Incubator inside the claim (5.10, R6), or null. */
	@Nullable
	public static Vec3 findFloating(ServerLevel level, IncubatorData data, @Nullable IncubatorData.Incubator main,
			BlockPos origin, EntityType<?> type, int radius) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		RandomSource random = level.getRandom();
		EntityDimensions dims = type.getDimensions();
		int lo = Math.min(cfg.hoverMin.get(), cfg.hoverMax.get());
		int hi = Math.max(cfg.hoverMin.get(), cfg.hoverMax.get());
		double clear = cfg.wallClearance.get();
		for (int t = 0; t < cfg.placementTries.get(); t++) {
			int x = origin.getX() + random.nextInt(2 * radius + 1) - radius;
			int z = origin.getZ() + random.nextInt(2 * radius + 1) - radius;
			for (int dy = 10; dy >= -12; dy--) {
				BlockPos floor = new BlockPos(x, origin.getY() + dy, z);
				if ((main != null && data.claimerAt(floor) != main) || !level.isLoaded(floor)) break;
				if (!level.getBlockState(floor).is(FleshConversions.GROUND)) continue;
				if (!level.getBlockState(floor.above()).getCollisionShape(level, floor.above()).isEmpty()) continue;
				double floorTop = floor.getY() + 1.0;
				double y = floorTop + lo + random.nextInt(hi - lo + 1);
				Vec3 at = new Vec3(x + 0.5, y, z + 0.5);
				AABB body = dims.makeBoundingBox(at);
				AABB column = new AABB(body.minX - clear, floorTop + 0.01, body.minZ - clear, body.maxX + clear, body.maxY,
						body.maxZ + clear);
				if (level.noCollision(column) && !level.containsAnyLiquid(column)) return at;
				break;
			}
		}
		return null;
	}

	/** Creates and finalizes a mob of {@code type} at {@code pos} (not added). */
	@Nullable
	public static Mob create(ServerLevel level, EntityType<?> type, Vec3 pos) {
		Entity created = type.create(level);
		if (!(created instanceof Mob mob)) {
			if (created != null) created.discard();
			return null;
		}
		float yRot = level.getRandom().nextFloat() * 360.0F;
		mob.moveTo(pos.x, pos.y, pos.z, yRot, 0.0F);
		mob.setYHeadRot(yRot);
		mob.setYBodyRot(yRot);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(pos)), MobSpawnType.MOB_SUMMONED, null, null);
		return mob.isRemoved() ? null : mob;
	}

	/** Adds a created mob at a spot, emerging from the spot's face when it has one; false when the level refused it. */
	public static boolean addAt(ServerLevel level, Mob mob, Spot spot) {
		int ticks = CFConfig.INCUBATORS.emergeTicks.get();
		boolean emerge = spot.face() != null && ticks > 0 && !spot.start().equals(spot.end());
		if (emerge) {
			boolean noGravity = mob.isNoGravity();
			mob.moveTo(spot.start().x, spot.start().y, spot.start().z, mob.getYRot(), 0.0F);
			mob.getPersistentData().putByte(EMERGING_TAG, (byte) (noGravity ? 2 : 1));
			mob.setNoAi(true);
			mob.setNoGravity(true);
			mob.noPhysics = true;
		} else {
			mob.moveTo(spot.end().x, spot.end().y, spot.end().z, mob.getYRot(), 0.0F);
		}
		if (!level.addFreshEntity(mob)) return false;
		FleshConversions.effect(level, mob.getType().getDimensions().makeBoundingBox(spot.end()));
		if (emerge) EMERGING.put(mob.getUUID(), new Emerge(level.dimension(), spot.start(), spot.end(), spot.face(), ticks));
		return true;
	}

	/** Moves the emerging mobs of a level one tick out of their faces. */
	public static void tickEmerging(ServerLevel level) {
		if (EMERGING.isEmpty()) return;
		Iterator<Map.Entry<UUID, Emerge>> it = EMERGING.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Emerge> e = it.next();
			Emerge em = e.getValue();
			if (em.dimension != level.dimension()) continue;
			Entity entity = level.getEntity(e.getKey());
			if (!(entity instanceof Mob mob) || mob.isRemoved()) {
				it.remove();
				continue;
			}
			em.age++;
			double f = Math.min(1.0, em.age / (double) em.total);
			Vec3 p = em.start.lerp(em.end, f);
			mob.setPos(p.x, p.y, p.z);
			mob.setDeltaMovement(Vec3.ZERO);
			double w = mob.getBbWidth() / 2.0;
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, em.face), em.end.x, em.end.y + 0.1, em.end.z, 4,
					w, 0.1, w, 0.05);
			if (em.age >= em.total) {
				finish(mob);
				it.remove();
			}
		}
	}

	/** Ends an emergence: AI, physics and gravity back. Also for a mob loaded with the tag (saved mid-way). */
	public static void finish(Mob mob) {
		byte flag = mob.getPersistentData().getByte(EMERGING_TAG);
		if (flag == 0) return;
		mob.getPersistentData().remove(EMERGING_TAG);
		mob.setNoAi(false);
		mob.noPhysics = false;
		mob.setNoGravity(flag == 2);
	}

	static boolean isCeilingMob(ResourceLocation id) {
		return IncubatorPool.ids(CFConfig.INCUBATORS.ceilingMobs.get()).contains(id);
	}
}
