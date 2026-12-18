// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.ModList;

/**
 * A tamed, standing cat plays with an item on the ground now and then ({@code [cats] itemPlaySeconds}; rows
 * mob-and-block-tweaks #9, #10 and #17), only one of the tag {@code creativecompat:cat_toys}: it knocks it about, off a ledge when it lies on one, or carries it to another place
 * 5 to 10 blocks away. The item stays an item entity all the time, held at the cat's mouth, so it can be picked up as
 * ever, is saved as ever, and its time to despawn runs on. {@link ItemSpots} keeps it out of harm.
 *
 * <p>Cozy's home goal holds the cats of a home every tick; it gives way while a play is on or about to start
 * ({@link #takes}, mixin/CozyHomeGoalFeatherMixin).
 */
public final class CatItemPlayGoal extends Goal {

	/**
	 * The only items cats play with (PET-61, row mob-and-block-tweaks #17): wool, string, bottles, earth (dirt, stone,
	 * cobblestone, gravel, sand, clay, pebbles), sticks and twigs, saplings and flowers; packs and worlds add more.
	 */
	private static final TagKey<Item> TOYS = TagKey.create(Registry.ITEM_REGISTRY,
			new ResourceLocation(CreativeCompat.MOD_ID, "cat_toys"));
	/** Items cats leave alone even when they are in {@link #TOYS}, for packs and worlds to fill. */
	private static final TagKey<Item> IGNORED = TagKey.create(Registry.ITEM_REGISTRY,
			new ResourceLocation(CreativeCompat.MOD_ID, "cat_ignored"));
	private static final TagKey<Item> PROTECTED = TagKey.create(Registry.ITEM_REGISTRY,
			new ResourceLocation("cozys-improved-cats", "protected_dropped_food"));

	private static final int RANGE = 8;
	private static final int LAIN = 200;
	private static final int LONGEST = 400;
	private static final int LOOK_EVERY = 60;
	private static final double REACH = 1.2;
	/** Vanilla cats walk to their owner from 10 blocks. */
	private static final double OWNER_LEAVES = 10 * 10;
	private static final double CARRY_LEAST = 5.5;
	private static final double CARRY_MOST = 9.5;

	private record Claim(int cat, long until) {}

	/** One cat to an item. */
	private static final Map<ItemEntity, Claim> CLAIMS = new WeakHashMap<>();
	/** Goals with an item in the mouth; server thread only. */
	private static final List<CatItemPlayGoal> CARRYING = new ArrayList<>();

	private enum Act { BAT, CARRY }

	private final Cat cat;
	private long since = -1;
	private float wait;
	private long lookAgain;
	private long readyUntil;
	private boolean running;

	private ItemEntity item;
	private Act act;
	/** Where the item is taken. */
	private BlockPos goal;
	private int ticks;
	private int swings;
	private int rest;
	private double swungFrom;
	private boolean held;
	private long heldTick;
	private Vec3 before = Vec3.ZERO;

	private CatItemPlayGoal(Cat cat) {
		this.cat = cat;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	/** Forge bus. */
	public static void onJoin(EntityJoinLevelEvent event) {
		// beside napping (CatSleepGoal): after following, attacking and breeding, before strolling
		if (!event.getLevel().isClientSide && event.getEntity() instanceof Cat cat) cat.goalSelector.addGoal(10, new CatItemPlayGoal(cat));
	}

	/** Whether this cat is at play, or has found an item and starts now. */
	public static boolean takes(Cat cat) {
		if (CompatConfig.CATS.itemPlaySeconds.get() <= 0) return playing(cat);
		for (var wrapped : cat.goalSelector.getAvailableGoals()) {
			if (wrapped.getGoal() instanceof CatItemPlayGoal play) return play.running || play.canUse();
		}
		return false;
	}

	private static boolean playing(Cat cat) {
		return cat.goalSelector.getAvailableGoals().stream()
				.anyMatch(wrapped -> wrapped.getGoal() instanceof CatItemPlayGoal play && play.running);
	}

	// ------------------------------------------------------------------ who and what

	private boolean free() {
		if (!cat.isAlive() || !cat.isTame() || cat.isOrderedToSit() || cat.isInSittingPose() || cat.isLying() || cat.isSleeping()
				|| cat.isPassenger() || cat.isVehicle() || cat.isLeashed() || cat.isInLove() || cat.getTarget() != null
				|| cat.hurtTime > 0 || cat.isOnFire() || cat.isInWater()) return false;
		if (ModList.get().isLoaded("domesticationinnovation") && CatFeather.chasing(cat)) return false;
		boolean cozy = ModList.get().isLoaded("cozys_improved_cats");
		if (cozy && !CozyCats.mayPlay(cat)) return false;
		if (cozy && CozyCats.atHome(cat)) return true;
		LivingEntity owner = cat.getOwner();
		return owner != null && cat.distanceToSqr(owner) < OWNER_LEAVES;
	}

	private boolean toy(ItemEntity found) {
		ItemStack stack = found.getItem();
		if (!found.isAlive() || stack.isEmpty() || !found.isOnGround() || found.isInWater() || found.isNoGravity()
				|| found.hasPickUpDelay() || found.getAge() == -32768 || Math.max(found.getAge(), found.tickCount) < LAIN
				|| found.getOwner() != null) return false;
		if (!stack.is(TOYS) || stack.isEdible() || cat.isFood(stack) || stack.is(IGNORED) || stack.is(PROTECTED)) return false;
		if (ModList.get().isLoaded("cozys_improved_cats") && CozyCats.thrownBall(stack)) return false;
		Claim claim = CLAIMS.get(found);
		return claim == null || claim.cat == cat.getId() || claim.until < cat.level.getGameTime();
	}

	/** Near enough to its owner, or inside its home. */
	private boolean within(Vec3 place) {
		if (ModList.get().isLoaded("cozys_improved_cats") && CozyCats.atHome(cat)) return CozyCats.inHome(cat, place);
		LivingEntity owner = cat.getOwner();
		return owner != null && owner.distanceToSqr(place.x, owner.getY(), place.z) < (OWNER_LEAVES - 19);
	}

	@Override
	public boolean canUse() {
		int seconds = CompatConfig.CATS.itemPlaySeconds.get();
		if (seconds <= 0) return false;
		long now = cat.level.getGameTime();
		if (now <= readyUntil && item != null) return item.isAlive() && free();
		if (since < 0) pause(now);
		if (now < since + (long) (seconds * 20 * wait) || now < lookAgain) return false;
		lookAgain = now + LOOK_EVERY;
		if (!cat.isOnGround() || !free() || !ForgeEventFactory.getMobGriefingEvent(cat.level, cat) || !find()) return false;
		readyUntil = now + 4;
		return true;
	}

	/** Half to one and a half times the set time until the next play. */
	private void pause(long now) {
		since = now;
		wait = 0.5F + cat.getRandom().nextFloat();
	}

	/** An item on a ledge before any other, then the nearest one the cat can do something with. */
	private boolean find() {
		BlockPos at = cat.blockPosition();
		if (!cat.level.hasChunksAt(at.offset(-24, 0, -24), at.offset(24, 0, 24))) return false;
		List<ItemEntity> toys = cat.level.getEntitiesOfClass(ItemEntity.class, cat.getBoundingBox().inflate(RANGE, 3, RANGE), this::toy);
		toys.sort(Comparator.<ItemEntity>comparingInt(found -> ledgePush(found) != null ? 0 : 1).thenComparingDouble(cat::distanceToSqr));
		for (ItemEntity found : toys.subList(0, Math.min(4, toys.size()))) {
			if (!within(found.position()) || pathTo(found) == null) continue;
			boolean ledge = ledgePush(found) != null;
			if (ledge || cat.getRandom().nextInt(3) == 0 && push(found) != null) {
				act = Act.BAT;
				swings = 2 + cat.getRandom().nextInt(2);
			} else {
				goal = place(found.position());
				if (goal == null) continue;
				act = Act.CARRY;
			}
			item = found;
			return true;
		}
		return false;
	}

	private Path pathTo(ItemEntity found) {
		Path path = cat.getNavigation().createPath(found.blockPosition(), 0);
		return path != null && path.canReach() ? path : null;
	}

	/** A reachable place to set an item down, 5 to 10 blocks from where it lies. */
	private BlockPos place(Vec3 from) {
		for (int i = 0; i < 10; i++) {
			Vec3 random = LandRandomPos.getPos(cat, 10, 4);
			if (random == null) continue;
			BlockPos feet = new BlockPos(random);
			Vec3 middle = Vec3.atBottomCenterOf(feet);
			double distance = Math.hypot(middle.x - from.x, middle.z - from.z);
			if (distance < CARRY_LEAST || distance > CARRY_MOST || !within(middle) || !ItemSpots.restingPlace(cat.level, feet)) continue;
			Path path = cat.getNavigation().createPath(feet, 0);
			if (path != null && path.canReach()) return feet;
		}
		return null;
	}

	// ------------------------------------------------------------------ the two pushes

	private static Vec3 pushed(double x, double z) {
		return new Vec3(x * 0.3, 0.2, z * 0.3);
	}

	private boolean lands(ItemEntity found, Vec3 push) {
		Vec3 landing = ItemSpots.landing(cat.level, found.position(), push);
		return landing != null && (!ModList.get().isLoaded("cozys_improved_cats") || !CozyCats.atHome(cat) || CozyCats.inHome(cat, landing));
	}

	private Vec3 ledgePush(ItemEntity found) {
		for (Direction side : Direction.Plane.HORIZONTAL) {
			if (!ItemSpots.ledge(cat.level, found.blockPosition(), side)) continue;
			Vec3 push = pushed(side.getStepX(), side.getStepZ());
			if (lands(found, push)) return push;
		}
		return null;
	}

	/** Off a ledge, or else away from the cat. */
	private Vec3 push(ItemEntity found) {
		Vec3 ledge = ledgePush(found);
		if (ledge != null) return ledge;
		double away = Math.atan2(found.getZ() - cat.getZ(), found.getX() - cat.getX());
		for (int i = 0; i < 4; i++) {
			double angle = away + (cat.getRandom().nextDouble() - 0.5) * (Math.PI / 2 + i * Math.PI / 3);
			Vec3 push = pushed(Math.cos(angle), Math.sin(angle));
			if (lands(found, push)) return push;
		}
		return null;
	}

	// ------------------------------------------------------------------ playing

	@Override
	public boolean canContinueToUse() {
		return item != null && item.isAlive() && item.level == cat.level && ticks < LONGEST && free()
				&& (held || !item.hasPickUpDelay()) && item.getOwner() == null && cat.distanceToSqr(item) < 16 * 16;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		running = true;
		ticks = 0;
		rest = 0;
		swungFrom = item.getY();
		cat.getNavigation().stop();
		claim();
		walkToItem();
	}

	private void claim() {
		CLAIMS.put(item, new Claim(cat.getId(), cat.level.getGameTime() + 40));
	}

	private void walkToItem() {
		cat.getNavigation().moveTo(cat.getNavigation().createPath(item.blockPosition(), 0), 1.0);
	}

	private boolean atItem() {
		return Math.abs(item.getY() - cat.getY()) < 1 && Math.hypot(item.getX() - cat.getX(), item.getZ() - cat.getZ()) < REACH;
	}

	@Override
	public void tick() {
		if (ticks >= LONGEST) return; // over, until the selector looks
		ticks++;
		if (ticks % 20 == 1) claim();
		heldTick = cat.level.getGameTime();
		if (held) {
			boolean there = cat.distanceToSqr(Vec3.atBottomCenterOf(goal)) < 1;
			if (!there && cat.getNavigation().isDone()) {
				Path path = cat.getNavigation().createPath(goal, 0);
				there = path == null || !path.canReach() || !cat.getNavigation().moveTo(path, 0.9);
			}
			if (there) {
				// its own place, not the cat's mouth: that may be over an edge
				BlockPos feet = cat.blockPosition();
				putDown(feet.equals(goal) || ItemSpots.restingPlace(cat.level, feet) ? mouth() : cat.position());
				finish();
			}
			return;
		}
		cat.getLookControl().setLookAt(item, 30, 30);
		if (rest > 0) {
			rest--;
			return;
		}
		if (!atItem()) {
			if (cat.getNavigation().isDone() || ticks % 20 == 0) walkToItem();
			return;
		}
		if (act == Act.CARRY) {
			cat.getNavigation().stop();
			held = true;
			before = cat.position();
			CARRYING.add(this);
			return;
		}
		if (!item.isOnGround()) return;
		Vec3 push = item.getY() < swungFrom - 0.9 || swings <= 0 ? null : push(item);
		if (push == null) {
			finish();
			return;
		}
		swings--;
		rest = 12;
		item.setDeltaMovement(push);
		item.hasImpulse = true;
		cat.getNavigation().stop();
		cat.playSound(SoundEvents.WOOL_HIT, 0.4F, 1.4F);
	}

	/** Ends the play: the selector stops the goal at its next look. */
	private void finish() {
		ticks = LONGEST;
	}

	@Override
	public void stop() {
		if (held && item != null && item.isAlive()) putDown(cat.position());
		letGo();
		cat.getNavigation().stop();
		pause(cat.level.getGameTime());
	}

	private void letGo() {
		if (item != null) CLAIMS.remove(item);
		CARRYING.remove(this);
		held = false;
		running = false;
		item = null;
		goal = null;
		readyUntil = 0;
	}

	private void putDown(Vec3 where) {
		Vec3 place = ItemSpots.safest(cat.level, where);
		item.setPos(place.x, place.y + 0.05, place.z);
		item.setDeltaMovement(Vec3.ZERO);
		item.hasImpulse = true;
		held = false;
		CARRYING.remove(this);
	}

	// ------------------------------------------------------------------ the item in the mouth

	/**
	 * Forge bus. At the end of a level's tick, behind the item's own: what is set here is what clients get. The upward
	 * speed is what gravity takes back on the next tick, so no flag has to be undone if the server stops here.
	 */
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.level.isClientSide || CARRYING.isEmpty()) return;
		for (CatItemPlayGoal play : List.copyOf(CARRYING)) {
			if (play.cat.level == event.level) play.hold();
		}
	}

	private void hold() {
		// unloaded, changed dimension or stopped thinking: the goal is not asked any more
		if (item == null || !item.isAlive() || cat.isRemoved() || item.level != cat.level || cat.level.getGameTime() - heldTick > 4) {
			if (item != null && item.isAlive()) item.setDeltaMovement(Vec3.ZERO);
			letGo();
			return;
		}
		Vec3 step = cat.position().subtract(before);
		before = cat.position();
		if (step.lengthSqr() > 1) step = Vec3.ZERO;
		// clients show a walking cat about two ticks behind its place, and an item at once
		Vec3 place = mouth().subtract(step.x * 2, step.y * 2, step.z * 2);
		item.setPos(place.x, place.y, place.z);
		item.setDeltaMovement(step.x, 0.04, step.z);
		item.fallDistance = 0;
		item.hasImpulse = true;
	}

	private Vec3 mouth() {
		float scale = cat.getScale();
		float yaw = cat.yBodyRot * Mth.DEG_TO_RAD;
		Vec3 mouth = cat.position().add(-Mth.sin(yaw) * 0.55 * scale, 0.3 * scale, Mth.cos(yaw) * 0.55 * scale);
		return cat.level.noCollision(item, item.getBoundingBox().move(mouth.subtract(item.position())).deflate(0.01)) ? mouth
				: cat.position().add(0, 0.3 * scale, 0);
	}
}
