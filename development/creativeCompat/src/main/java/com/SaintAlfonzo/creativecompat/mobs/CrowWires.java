// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mobs;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.github.alexthe666.alexsmobs.entity.EntityCrow;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

/**
 * Crows rest on Immersive Engineering wires (row new-blocks #3, plan_scratchpad_1214.md R32): every wire, rope and steel
 * cable, insulated or not. The crow flies to a point of the catenary that is not too steep and sits on it until its time is
 * over, someone comes close or the wire is gone. Wires never shock a crow ({@link CrowShocks}). Registered only with Alex's
 * Mobs and Immersive Engineering.
 */
public final class CrowWires {

	/** Persistent data of a rare crow: its made-up charge, shown by WthitCrow. */
	public static final String CHARGE = "creativecompat:crow_charge";
	public static final int CAPACITY = 10_000;

	private CrowWires() {}

	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide || !(event.getEntity() instanceof EntityCrow crow)) return;
		crow.goalSelector.addGoal(6, new PerchGoal(crow));
	}

	/** A crow that carries the made-up buffer; the same crows every time. */
	public static boolean charged(EntityCrow crow) {
		return Math.floorMod(crow.getUUID().hashCode(), 1000) < CompatConfig.CROWS.chargedChance.get() * 1000;
	}

	/** A place on a wire: {@code t} along it, seen from {@code from}. */
	private record Spot(Connection wire, ConnectionPoint from, double t) {
		Vec3 pos() {
			return Vec3.atLowerCornerOf(from.position()).add(wire.getPoint(t, from)).add(0, wire.type.getRenderDiameter() / 2, 0);
		}

		float acrossYaw(boolean back) {
			double dx = wire.getCatenaryData().getDeltaX(), dz = wire.getCatenaryData().getDeltaZ();
			return (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) + (back ? 180 : 0);
		}
	}

	private static final class PerchGoal extends Goal {

		private final EntityCrow crow;
		@Nullable
		private Spot spot;
		private boolean landed;
		private int left, flying;
		private float yaw;

		PerchGoal(EntityCrow crow) {
			this.crow = crow;
			setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
		}

		private boolean free() {
			return CompatConfig.CROWS.wires.get() && !crow.isBaby() && !crow.isSitting() && !crow.isPassenger() && !crow.isVehicle()
					&& crow.getCommand() == 0 && crow.getTarget() == null && !crow.aiItemFlag && !crow.isInLove() && !crow.isInWaterOrBubble();
		}

		@Override
		public boolean canUse() {
			if (crow.getRandom().nextInt(reducedTickDelay(CompatConfig.CROWS.wireInterval.get())) != 0 || !free()) return false;
			spot = find((ServerLevel) crow.level);
			return spot != null;
		}

		@Nullable
		private Spot find(ServerLevel level) {
			GlobalWireNetwork net = GlobalWireNetwork.getNetwork(level);
			if (net == null) return null;
			RandomSource random = crow.getRandom();
			ChunkPos here = crow.chunkPosition();
			List<Spot> spots = new ArrayList<>();
			for (int x = -2; x <= 2; x++) {
				for (int z = -2; z <= 2; z++) {
					ChunkPos chunk = new ChunkPos(here.x + x, here.z + z);
					if (!level.hasChunk(chunk.x, chunk.z)) continue;
					for (ConnectionPoint end : net.getAllConnectorsIn(chunk)) {
						LocalWireNetwork local = net.getNullableLocalNet(end);
						if (local == null) continue;
						for (Connection wire : local.getConnections(end)) {
							// both ends list the wire; take it from its first end, or from here when that end is far away
							if (wire.isInternal() || wire.getCatenaryData().isVertical()) continue;
							Spot s = new Spot(wire, end, 0.15 + random.nextDouble() * 0.7);
							if (fits(level, s)) spots.add(s);
						}
					}
				}
			}
			return spots.isEmpty() ? null : spots.get(random.nextInt(spots.size()));
		}

		private boolean fits(ServerLevel level, Spot s) {
			if (Math.abs(s.wire().getSlope(s.t(), s.from())) > CompatConfig.CROWS.maxSlope.get()) return false;
			Vec3 pos = s.pos();
			if (pos.distanceToSqr(crow.position()) > 40 * 40) return false;
			AABB box = crow.getType().getDimensions().makeBoundingBox(pos);
			if (!level.isLoaded(new BlockPos(pos)) || !level.noCollision(crow, box.move(0, 0.05, 0))) return false;
			return level.getEntitiesOfClass(EntityCrow.class, box.inflate(0.15), c -> c != crow).isEmpty();
		}

		private boolean wireStands() {
			GlobalWireNetwork net = GlobalWireNetwork.getNetwork(crow.level);
			LocalWireNetwork local = net == null ? null : net.getNullableLocalNet(spot.from());
			return local != null && local.getConnections(spot.from()).contains(spot.wire());
		}

		private boolean disturbed() {
			if (crow.hurtTime > 0) return true;
			Player near = crow.level.getNearestPlayer(crow, 4);
			return near != null && !near.isSpectator() && !near.isShiftKeyDown() && !crow.isOwnedBy(near);
		}

		@Override
		public boolean canContinueToUse() {
			if (spot == null || !free() || left <= 0 || flying > 200) return false;
			if (crow.tickCount % 10 == 0 && (!wireStands() || disturbed())) return false;
			return true;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			landed = false;
			flying = 0;
			left = 20 * (30 + crow.getRandom().nextInt(150));
			yaw = spot.acrossYaw(crow.getRandom().nextBoolean());
			crow.setFlying(true);
		}

		@Override
		public void tick() {
			Vec3 pos = spot.pos();
			if (!landed) {
				flying++;
				crow.setFlying(true);
				crow.getMoveControl().setWantedPosition(pos.x, pos.y + 0.25, pos.z, 1.0);
				if (crow.position().distanceToSqr(pos) > 1.2) return;
				landed = true;
				crow.getNavigation().stop();
			}
			left--;
			// The crow's own tick turns gravity back on when it does not fly; this runs before it moves.
			crow.setFlying(false);
			crow.setNoGravity(true);
			crow.setDeltaMovement(Vec3.ZERO);
			crow.getMoveControl().setWantedPosition(pos.x, pos.y, pos.z, 0);
			crow.setPos(pos);
			crow.fallDistance = 0;
			crow.setYRot(yaw);
			crow.setYBodyRot(yaw);
			if (charged(crow)) {
				int charge = crow.getPersistentData().getInt(CHARGE);
				if (charge < CAPACITY) crow.getPersistentData().putInt(CHARGE, Math.min(CAPACITY, charge + 4));
			}
		}

		@Override
		public void stop() {
			spot = null;
			if (landed) {
				crow.getPersistentData().remove(CHARGE);
				if (!crow.isSitting()) crow.setFlying(true);
				crow.setDeltaMovement(crow.getDeltaMovement().add(0, 0.2, 0));
			}
			landed = false;
		}
	}
}
