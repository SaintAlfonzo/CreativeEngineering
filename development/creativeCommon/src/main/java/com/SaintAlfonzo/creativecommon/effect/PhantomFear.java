// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.EnumSet;

import com.SaintAlfonzo.creativecommon.CommonConfig;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Phantoms and sleep (TODO mob-and-block-tweaks #14, config [phantoms]): <ul>
 *   <li>they come after a number of sleepless nights in a row, however long a day is ({@link PhantomRules.Nights},
 *       {@code mixin/PhantomSpawnerRestMixin});</li>
 *   <li>they attack only players who have gone that many nights without sleep ({@code mixin/PhantomTargetSleeplessMixin});</li>
 *   <li>a phantom near a player with Phantom Bane flies away and is gone some seconds later, without drops. A named or
 *       otherwise persistent phantom flies away but stays in the world.</li>
 * </ul>
 */
public final class PhantomFear {

	/** Every phantom ({@code mixin/PhantomMoveTargetMixin}). */
	public interface Steered {
		void creativecommon$flyTo(Vec3 point);
	}

	private static final String DATA = "creativecommon_sleepless";
	private static final int LOOK_TICKS = 20;
	/** Time of day from which sleep is that night's sleep (beds work from 12542, in rain from 12010). */
	private static final int NIGHT_START = 12000;

	private PhantomFear() {}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || event.getEntity().getType() != EntityType.PHANTOM) return;
		if (event.getEntity() instanceof Phantom phantom) phantom.goalSelector.addGoal(0, new FleeBaneGoal(phantom));
	}

	/** False only for a player short of the sleepless nights while [phantoms] onlySleepless is on. */
	public static boolean mayAttack(LivingEntity target) {
		return !CommonConfig.PHANTOMS.onlySleepless.get() || !(target instanceof ServerPlayer player)
				|| PhantomRules.isSleepless(nights(player), CommonConfig.PHANTOMS.sleeplessNights.get());
	}

	/** What the phantom spawner takes for the player's time since rest. */
	public static int spawnerRest(ServerPlayer player) {
		return PhantomRules.spawnerRest(nights(player), CommonConfig.PHANTOMS.sleeplessNights.get());
	}

	/** Sleepless nights in a row, saved with the player. Death resets Time Since Rest and so the count. */
	public static int nights(ServerPlayer player) {
		return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(DATA).getInt("nights");
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		CompoundTag saved = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(DATA);
		long day = day(player);
		boolean slept = saved.getBoolean("slept") && saved.getLong("day") == day;
		save(player, PhantomRules.Nights.since(saved.getInt("nights"), day, rest(player), slept));
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.tickCount % LOOK_TICKS != 0 || !(event.player instanceof ServerPlayer player)) return;
		CompoundTag saved = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(DATA);
		long time = player.server.overworld().getDayTime();
		boolean night = Math.floorMod(time, 24000L) >= NIGHT_START;
		PhantomRules.Nights before = saved.isEmpty() ? PhantomRules.Nights.since(0, day(player), rest(player), false)
				: new PhantomRules.Nights(saved.getInt("nights"), saved.getLong("day"), saved.getInt("rest"), saved.getBoolean("slept"));
		save(player, before.next(day(player), rest(player), night));
	}

	private static long day(ServerPlayer player) {
		return Math.floorDiv(player.server.overworld().getDayTime(), 24000L);
	}

	private static int rest(ServerPlayer player) {
		return player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
	}

	private static void save(ServerPlayer player, PhantomRules.Nights nights) {
		CompoundTag data = player.getPersistentData();
		CompoundTag kept = data.getCompound(Player.PERSISTED_NBT_TAG);
		CompoundTag own = new CompoundTag();
		own.putInt("nights", nights.count());
		own.putLong("day", nights.day());
		own.putInt("rest", nights.rest());
		own.putBoolean("slept", nights.slept());
		kept.put(DATA, own);
		data.put(Player.PERSISTED_NBT_TAG, kept);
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
