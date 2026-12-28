// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativecommon.effect.SteadyRules;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Moving in deep snow (plan_cold_sweat.md 6.1 and 6.2; rows {@code blockrunner #26}, {@code #28}): where a living
 * entity is held up in a pile ({@link #support}), its walk value there ({@link #walk}), climbing and the horizontal
 * lock under stand height ({@link #motion}), and the fall damage left after sinking in ({@link #fallFactor}).
 * <ul>
 *   <li><b>Without warm boots</b> (SN-2, SN-4): held at the stand height, half the pile, at most 3 blocks under its
 *       top. A fall of more than 2 blocks goes on in (falling capped at the snow fall speed) down to 3 blocks under the
 *       top, 1 block more per 64 blocks of drop, never lower than 1 block above the base (CS-109), and takes less fall
 *       damage the deeper it sinks, none from 1 block (SN-H4). Under the stand
 *       height there is no sideways movement; holding jump, walking into a side, or any mob climbs at half the
 *       warm boot rate (SN-H3).</li>
 *   <li><b>Warm boots, light and cold-adapted mobs</b> ({@link SnowLayers#standsOn}; SN-12, SN-16, SN-H5, SN-H6): held
 *       on top. Crouching sinks at the powder snow rate down to the bare stand height; letting go of crouch catches at
 *       the next world half block down; jump climbs back at the powder snow rate. Their depth is the distance under
 *       the top.</li>
 * </ul>
 * In powder snow, walkers without warm boots move sideways, climb slowly along a side and jump lower; booted and
 * cold-adapted mobs climb up through it (R13, row blockrunner #36).
 * Collision is only ever at or under the entity's feet in a column it already stands in (vanilla ignores a box it is
 * inside), and at the column's own height for a column next to it (a step or a wall).
 */
public final class SnowPileMotion {

	private SnowPileMotion() {}

	/** Fall distance over which a fall goes on into the pile (5 blocks more than before, row temperature #137). */
	static final float FALL_IN = 7.0F;
	/** Falling at least this fast (blocks per tick) counts as falling in. */
	static final double FALL_IN_SPEED = 0.1;
	/**
	 * Powder snow (plan_scratch_fixes_1213.md R13, row blockrunner #36): without warm boots a walker climbs only along a
	 * side, at a quarter of the ladder speed, and jumps half as high; a warm booted or cold-adapted mob climbs up through it.
	 */
	static final double POWDER_CLIMB = 0.05, POWDER_RISE = 0.2, POWDER_JUMP = 0.5;
	/** Feet under the stand height by more than this: sunk (locked sideways, climbing). */
	static final double SUNK_EPS = 0.02;

	/** Collision of the pile cell at {@code pos} for {@code e}, or null when {@code pos} is no pile cell. */
	@Nullable
	public static VoxelShape collision(BlockGetter level, BlockPos pos, LivingEntity e) {
		SnowPiles.Pile p = SnowPiles.at(level, pos);
		if (p == null) return null;
		double h = SnowPileMath.cellTop(pos.getY(), support(e, p, pos));
		if (h <= 0.0) return Shapes.empty();
		if (h >= 1.0) return Shapes.block();
		return Shapes.box(0.0, 0.0, 0.0, 1.0, h, 1.0);
	}

	/** Absolute Y {@code e} is held at in the column of {@code pos}. */
	static double support(LivingEntity e, SnowPiles.Pile p, BlockPos pos) {
		double target = target(e, p);
		if (!inColumn(e.getBoundingBox(), pos)) return target;
		return Math.min(target, e.getY());
	}

	/** Where the rules hold {@code e} in pile {@code p}, before the "never above the feet" limit. */
	static double target(LivingEntity e, SnowPiles.Pile p) {
		if (fallingIn(e)) return p.floor(e.fallDistance);
		if (SnowLayers.standsOn(e)) {
			if (e.isDescending()) return p.stand();
			PassState st = PassThrough.state(e, false);
			double level = st == null ? Double.NaN : st.snowBootLevel;
			if (!Double.isNaN(level) && level < p.top()) return Math.max(p.stand(), level);
			return p.top();
		}
		return p.stand();
	}

	/** A fall of more than {@link #FALL_IN} blocks that is still going: it goes on into the pile. */
	static boolean fallingIn(LivingEntity e) {
		return e.fallDistance > FALL_IN && e.getDeltaMovement().y < -FALL_IN_SPEED;
	}

	/** The box overlaps the column of {@code pos} sideways (touching faces do not count). */
	static boolean inColumn(AABB box, BlockPos pos) {
		double eps = 1.0E-4;
		return box.maxX - eps > pos.getX() && box.minX + eps < pos.getX() + 1
				&& box.maxZ - eps > pos.getZ() && box.minZ + eps < pos.getZ() + 1;
	}

	/** The pile under {@code e}'s feet (its feet cell, or the cell under it when standing on the pile's top). */
	@Nullable
	public static SnowPiles.Pile under(LivingEntity e) {
		Level level = e.level;
		BlockPos feet = new BlockPos(e.getX(), e.getY() + 1.0E-4, e.getZ());
		SnowPiles.Pile p = SnowPiles.at(level, feet);
		if (p != null) return p;
		return SnowPiles.at(level, feet.below());
	}

	/** Walk value for {@code e} in the pile cell at {@code pos}: by the pile's depth, or for warm boots by the distance under the top. */
	public static double walk(BlockGetter level, BlockPos pos, LivingEntity e) {
		SnowPiles.Pile p = SnowPiles.at(level, pos);
		if (p == null) return 1.0;
		if (SnowLayers.standsOn(e)) return SnowPileMath.walk(SnowPileMath.depthUnder(p.top() - e.getY()));
		return SnowPileMath.walk(p.depth());
	}

	/** Walk value for anyone at the stand height of the pile holding {@code pos} (WTHIT, items). */
	public static double walk(BlockGetter level, BlockPos pos) {
		SnowPiles.Pile p = SnowPiles.at(level, pos);
		return p == null ? 1.0 : SnowPileMath.walk(p.depth());
	}

	/**
	 * RETURN of {@code LivingEntity#handleOnClimbable} ({@code mixin/LivingClimbMixin}), the motion of the coming move:
	 * warm boots climb and catch at half blocks, a sunk entity is locked sideways and climbs. Null = unchanged.
	 */
	@Nullable
	public static Vec3 motion(LivingEntity e, Vec3 motion, boolean jumping) {
		if (PassThrough.skipsEntity(e) || !quickCheck(e)) {
			boolean falling = e instanceof Player && fallingIn(e); // a fast fall can reach the pile within this move
			PassState st = PassThrough.state(e, falling);
			if (st != null) {
				st.clearSnowBoot();
				st.snowFell = falling;
			}
			return null;
		}
		SnowPiles.Pile p = under(e);
		if (e instanceof Player) trackFall(e, p);
		boolean boots = SnowLayers.standsOn(e);
		if (boots) trackBoots(e, p);
		if (!e.isPassenger() && e.getFeetBlockState().is(Blocks.POWDER_SNOW)) {
			if (!boots && e.horizontalCollision) {
				e.resetFallDistance();
				return new Vec3(motion.x, POWDER_CLIMB, motion.z);
			}
			// a mob that turned cold-adapted inside it (a converted husk) climbs out when it has somewhere to go
			if (boots && e instanceof net.minecraft.world.entity.Mob m && (m.getTarget() != null || m.getNavigation().isInProgress())) {
				e.resetFallDistance();
				return new Vec3(motion.x, POWDER_RISE, motion.z);
			}
		}
		if (p == null || e.isPassenger()) return null;
		// a hovering mob (a bee, a parrot in flight) flies on through, slowed: nothing would stop the climb's lift
		if (e.isNoGravity() && !(e instanceof Player)) return null;
		double feet = e.getY();
		if (fallingIn(e)) return null;
		if (feet < p.stand() - SUNK_EPS) {
			// under the stand height: no sideways movement until back up (SN-H4); climbing (SN-H3). Mobs climb only with
			// [surface.passthrough.layers] snowMobClimb on (row blockrunner #38, SQ-PS15B-24): off, a sunk mob stays sunk
			// a sunk player walking counts as walking into a side: the sideways lock below zeroes the move, so
			// horizontalCollision never sets and only jump climbed (BR-100, row blockrunner #33)
			boolean climb = e instanceof Player ? jumping || e.horizontalCollision || walking(e) : mobClimbs();
			double rate = boots ? SnowPileMath.POWDER_RATE : SnowPileMath.BARE_CLIMB;
			e.resetFallDistance();
			double up = climb ? rate : Math.min(motion.y, 0.0);
			// snow placed around a player's feet (row temperature #157): no fall, so no lock; the depth slows the walk
			return fellIn(e) ? new Vec3(0.0, up, 0.0) : new Vec3(motion.x, up, motion.z);
		}
		if (boots && jumping && !e.isDescending() && feet < p.top() - SUNK_EPS) {
			// warm boots climbing back up inside the pile (SN-12, SN-13)
			e.resetFallDistance();
			return new Vec3(motion.x, SnowPileMath.POWDER_RATE, motion.z);
		}
		return null;
	}

	/** Remembers that {@code e} fell into this pile, until its feet are back at the stand height or out of the snow. */
	private static void trackFall(LivingEntity e, @Nullable SnowPiles.Pile p) {
		if (fallingIn(e)) {
			PassThrough.state(e, true).snowFell = true;
			return;
		}
		PassState st = PassThrough.state(e, false);
		if (st != null && st.snowFell && (p == null ? e.isOnGround() : e.getY() >= p.stand() - SUNK_EPS)) st.snowFell = false;
	}

	/** Sunk by a fall (mobs always count): locked sideways. A player the pile grew around is not, nor a steady holder. */
	private static boolean fellIn(LivingEntity e) {
		if (SteadyRules.isSteady(e)) return false;
		if (!(e instanceof Player)) return true;
		PassState st = PassThrough.state(e, false);
		return st != null && st.snowFell;
	}

	/** Walking input (forward or strafe) this tick: the client's keys, or a bot's set input. */
	private static boolean walking(LivingEntity e) {
		return e.zza != 0.0F || e.xxa != 0.0F;
	}

	/** {@code snowMobClimb}: a sunk mob climbs back up to the stand height (on by default). */
	private static boolean mobClimbs() {
		return !AtmosphereConfig.SPEC.isLoaded() || AtmosphereConfig.SURFACE.passthrough.snowMobClimb.get();
	}

	/** Feet or the block under them is snow or powder snow; anything else skips the pile work. */
	static boolean quickCheck(LivingEntity e) {
		PassValues values = PassValues.of(e.level.isClientSide);
		if (!values.enabled || !values.snowWalkThrough) return false;
		BlockState s = e.getFeetBlockState();
		if (SnowPiles.isCell(s) || s.is(Blocks.POWDER_SNOW)) return true;
		BlockState below = e.level.getBlockState(new BlockPos(e.getX(), e.getY() - 0.01, e.getZ()));
		return SnowPiles.isCell(below) || below.is(Blocks.POWDER_SNOW);
	}

	/**
	 * Warm boots: letting go of crouch catches at the next world half block down (never under the bare stand height);
	 * climbing above the caught level or reaching the top forgets it.
	 */
	static void trackBoots(LivingEntity e, @Nullable SnowPiles.Pile p) {
		PassState st = PassThrough.state(e, true);
		boolean desc = e.isDescending();
		double feet = e.getY();
		if (st.snowWasDescending && !desc) {
			double step = SnowPileMath.halfStepBelow(feet);
			st.snowBootLevel = p == null ? step : Math.max(p.stand(), step);
		} else if (!desc && !Double.isNaN(st.snowBootLevel)
				&& (feet > st.snowBootLevel + 0.5 || p != null && feet >= p.top() - SUNK_EPS)) {
			st.snowBootLevel = SnowPileMath.halfStepBelow(feet);
			if (p != null && st.snowBootLevel >= p.top() - SUNK_EPS) st.snowBootLevel = Double.NaN;
		}
		st.snowWasDescending = desc;
	}

	/**
	 * Powder snow for warm boots after a crouch (SN-12): the box up to the caught half block in this cell, or null to
	 * leave the block's own collision (on top, falling, sinking).
	 */
	@Nullable
	public static VoxelShape powderSnowStep(BlockPos pos, LivingEntity e) {
		if (e.isDescending() || !SnowLayers.standsOn(e)) return null;
		PassState st = PassThrough.state(e, false);
		if (st == null || Double.isNaN(st.snowBootLevel)) return null;
		double h = st.snowBootLevel - pos.getY();
		if (h <= 0.0 || h >= 1.0 || st.snowBootLevel > e.getY() + 1.0E-6) return null;
		return Shapes.box(0.0, 0.0, 0.0, 1.0, h, 1.0);
	}

	/**
	 * HEAD of {@code LivingEntity#causeFallDamage} ({@code mixin/SnowFallDamageMixin}): the fall distance after sinking
	 * into a pile, shrunk by the depth sunk under its top (SN-H4).
	 */
	public static float fallDistance(LivingEntity e, float distance) {
		if (distance <= 0.0F || !quickCheck(e)) return distance;
		SnowPiles.Pile p = under(e);
		if (p == null) return distance;
		return (float) (distance * SnowPileMath.fallFactor(p.top() - e.getY()));
	}

	/** Jumps out of powder snow without warm boots are half as high, as on honey (R13); a steady holder's are not. */
	public static float powderJump(LivingEntity e, float power) {
		return e.getFeetBlockState().is(Blocks.POWDER_SNOW) && !SnowLayers.standsOn(e) && !SteadyRules.isSteady(e)
				? (float) (power * POWDER_JUMP) : power;
	}

	/** Eyes inside a pile cell, under its snow (client camera; SN-H2). */
	public static boolean eyesCovered(BlockGetter level, BlockPos cell, double eyeY) {
		BlockState s = level.getBlockState(cell);
		if (!SnowPiles.isCell(s)) return false;
		return eyeY < cell.getY() + s.getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS)
				/ (double) SnowPileMath.LAYERS_PER_BLOCK;
	}
}
