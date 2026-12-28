// SPDX-License-Identifier: GPL-3.0-only
// Derived from Room For Two 0.2.0 BedOccupancyTracker.java (Sir_Cow, MIT, see NOTICE-upstream-MIT.txt), recovered from
// the release jar with Vineflower and Mojang names. Fork changes: getSlot(LivingEntity), the sleeper's bed slot on
// either side, for the sleeping hitbox (room-for-two-fork #2); the slot rules moved to BedSlots (first sleeper right,
// left or face-up at random, #3); a player's click point on the bed picks the side (#3); the bed's sleepers are listed
// for the sharing rules (#4) and keep the bed occupied when one of them gets up; a bed holds two (#7).
package sircow.roomfortwo.util;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import sircow.roomfortwo.platform.Services;

public final class BedOccupancyTracker {
	private static final Map<Integer, Integer> clientSlotCache = new ConcurrentHashMap<>();
	private static final Map<BlockPos, BedSlots> serverBeds = new ConcurrentHashMap<>();
	// player id -> where they clicked the bed and the game time, read when they lie down in the same tick
	private static final Map<Integer, Click> clicks = new ConcurrentHashMap<>();

	private record Click(Vec3 point, long time) {
	}

	private BedOccupancyTracker() {
	}

	public static int getSlot(int entityId) {
		return clientSlotCache.getOrDefault(entityId, 0);
	}

	// The bed slot of a sleeper: the client cache on the client, the bed's slots on the server (0 when unknown, as on the
	// client).
	public static int getSlot(LivingEntity sleeper) {
		if (sleeper.getLevel().isClientSide()) {
			return getSlot(sleeper.getId());
		}
		BlockPos bedPos = sleeper.getSleepingPos().orElse(null);
		BedSlots slots = bedPos == null ? null : serverBeds.get(bedPos);
		int slot = slots == null ? -1 : slots.slotOf(sleeper.getId());
		return slot == -1 ? 0 : slot;
	}

	public static void updateClientCache(Map<Integer, Integer> map) {
		clientSlotCache.putAll(map);
	}

	public static void cleanClientEntity(int entityId) {
		clientSlotCache.remove(entityId);
	}

	public static void rememberClick(LivingEntity player, Vec3 point) {
		clicks.put(player.getId(), new Click(point, player.getLevel().getGameTime()));
	}

	// The point that picks a sleeper's side: the player's click on the bed this tick, else where they stood.
	public static Vec3 entryPoint(LivingEntity sleeper, Vec3 preSleepPos) {
		Click click = clicks.remove(sleeper.getId());
		return click != null && click.time() == sleeper.getLevel().getGameTime() ? click.point() : preSleepPos;
	}

	// Everyone asleep in the bed whose head is at bedPos.
	public static List<LivingEntity> sleepersIn(Level level, BlockPos bedPos, int exceptId) {
		return level.getEntitiesOfClass(
			LivingEntity.class,
			new AABB(bedPos).inflate(4.0),
			entity -> entity.isSleeping() && entity.getId() != exceptId && entity.getSleepingPos().<Boolean>map(bedPos::equals).orElse(false)
		);
	}

	// Upstream's side test: is the point on the bed's left, seen from its foot.
	public static boolean isLeftSide(BlockState bedState, BlockPos bedPos, Vec3 point) {
		if (point == null || !bedState.hasProperty(BedBlock.FACING)) {
			return false;
		}
		Direction facing = bedState.getValue(BedBlock.FACING);
		float middleX = (float)bedPos.getX() + 0.5F;
		float middleZ = (float)bedPos.getZ() + 0.5F;
		float x = (float)point.get(Axis.X);
		float z = (float)point.get(Axis.Z);
		return facing == Direction.NORTH && x < middleX
			|| facing == Direction.SOUTH && x > middleX
			|| facing == Direction.WEST && z > middleZ
			|| facing == Direction.EAST && z < middleZ;
	}

	// False when the entering sleeper was refused: the bed already holds two (PFR-19, row #7).
	public static boolean updateBedOccupancy(ServerLevel level, BlockPos bedPos, int leavingEntityId, int enteringEntityId, Vec3 enteringPos) {
		if (bedPos == null) {
			return true;
		}
		List<LivingEntity> sleepers = sleepersIn(level, bedPos, leavingEntityId);
		Set<Integer> present = sleepers.stream().<Integer>map(Entity::getId).collect(Collectors.toSet());
		BedSlots slots = serverBeds.computeIfAbsent(bedPos, k -> new BedSlots());
		slots.retain(present::contains);
		boolean entered = true;
		if (enteringPos != null) {
			entered = slots.enter(enteringEntityId, isLeftSide(level.getBlockState(bedPos), bedPos, enteringPos), level.random.nextInt(3));
		}
		if (slots.isEmpty()) {
			serverBeds.remove(bedPos);
			return entered;
		}
		Services.NETWORK.broadcastBedOccupancy(level, bedPos, slots.slots());
		// a face-up sleeper may have rolled to a side: villagers rebuild their hitbox (VillagerMixin.makeBoundingBox)
		for (LivingEntity sleeper : sleepers) {
			if (sleeper instanceof Villager) {
				sleeper.setPos(sleeper.getX(), sleeper.getY(), sleeper.getZ());
			}
		}
		return entered;
	}

	// The bed already holds two sleepers (PFR-19), not counting exceptId.
	public static boolean isFull(Level level, BlockPos bedPos, int exceptId) {
		return sleepersIn(level, bedPos, exceptId).size() >= BedSlots.CAPACITY;
	}

	// Vanilla clears OCCUPIED when any sleeper gets up; a bed someone still sleeps in stays occupied.
	public static void keepOccupied(ServerLevel level, BlockPos bedPos, int leftId) {
		if (bedPos == null || sleepersIn(level, bedPos, leftId).isEmpty()) {
			return;
		}
		BlockState state = level.getBlockState(bedPos);
		if (state.getBlock() instanceof BedBlock && !state.getValue(BedBlock.OCCUPIED)) {
			level.setBlock(bedPos, state.setValue(BedBlock.OCCUPIED, true), 3);
		}
	}
}
