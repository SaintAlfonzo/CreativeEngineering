// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativeatmosphere.compat.SnowRealMagic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Landing on standing icicles and ice crystals (rows temperature #138, #139): an icicle always hurts like pointed
 * dripstone and loses 1 to 4 segments from its tip down, by how fast the fall was; an ice crystal hurts half as much and
 * breaks. Buried in snow layers ({@link SnowRealMagic} holds them) they hurt only while at least half of the top piece
 * stands above the feet.
 */
public final class IceLandings {

	private IceLandings() {}

	private static final ResourceLocation ICICLE = new ResourceLocation("immersive_weathering", "icicle"),
			THIN_ICICLE = new ResourceLocation("frostbittenbackport", "icicle"), CRYSTAL = new ResourceLocation("frostbittenbackport", "ice_crystal");
	/** Heights of the top piece: the icicle's tip and the crystal. */
	private static final double TIP = 11 / 16.0, CRYSTAL_TOP = 7 / 16.0;
	/** Shortest fall that counts as landing, and the fall an icicle treats it as at least (its damage starts at 1.5). */
	private static final float LANDING = 0.5f, AT_LEAST = 1.5f;

	private static boolean is(BlockState s, ResourceLocation id) {
		return id.equals(ForgeRegistries.BLOCKS.getKey(s.getBlock()));
	}

	/** Either icicle, pointing up. */
	public static boolean standingIcicle(BlockState s) {
		return (is(s, ICICLE) || is(s, THIN_ICICLE)) && s.hasProperty(BlockStateProperties.VERTICAL_DIRECTION)
				&& s.getValue(BlockStateProperties.VERTICAL_DIRECTION) == Direction.UP;
	}

	private static boolean tip(BlockState s) {
		return standingIcicle(s) && s.getValue(BlockStateProperties.DRIPSTONE_THICKNESS) == DripstoneThickness.TIP;
	}

	private static boolean standingCrystal(BlockState s) {
		return is(s, CRYSTAL) && s.hasProperty(BlockStateProperties.FACING) && s.getValue(BlockStateProperties.FACING) == Direction.UP;
	}

	/** What snow layers may fill: a standing icicle or crystal, not one that hangs. Null = not one of these blocks. */
	@org.jetbrains.annotations.Nullable
	public static Boolean takesSnow(BlockState s) {
		if (is(s, ICICLE) || is(s, THIN_ICICLE)) return standingIcicle(s);
		if (is(s, CRYSTAL)) return standingCrystal(s);
		return null;
	}

	/** The icicle's own block, also where snow layers hold it. */
	public static BlockState raw(BlockGetter level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		if (!(s.getBlock() instanceof SnowLayerBlock)) return s;
		BlockState held = SnowRealMagic.held(level, pos, s);
		return held != null && standingIcicle(held) ? held : s;
	}

	/** Ticks in which the drop onto the rest of a broken icicle belongs to the landing that broke it. */
	private static final int CHAIN = 40;
	/** Server side: {game time, segments broken} of a creature's last landing. */
	private static final java.util.Map<Entity, long[]> LAST = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

	/**
	 * The creature only dropped onto what its last landing left of the icicle. Without this every break was a new
	 * landing and a column broke to its foot (SQ-ATM-25, r1216g).
	 */
	private static boolean chained(Entity e, float distance) {
		long[] last = e.level.isClientSide ? null : LAST.remove(e);
		return last != null && e.level.getGameTime() - last[0] <= CHAIN && distance <= last[1] + LANDING;
	}

	/** Fall distance an icicle's tip counts with: every landing hurts, but for the drop onto the rest of it. */
	public static float distance(BlockState state, Entity entity, float distance) {
		if (tip(state) && distance >= LANDING && chained(entity, distance)) return 0;
		return tip(state) && distance >= LANDING ? Math.max(distance, AT_LEAST) : distance;
	}

	/** Segments a landing breaks: 1 under 3 blocks of fall, 2 under 8, 3 under 15, then 4. */
	public static int breaks(float distance) {
		return distance < 3 ? 1 : distance < 8 ? 2 : distance < 15 ? 3 : 4;
	}

	/** After an icicle's own fall damage: its top segments break. */
	public static void landed(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
		if (level.isClientSide || !(entity instanceof LivingEntity) || distance < LANDING || !tip(state)) return;
		Block block = state.getBlock();
		BlockPos p = pos;
		int n = breaks(distance), broken = 0;
		for (; broken < n; broken++, p = p.below()) {
			BlockState s = raw(level, p);
			if (s.getBlock() != block || !standingIcicle(s)) break;
			shatter(level, p);
		}
		if (broken > 0) LAST.put(entity, new long[]{level.getGameTime(), broken});
	}

	/** An ice crystal: half of pointed dripstone's fall damage, then it breaks. */
	public static void crystal(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
		if (!standingCrystal(state) || !(entity instanceof LivingEntity)) {
			entity.causeFallDamage(distance, 1.0F, DamageSource.FALL);
			return;
		}
		boolean hurt = entity.causeFallDamage(distance + 2.5F, 1.0F, DamageSource.STALAGMITE);
		if (hurt && !level.isClientSide) level.destroyBlock(pos, true);
	}

	/**
	 * HEAD of LivingEntity#causeFallDamage: a landing in snow layers that hold an icicle's tip or a crystal. True when
	 * it took the fall over.
	 */
	public static boolean inSnow(LivingEntity e, float distance, DamageSource source) {
		if (e.level.isClientSide || distance < LANDING || source != DamageSource.FALL) return false;
		for (BlockPos p : new BlockPos[]{e.blockPosition(), e.blockPosition().below()}) {
			BlockState s = e.level.getBlockState(p);
			if (!(s.getBlock() instanceof SnowLayerBlock)) continue;
			BlockState held = SnowRealMagic.held(e.level, p, s);
			if (held == null) continue;
			boolean tip = tip(held);
			if (!tip && !standingCrystal(held)) continue;
			double top = tip ? TIP : CRYSTAL_TOP;
			if (p.getY() + top - e.getY() < top / 2) return false;
			if (tip && chained(e, distance)) return true;
			float amount = (float) Math.ceil((distance - 0.5F) * (tip ? 2 : 1));
			e.hurt(DamageSource.STALAGMITE, Math.max(1, amount));
			if (tip) landed(e.level, held, p, e, distance);
			else shatter(e.level, p);
			return true;
		}
		return false;
	}

	/** Breaks the piece; snow layers around it stay. */
	private static void shatter(Level level, BlockPos p) {
		BlockState s = level.getBlockState(p);
		if (!(s.getBlock() instanceof SnowLayerBlock)) {
			level.destroyBlock(p, true);
			return;
		}
		BlockState held = SnowRealMagic.held(level, p, s);
		int layers = s.getValue(SnowLayerBlock.LAYERS);
		if (held != null) {
			Block.dropResources(held, level, p);
			level.levelEvent(2001, p, Block.getId(held));
		}
		level.setBlock(p, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers), Block.UPDATE_ALL);
	}

	/** Frostbitten Backport's icicle columns look through the snow around their lower segments. */
	public static void init() {
		try {
			Class.forName("com.SaintAlfonzo.frostbittenbackport.block.IcicleBlock").getField("reader")
					.set(null, (java.util.function.BiFunction<BlockGetter, BlockPos, BlockState>) IceLandings::raw);
		} catch (ReflectiveOperationException absent) {
			// Frostbitten Backport is not there
		}
	}
}
