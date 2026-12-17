// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CFConfig;
import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * What incubators spend lifeforce on (FTH plan 5.5, 5.6, 5.8, 5.10): spawns, the Herpad's and Cradle's summons,
 * promotion, and the Big Incubator's nudge on load.
 */
public final class IncubatorSummons {

	/** Set on a Cradle that burst into its births, so its discard is not taken for a despawn (no refund). */
	public static final String BURST_TAG = "creativeflesh.burst";

	private IncubatorSummons() {}

	/**
	 * One spawn try of an incubator (5.5): a player within {@code playerRange}, the group below its spawned cap, a
	 * weighted pick from the pool (Big Incubators for big mains only, no incubator once the main has
	 * {@code subLimit} subs), the main's LF at least the cost, then a flesh face, else vanilla placement. A spawned
	 * incubator registers as a sub itself (its chunk is claimed) and is not counted in the cap.
	 *
	 * <p>While the main remembers a spot ({@link Awareness}), the flesh face nearest to it is taken. {@code extra}: the second
	 * try per interval, made only then and only from the upper {@code extraSpawnShare} of the tank (D81).
	 */
	static void trySpawn(ServerLevel level, IncubatorData data, IncubatorData.Incubator inc, Mob self, boolean extra) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		IncubatorData.Incubator main = data.mainOf(inc);
		if (main == null) return;
		BlockPos noticed = Awareness.spot(level, main);
		if (extra && noticed == null) return;
		double keep = extra ? AwarenessRules.keep(data.capacity(main), CFConfig.AWARENESS.extraSpawnShare.get()) : 0;
		if (!level.hasNearbyAlivePlayer(self.getX(), self.getY(), self.getZ(), cfg.playerRange.get())) return;
		if (data.aliveSpawned(main) >= data.spawnCap(main)) return;
		Set<net.minecraft.resources.ResourceLocation> bigOnly = IncubatorPool.ids(cfg.bigMainOnly.get());
		int subLimit = main.big ? cfg.bigSubLimit.get() : cfg.smallSubLimit.get();
		IncubatorPool.Entry pick = IncubatorPool.pick(level.getRandom(), e ->
				(main.big || !bigOnly.contains(e.id()))
						&& (!IncubatorPool.isIncubator(e.type()) || main.subs.size() < subLimit));
		if (pick == null || main.lf - pick.cost() < keep) return;
		BlockPos origin = self.blockPosition();
		IncubatorSpawning.Spot spot;
		if (IncubatorPool.BIG_INCUBATOR.equals(pick.id())) {
			Vec3 at = IncubatorSpawning.findFloating(level, data, main, origin, pick.type(), cfg.spawnRadius.get());
			spot = at == null ? null : new IncubatorSpawning.Spot(at, at, null);
		} else {
			spot = IncubatorSpawning.findFace(level, data, main, origin, pick.type(), IncubatorSpawning.isCeilingMob(pick.id()), noticed);
			if (spot == null) spot = IncubatorSpawning.findFallback(level, data, main, origin, pick.type());
		}
		if (spot == null) return;
		Mob mob = IncubatorSpawning.create(level, pick.type(), spot.end());
		if (mob == null) return;
		if (!data.spend(main, pick.cost())) return;
		if (!IncubatorSpawning.addAt(level, mob, spot)) {
			data.addLf(main, pick.cost());
			main.spent -= pick.cost();
			return;
		}
		if (!IncubatorPool.isIncubator(pick.type())) data.recordSpawn(inc, mob.getUUID(), pick.cost());
	}

	/**
	 * Promotion (5.8): a small main at {@code promoteFill} of its capacity, with all its capacity subs and
	 * {@code promoteSpent} LF spent, pays {@code promoteCost} and spawns a floating Big Incubator in its claim, which
	 * becomes the main (the join handler calls {@link IncubatorData#promote}).
	 */
	static void tryPromote(ServerLevel level, IncubatorData data, IncubatorData.Incubator main, Mob self) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		double cost = cfg.promoteCost.get();
		if (main.lf < data.capacity(main) * cfg.promoteFill.get() || main.lf < cost) return;
		if (main.subs.size() < cfg.smallMaxCapacitySubs.get() || data.countedSubs(main).size() < cfg.smallMaxCapacitySubs.get()) return;
		if (main.spent < cfg.promoteSpent.get()) return;
		EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(IncubatorPool.BIG_INCUBATOR);
		if (type == null) return;
		int radius = 16 * cfg.smallClaimRadius.get() + 8;
		Vec3 at = IncubatorSpawning.findFloating(level, data, main, self.blockPosition(), type, radius);
		if (at == null) return;
		Mob big = IncubatorSpawning.create(level, type, at);
		if (big == null) return;
		IncubatorEvents.promoting(big.getUUID(), main.id);
		if (!IncubatorSpawning.addAt(level, big, new IncubatorSpawning.Spot(at, at, null))) {
			IncubatorEvents.notPromoting(big.getUUID());
			return;
		}
		CreativeFlesh.LOGGER.debug("[creativeflesh] incubator {} promoted Big Incubator {} at {}", main.id, big.getUUID(), at);
	}

	/** 5.10, R6: a random drift of up to {@code nudge} blocks, only into free space and keeping the hover range. */
	static void nudge(ServerLevel level, Mob mob) {
		CFConfig.Incubators cfg = CFConfig.INCUBATORS;
		double max = cfg.nudge.get();
		if (max <= 0) return;
		RandomSource r = level.getRandom();
		Vec3 v = new Vec3(r.nextDouble() * 2 - 1, r.nextDouble() * 2 - 1, r.nextDouble() * 2 - 1);
		if (v.length() > 1) v = v.normalize();
		v = v.scale(max * r.nextDouble());
		AABB moved = mob.getBoundingBox().move(v);
		if (!level.noCollision(mob, moved) || level.containsAnyLiquid(moved)) return;
		double gap = gapBelow(level, mob, moved, cfg.hoverMax.get() + 2);
		if (gap < cfg.hoverMin.get()) return;
		if (gap > cfg.hoverMax.get() && v.y > 0) return;
		mob.setPos(mob.getX() + v.x, mob.getY() + v.y, mob.getZ() + v.z);
	}

	/** Free blocks under a box down to the first collision, up to {@code limit}. */
	private static double gapBelow(ServerLevel level, Entity entity, AABB box, int limit) {
		double step = 0.25;
		for (double d = step; d <= limit; d += step) {
			if (!level.noCollision(entity, new AABB(box.minX, box.minY - d, box.minZ, box.maxX, box.minY - d + step, box.maxZ))) {
				return d - step;
			}
		}
		return limit;
	}

	/**
	 * A Herpad's or Cradle's summon (MobAngerProcedure, FthPaidSummonsMixin): paid from the tank of the main that claims
	 * the spawn's chunk, at the mob's pool cost; recorded as that main's spawn (cap, despawn refund). Too little LF:
	 * nothing spawns. Outside any claim: free when {@code summonsOutsideClaims}, else nothing.
	 */
	public static boolean add(LevelAccessor world, Entity entity) {
		if (!(world instanceof ServerLevel level) || !IncubatorEvents.on()) return world.addFreshEntity(entity);
		IncubatorData data = IncubatorData.get(level);
		IncubatorData.Incubator main = data.claimerAt(entity.blockPosition());
		if (main == null) {
			return CFConfig.INCUBATORS.summonsOutsideClaims.get() && world.addFreshEntity(entity);
		}
		double cost = IncubatorPool.cost(entity.getType());
		if (!data.spend(main, cost)) return false;
		if (!world.addFreshEntity(entity)) {
			data.addLf(main, cost);
			main.spent -= cost;
			return false;
		}
		if (!IncubatorPool.isIncubator(entity.getType())) data.recordSpawn(main, entity.getUUID(), cost);
		return true;
	}

	/** A Cradle's discard when it bursts: marked first, so it refunds nothing. */
	public static void burst(Entity entity) {
		entity.getPersistentData().putBoolean(BURST_TAG, true);
		entity.discard();
	}
}
