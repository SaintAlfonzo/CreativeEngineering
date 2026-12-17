// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import java.util.EnumSet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.ModList;
import net.minecraft.sounds.SoundEvents;

/**
 * A tamed cat with nothing to do is asleep about {@code [cats] sleepShare} of the time, day or night (PET-43). It lies
 * down where it is, and wakes when its nap is over, when it is hurt, has a target, or its owner moves off, goes to bed
 * or holds its food. Wild cats are left alone. A Cozy cat with a home naps in its bed instead, by Cozy's own routine
 * stretched to the same share ({@link #napStep}, mixin/CozyHomeNapMixin).
 *
 * <p>Two goals share one {@link Clock}: a standing cat's holds the movement flags, so strolling does not interrupt it
 * (following, at a higher priority, does). A sitting cat's holds none, since the sit goal keeps those.
 */
public final class CatSleepGoal extends Goal {

	private static final int MIN_NAP = 1200;
	private static final int MAX_NAP = 4800;
	private static final double OWNER_LEAVES = 10 * 10;

	private static final class Clock {
		long wakeUntil = -1;
		long sleepUntil;
		boolean asleep;
	}

	private final Cat cat;
	private final Clock clock;
	private final boolean sitting;

	private CatSleepGoal(Cat cat, Clock clock, boolean sitting) {
		this.cat = cat;
		this.clock = clock;
		this.sitting = sitting;
		if (!sitting) setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	/** Forge bus. */
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide || !(event.getEntity() instanceof Cat cat)) return;
		Clock clock = new Clock();
		// after following (6), attacking (9) and breeding (10), before strolling (11)
		cat.goalSelector.addGoal(10, new CatSleepGoal(cat, clock, false));
		cat.goalSelector.addGoal(10, new CatSleepGoal(cat, clock, true));
	}

	/** Forge bus. A lying cat purrs four times a second, which is too much for half the day: once in a while instead. */
	public static void onSound(PlayLevelSoundEvent.AtEntity event) {
		if (event.getEntity() instanceof Cat cat && !cat.level.isClientSide && event.getSound() == SoundEvents.CAT_PURR
				&& cat.isLying() && napping(cat) && cat.getRandom().nextInt(40) != 0) {
			event.setCanceled(true);
		}
	}

	private static boolean napping(Cat cat) {
		return cat.goalSelector.getRunningGoals().anyMatch(goal -> goal.getGoal() instanceof CatSleepGoal);
	}

	/** Ends the nap of a standing cat. */
	static void wake(Cat cat) {
		cat.goalSelector.getRunningGoals().forEach(goal -> {
			if (goal.getGoal() instanceof CatSleepGoal nap && !nap.sitting) nap.clock.sleepUntil = 0;
		});
	}

	private static double share() {
		return CompatConfig.CATS.sleepShare.get();
	}

	/** Ticks one step of Cozy's 300 step home nap lasts, so that naps in a home take the set share beside 6000 ticks awake. */
	public static int napStep() {
		return Math.max(1, (int) Math.round(20 * share() / (1 - share())));
	}

	/** Awake time that makes a nap of average length the set share, half to one and a half times over. */
	private void stayAwake(long now) {
		RandomSource random = cat.getRandom();
		double average = (MIN_NAP + MAX_NAP) / 2.0 * (1 - share()) / share();
		clock.wakeUntil = now + (long) (average * (0.5 + random.nextDouble()));
	}

	private boolean idle() {
		if (share() <= 0 || !cat.isTame() || !cat.isOnGround() || cat.isInWater() || cat.isPassenger() || cat.isVehicle()
				|| cat.isLeashed() || cat.isInLove() || cat.getTarget() != null || cat.hurtTime > 0 || cat.isOnFire()) return false;
		if (sits() != sitting) return false;
		if (ModList.get().isLoaded("cozys_improved_cats") && CozyCats.atHome(cat)) return false;
		LivingEntity owner = cat.getOwner();
		if (owner == null) return true;
		if (owner.isSleeping()) return false;
		if (sitting) return true;
		return cat.distanceToSqr(owner) < OWNER_LEAVES && !(owner instanceof Player player && holdsFood(player));
	}

	/** Told to sit, or sitting because its owner is not here (the sit goal runs then too). */
	private boolean sits() {
		return cat.isOrderedToSit() || cat.getOwner() == null;
	}

	private boolean holdsFood(Player player) {
		ItemStack main = player.getMainHandItem();
		ItemStack off = player.getOffhandItem();
		return cat.isFood(main) || cat.isFood(off);
	}

	@Override
	public boolean canUse() {
		if (!idle()) return false;
		long now = cat.level.getGameTime();
		if (clock.wakeUntil < 0) stayAwake(now);
		return now >= clock.wakeUntil && !clock.asleep && !cat.isLying() && cat.getNavigation().isDone();
	}

	@Override
	public boolean canContinueToUse() {
		return idle() && cat.level.getGameTime() < clock.sleepUntil;
	}

	@Override
	public void start() {
		clock.asleep = true;
		clock.sleepUntil = cat.level.getGameTime() + MIN_NAP + cat.getRandom().nextInt(MAX_NAP - MIN_NAP + 1);
		cat.getNavigation().stop();
		cat.setInSittingPose(false);
		cat.setLying(true);
	}

	@Override
	public void stop() {
		clock.asleep = false;
		stayAwake(cat.level.getGameTime());
		cat.setLying(false);
		cat.setInSittingPose(sits());
	}

	/** The sit goal starts over every few ticks while the owner is away, sitting pose included. */
	@Override
	public void tick() {
		if (cat.isInSittingPose()) cat.setInSittingPose(false);
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}
}
