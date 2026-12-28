package com.SaintAlfonzo.creativeworldgen.mixin.wiseoak;

import com.SaintAlfonzo.creativeworldgen.CWGConfig;
import com.SaintAlfonzo.creativeworldgen.wiseoak.WiseOakGifts;
import com.SaintAlfonzo.creativeworldgen.wiseoak.WiseOakTrustAccess;
import net.mehvahdjukaar.mysticaloaktree.block.Relationship;
import net.mehvahdjukaar.mysticaloaktree.block.WiseOakBlock;
import net.mehvahdjukaar.mysticaloaktree.block.WiseOakTile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.UUID;

/**
 * The Wise Oak's sleep and anger loop (feature_writeup/wise_oak.md 4.1): awake by day, asleep by night or storm, with
 * timed tired sleep, timed anger and a timed sleep after the anger. Stock it sleeps by day and calms on a dice roll.
 * Timers are absolute game times (0 = none), so /time and beds do not move them.
 *
 * <p>The stock ticker reaches the {@code getGameTime} call only on the server and only while no blow is running, so
 * the 23-tick timer check hooks there. {@code randomTick} keeps the stock cadence behind that same gate. Trust, the
 * blow, dialogue, enchant power, loot and lightning growth stay the mod's own code.
 *
 * <p>Blow reach grows with hits (ruling DF5, plan_serious_fixes.md): each hit adds 0.25x to the stock 11-block reach (1.0x for an
 * untouched tree, cap 2.5x after 6 hits), each time the tree goes to sleep the bonus drops 0.25x (floor 1.0x). A hit
 * during a blow restarts its 34 ticks (stock). The hit count is saved with the tile and reaches the client through the
 * tile's update tag, since the push runs on the client for real players.
 */
@Mixin(value = WiseOakTile.class, remap = false)
public abstract class WiseOakTileMixin implements WiseOakTrustAccess {

	@Unique private static final String creativeworldgen$SLEEP_UNTIL = "creativeworldgen_sleep_until";
	@Unique private static final String creativeworldgen$ANGRY_UNTIL = "creativeworldgen_angry_until";
	@Unique private static final long creativeworldgen$TIMER_INTERVAL = 23L;
	@Unique private static final int creativeworldgen$BLINK_TICKS = 5;
	@Unique private static final String creativeworldgen$BLOW_HITS = "creativeworldgen_blow_hits";
	@Unique private static final int creativeworldgen$MAX_BLOW_HITS = 6;
	@Unique private static final double creativeworldgen$REACH_PER_HIT = 0.25D;
	/** The tile whose static {@code tick} is running on this thread, for the static line-of-sight check. */
	@Unique private static final ThreadLocal<WiseOakTileMixin> creativeworldgen$TICKING = new ThreadLocal<>();

	@Unique private long creativeworldgen$sleepUntil;
	@Unique private long creativeworldgen$angryUntil;
	@Unique private int creativeworldgen$blowHits;

	@Shadow @Final private Map<UUID, Relationship> playerRelationship;

	@Shadow
	private Relationship getRelationship(Player player) {
		throw new AssertionError();
	}

	@Shadow
	private boolean isTiredOfYou(BlockState state, ServerLevel level) {
		throw new AssertionError();
	}

	@Shadow
	private void goToSleep(Level level, BlockPos pos, BlockState state) {
		throw new AssertionError();
	}

	@Shadow
	private void wakeUp(Level level, BlockPos pos, BlockState state) {
		throw new AssertionError();
	}

	/** Replaces the stock day-sleep loop. Blinking and the tired roll behave as in the stock method. */
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeworldgen$randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
											 CallbackInfo ci) {
		ci.cancel();
		WiseOakBlock.State current = state.getValue(WiseOakBlock.STATE);
		boolean night = level.isNight();
		long now = level.getGameTime();
		if (current.canSleep() && (night || isTiredOfYou(state, level))) {
			goToSleep(level, pos, state);
			creativeworldgen$sleepUntil = night ? 0L : now + creativeworldgen$ticks(CWGConfig.WISE_OAK.sleepDurationSeconds.get());
			creativeworldgen$markChanged();
			return;
		}
		if (current == WiseOakBlock.State.SLEEPING && !night && now >= creativeworldgen$sleepUntil) {
			wakeUp(level, pos, state);
			return;
		}
		if (current.canBlink() && random.nextFloat() < 1.0F) {
			level.scheduleTick(pos, state.getBlock(), creativeworldgen$BLINK_TICKS);
			level.setBlock(pos, state.setValue(WiseOakBlock.STATE, WiseOakBlock.State.getBlinking(current)), 3);
		}
	}

	/** Ends anger and timed sleeps. Cancels the rest of the tick after a change, so randomTick never sees a stale state. */
	@Inject(method = "tick", cancellable = true, remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_46467_()J", remap = false))
	private static void creativeworldgen$timerGate(Level level, BlockPos pos, BlockState state, WiseOakTile tile, CallbackInfo ci) {
		if (level.getGameTime() % creativeworldgen$TIMER_INTERVAL == 0L
				&& ((WiseOakTileMixin) (Object) tile).creativeworldgen$endTimers(level, pos, state)) {
			ci.cancel();
		}
	}

	/** Remembers the ticking tile for {@link #creativeworldgen$sightReach}; isInLineOfSight is only called from tick. */
	@Inject(method = "tick", at = @At("HEAD"), remap = false)
	private static void creativeworldgen$tickHead(Level level, BlockPos pos, BlockState state, WiseOakTile tile, CallbackInfo ci) {
		creativeworldgen$TICKING.set((WiseOakTileMixin) (Object) tile);
	}

	/** Squared reach of the line-of-sight check (stock 121 = 11 blocks). */
	@ModifyConstant(method = "isInLineOfSight", constant = @Constant(doubleValue = 121.0D), remap = false)
	private static double creativeworldgen$sightReach(double stock) {
		WiseOakTileMixin tile = creativeworldgen$TICKING.get();
		return tile == null ? stock : stock * tile.creativeworldgen$reachSquared();
	}

	/** Squared reach of the push and its falloff (stock 121 = 11 blocks). */
	@ModifyConstant(method = "blowPlayer", constant = @Constant(doubleValue = 121.0D), remap = false)
	private double creativeworldgen$pushReach(double stock) {
		return stock * creativeworldgen$reachSquared();
	}

	@Unique
	private double creativeworldgen$reachSquared() {
		double m = 1.0D + creativeworldgen$REACH_PER_HIT * creativeworldgen$blowHits;
		return m * m;
	}

	/** Each hit adds one step of reach before the stock blow starts. Runs on both sides like the stock attack; the server's tag wins. */
	@Inject(method = "onAttack", at = @At("HEAD"), remap = false)
	private void creativeworldgen$countHit(BlockState state, Level level, BlockPos pos, Player player, CallbackInfo ci) {
		if (creativeworldgen$blowHits >= creativeworldgen$MAX_BLOW_HITS) return;
		creativeworldgen$blowHits++;
		if (!level.isClientSide) {
			creativeworldgen$markChanged();
			// a hit during a blow keeps the same block state, so no block change would carry the new count
			level.sendBlockUpdated(pos, state, state, 3);
		}
	}

	/** Each sleep takes one step of reach off. */
	@Inject(method = "goToSleep", at = @At("HEAD"), remap = false)
	private void creativeworldgen$sleepRest(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
		if (level.isClientSide || creativeworldgen$blowHits <= 0) return;
		creativeworldgen$blowHits--;
		creativeworldgen$markChanged();
	}

	@Unique
	private boolean creativeworldgen$endTimers(Level level, BlockPos pos, BlockState state) {
		long now = level.getGameTime();
		WiseOakBlock.State current = state.getValue(WiseOakBlock.STATE);
		if (current.isAngry()) {
			if (now < creativeworldgen$angryUntil) return false;
			goToSleep(level, pos, state);
			creativeworldgen$angryUntil = 0L;
			creativeworldgen$sleepUntil = now + creativeworldgen$ticks(CWGConfig.WISE_OAK.angrySleepDurationSeconds.get());
			creativeworldgen$markChanged();
			return true;
		}
		if (current == WiseOakBlock.State.SLEEPING && creativeworldgen$sleepUntil != 0L
				&& now >= creativeworldgen$sleepUntil && !level.isNight()) {
			wakeUp(level, pos, state);
			return true;
		}
		return false;
	}

	/** Every wake path goes through wakeUp, which also resets the talk counter. */
	@Inject(method = "wakeUp", at = @At("HEAD"), remap = false)
	private void creativeworldgen$clearTimers(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
		creativeworldgen$sleepUntil = 0L;
		creativeworldgen$angryUntil = 0L;
		creativeworldgen$markChanged();
	}

	/** Right-click on a sleeper: the stock wake ends in NONE, this ends it in ANGRY. Runs on both sides like the stock click. */
	@Inject(method = "onInteract", remap = false,
			at = @At(value = "INVOKE", shift = At.Shift.AFTER, remap = false, target = "Lnet/mehvahdjukaar/mysticaloaktree/block/WiseOakTile;wakeUp(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
	private void creativeworldgen$wokenAngry(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
											 CallbackInfoReturnable<InteractionResult> cir) {
		level.setBlockAndUpdate(pos, state.setValue(WiseOakBlock.STATE, WiseOakBlock.State.ANGRY));
		if (!level.isClientSide) creativeworldgen$startAnger(level);
	}

	/** A talk that happened returns CONSUME on the server; angry trees and a talk on cooldown return PASS. canSleep = awake and not blowing. */
	@Inject(method = "onInteract", at = @At("RETURN"), remap = false)
	private void creativeworldgen$gift(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
									   CallbackInfoReturnable<InteractionResult> cir) {
		if (level.isClientSide || cir.getReturnValue() == InteractionResult.PASS) return;
		if (!state.getValue(WiseOakBlock.STATE).canSleep()) return;
		WiseOakGifts.roll(level, pos, state.getValue(HorizontalDirectionalBlock.FACING), getRelationship(player).getTrust());
	}

	/** The end of a blow is stock ANGRY; only the timer is new. */
	@Inject(method = "stopBlowing", at = @At("TAIL"), remap = false)
	private void creativeworldgen$blowEnded(Level level, BlockPos pos, BlockState state, WiseOakTile tile, CallbackInfo ci) {
		if (!level.isClientSide) creativeworldgen$startAnger(level);
	}

	@Unique
	private void creativeworldgen$startAnger(Level level) {
		creativeworldgen$angryUntil = level.getGameTime() + creativeworldgen$ticks(CWGConfig.WISE_OAK.angerDurationSeconds.get());
		creativeworldgen$markChanged();
	}

	@Unique
	private static long creativeworldgen$ticks(int seconds) {
		return seconds * 20L;
	}

	@Unique
	private void creativeworldgen$markChanged() {
		((BlockEntity) (Object) this).setChanged();
	}

	@Override
	public int creativeworldgen$getTrust(UUID player) {
		Relationship relationship = playerRelationship.get(player);
		return relationship == null ? 0 : relationship.getTrust();
	}

	@Override
	public void creativeworldgen$setTrust(UUID player, int trust) {
		playerRelationship.put(player, new Relationship(trust));
	}

	@Inject(method = "m_183515_", at = @At("TAIL"), remap = false)
	private void creativeworldgen$saveTimers(CompoundTag tag, CallbackInfo ci) {
		if (creativeworldgen$sleepUntil != 0L) tag.putLong(creativeworldgen$SLEEP_UNTIL, creativeworldgen$sleepUntil);
		if (creativeworldgen$angryUntil != 0L) tag.putLong(creativeworldgen$ANGRY_UNTIL, creativeworldgen$angryUntil);
		if (creativeworldgen$blowHits != 0) tag.putInt(creativeworldgen$BLOW_HITS, creativeworldgen$blowHits);
	}

	@Inject(method = "m_142466_", at = @At("TAIL"), remap = false)
	private void creativeworldgen$loadTimers(CompoundTag tag, CallbackInfo ci) {
		creativeworldgen$sleepUntil = tag.getLong(creativeworldgen$SLEEP_UNTIL);
		creativeworldgen$angryUntil = tag.getLong(creativeworldgen$ANGRY_UNTIL);
		creativeworldgen$blowHits = Math.max(0, Math.min(creativeworldgen$MAX_BLOW_HITS, tag.getInt(creativeworldgen$BLOW_HITS)));
	}
}
