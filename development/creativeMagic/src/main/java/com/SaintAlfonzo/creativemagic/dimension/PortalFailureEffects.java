// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativemagic.dimension;

import com.SaintAlfonzo.creativemagic.CreativeMagic;
import com.mojang.math.Vector3f;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * What a failed Nether portal looks like (row tnt-and-portal #43, plan_scratchpad_1214.md R52; the rule itself is
 * {@link PortalFailureHandler}): souls cry out and purple dust fills the shape the portal would have had; the flint and
 * steel that lit it loses a quarter of its durability, and a player's first failure gives {@link EnchantingAptitude}.
 * {@link #DELAY} ticks later a burst without damage comes from the lighting point: the frame becomes crying obsidian and
 * the dust turns white, flies apart and is gone within a second.
 */
@Mod.EventBusSubscriber(modid = CreativeMagic.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PortalFailureEffects {

	/** Ticks from the failure to the burst. */
	static final int DELAY = 10;
	/** Most cells that get dust; a bigger portal is sampled. */
	private static final int MAX_CELLS = 120;

	private static final Vector3f PURPLE = new Vector3f(0.58F, 0.16F, 0.86F);
	private static final Vector3f WHITE = new Vector3f(1.0F, 1.0F, 1.0F);
	private static final ParticleOptions SHAPE = new DustParticleOptions(PURPLE, 1.2F);
	/** The client draws a transition's life as {@code 8 / (0.2 to 1.0) * scale} ticks: at most 20 here. */
	private static final ParticleOptions BURST = new DustColorTransitionOptions(PURPLE, WHITE, 0.5F);

	private static final class Failure {
		final ServerLevel level;
		final BlockPos fire;
		final List<BlockPos> interior;
		final Set<BlockPos> frame;
		int age;

		Failure(ServerLevel level, BlockPos fire, Set<BlockPos> interior, Set<BlockPos> frame) {
			this.level = level;
			this.fire = fire;
			this.interior = new ArrayList<>(interior);
			this.frame = frame;
		}
	}

	/** Server thread only. */
	private static final List<Failure> ACTIVE = new ArrayList<>();

	private PortalFailureEffects() {}

	/** A frame that already failed and waits for its burst. */
	static boolean pending(ServerLevel level, BlockPos pos) {
		return ACTIVE.stream().anyMatch(f -> f.level == level && f.interior.contains(pos));
	}

	static void start(ServerLevel level, BlockPos fire, Set<BlockPos> interior, Set<BlockPos> frame) {
		ACTIVE.add(new Failure(level, fire.immutable(), interior, frame));
		level.playSound(null, fire, SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, 2.5F, 0.8F);
		Lighter by = takeLighter(level, fire);
		if (by != null) {
			wear(by);
			EnchantingAptitude.onFailedPortal(by.player());
		}
	}

	@SubscribeEvent
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (ACTIVE.isEmpty() || event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
		for (Iterator<Failure> it = ACTIVE.iterator(); it.hasNext(); ) {
			Failure f = it.next();
			if (f.level != level) continue;
			if (f.age++ < DELAY) {
				if (f.age % 2 == 1) dust(f);
				continue;
			}
			it.remove();
			burst(f);
		}
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		ACTIVE.clear();
		lighter = null;
	}

	private static int step(Failure f) {
		return Math.max(1, (f.interior.size() + MAX_CELLS - 1) / MAX_CELLS);
	}

	private static void dust(Failure f) {
		for (int i = f.age / 2 % step(f); i < f.interior.size(); i += step(f)) {
			BlockPos p = f.interior.get(i);
			f.level.sendParticles(SHAPE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, spread(f, true), 0.28, spread(f, false), 0.0);
		}
	}

	/** Flat like a portal: wide along the frame, thin across it. */
	private static double spread(Failure f, boolean x) {
		int at = x ? f.fire.getX() : f.fire.getZ();
		boolean along = f.interior.stream().anyMatch(p -> (x ? p.getX() : p.getZ()) != at);
		return along ? 0.28 : 0.05;
	}

	private static void burst(Failure f) {
		for (BlockPos p : f.frame) {
			if (f.level.getBlockState(p).is(Blocks.OBSIDIAN)) f.level.setBlock(p, Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
		}
		// soul fire breaks when the block below it changes, and the ruin keeps it
		if (f.level.isEmptyBlock(f.fire)) f.level.setBlock(f.fire, Blocks.SOUL_FIRE.defaultBlockState(), 3);
		f.level.playSound(null, f.fire, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.5F, 1.3F);
		Vec3 from = Vec3.atCenterOf(f.fire);
		RandomSource random = f.level.random;
		for (int i = 0; i < f.interior.size(); i += step(f)) {
			Vec3 at = Vec3.atCenterOf(f.interior.get(i));
			for (int n = 0; n < 4; n++) {
				Vec3 spot = at.add(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5);
				Vec3 away = spot.subtract(from).normalize();
				// count 0: the three offsets are the direction, the last number its speed
				f.level.sendParticles(BURST, spot.x, spot.y, spot.z, 0, away.x, away.y, away.z, 1.5 + random.nextDouble());
			}
		}
	}

	// ── the flint and steel ──

	private record Lighter(ServerPlayer player, InteractionHand hand, BlockPos at, long time) {
	}

	private static Lighter lighter;

	/** The fire lands while the click is still being handled, or a tick later. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onClick(PlayerInteractEvent.RightClickBlock event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getItemStack().getItem() instanceof FlintAndSteelItem)) return;
		lighter = new Lighter(player, event.getHand(), event.getPos().immutable(), player.level.getGameTime());
	}

	/** Who lit this fire by hand; null for dispensers, lava and other fire. */
	@Nullable
	private static Lighter takeLighter(ServerLevel level, BlockPos fire) {
		Lighter l = lighter;
		lighter = null;
		if (l == null || l.player().level != level || level.getGameTime() - l.time() > 2 || l.at().distManhattan(fire) > 1) return null;
		return l;
	}

	/** A quarter of its durability in all; the item itself already takes one. */
	private static void wear(Lighter l) {
		ItemStack stack = l.player().getItemInHand(l.hand());
		if (!(stack.getItem() instanceof FlintAndSteelItem)) return;
		stack.hurtAndBreak(Math.max(0, stack.getMaxDamage() / 4 - 1), l.player(), p -> p.broadcastBreakEvent(l.hand()));
	}
}
