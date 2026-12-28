// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.EnumSet;

import com.SaintAlfonzo.creativecommon.CommonConfig;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Phantoms and sleep (TODO mob-and-block-tweaks #14, config [phantoms]): <ul>
 *   <li>they come after twice as long without sleep ({@code mixin/PhantomSpawnerRestMixin});</li>
 *   <li>they attack only players who have gone that long without sleep ({@code mixin/PhantomTargetSleeplessMixin});</li>
 *   <li>a phantom near a player with Phantom Bane flies away and is gone some seconds later, without drops. A named or
 *       otherwise persistent phantom flies away but stays in the world.</li>
 * </ul>
 */
public final class PhantomFear {

	/** Every phantom ({@code mixin/PhantomMoveTargetMixin}). */
	public interface Steered {
		void creativecommon$flyTo(Vec3 point);
	}

	private PhantomFear() {}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || event.getEntity().getType() != EntityType.PHANTOM) return;
		if (event.getEntity() instanceof Phantom phantom) phantom.goalSelector.addGoal(0, new FleeBaneGoal(phantom));
	}

	/** False only for a player who slept within the limit while [phantoms] onlySleepless is on. */
	public static boolean mayAttack(LivingEntity target) {
		if (!CommonConfig.PHANTOMS.onlySleepless.get() || !(target instanceof ServerPlayer player)) return true;
		int rest = player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
		return PhantomRules.isSleepless(rest, CommonConfig.PHANTOMS.insomniaMultiplier.get());
	}

	/** Above the phantom's own goals (1 to 3) and holding MOVE, so it neither sweeps nor circles meanwhile. */
	static final class FleeBaneGoal extends Goal {

		private static final double STEP = 24;

		private final Phantom phantom;
		private Player feared;
		private int ticks;

		FleeBaneGoal(Phantom phantom) {
			this.phantom = phantom;
			setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			feared = nearestBane();
			return feared != null;
		}

		/** Once scared it keeps going until it is gone; one that stays in the world calms down out of range. */
		@Override
		public boolean canContinueToUse() {
			return vanishes() || nearestBane() != null;
		}

		@Override
		public boolean isInterruptable() {
			return false;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			ticks = 0;
		}

		@Override
		public void tick() {
			phantom.setTarget(null);
			if (vanishes() && ++ticks >= CommonConfig.PHANTOMS.baneDespawnSeconds.get() * 20) {
				phantom.discard();
				return;
			}
			Player near = nearestBane();
			if (near != null) feared = near;
			if (feared == null) return;
			double[] to = PhantomRules.awayFrom(phantom.getX(), phantom.getY(), phantom.getZ(), feared.getX(), feared.getZ(), STEP);
			((Steered) phantom).creativecommon$flyTo(new Vec3(to[0], to[1], to[2]));
		}

		@Override
		public void stop() {
			feared = null;
		}

		private boolean vanishes() {
			return CommonConfig.PHANTOMS.baneDespawnSeconds.get() > 0 && !phantom.isPersistenceRequired() && !phantom.hasCustomName();
		}

		private Player nearestBane() {
			double range = CommonConfig.PHANTOMS.baneFleeRange.get();
			if (range <= 0) return null;
			Player best = null;
			double bestSqr = range * range;
			for (Player player : phantom.level.players()) {
				double d = player.distanceToSqr(phantom);
				if (d <= bestSqr && !player.isSpectator() && PhantomBaneRules.hasPhantomBane(player)) {
					best = player;
					bestSqr = d;
				}
			}
			return best;
		}
	}
}
