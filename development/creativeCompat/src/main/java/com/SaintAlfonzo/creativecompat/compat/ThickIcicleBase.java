// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.lang.reflect.Method;

import com.SaintAlfonzo.creativecompat.CompatConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * The thick icicle's attached base (CS-88, row {@code temperature #87}; plan_cold_sweat.md 11.6): Immersive Weathering's
 * icicle gets the {@code attached} state (mixin {@code IwIcicleBaseStateMixin} on PointedDripstoneBlock's state
 * definition, only for that class), set on the first segment of a column by the same rule as Frostbitten Backport's
 * 26.4 icicle ({@code IcicleBlock.refreshBase}): columns of {@code [icicles] thickBaseMinLength} and longer, on
 * {@code thickBaseShare} of them (1/3), picked by the seed of the first segment. The pack blockstate
 * ({@code kubejs/assets/immersive_weathering/blockstates/icicle.json}) draws Frostbitten Backport's frosty collar around
 * the thick cross. Placement and removal hooks: {@code IwIcicleBaseMixin}. Touches only BlockStateProperties and this
 * class while blocks register.
 */
public final class ThickIcicleBase {

	private ThickIcicleBase() {}

	public static final String IW_ICICLE_CLASS = "com.ordana.immersive_weathering.blocks.IcicleBlock";
	private static final int MAX_SCAN = 16;
	private static Method registerDefaultState;

	/** The block is Immersive Weathering's icicle (exact class; pointed dripstone and others keep their states). */
	public static boolean isThick(Object block) {
		return block.getClass().getName().equals(IW_ICICLE_CLASS);
	}

	/** After the icicle's constructor: the default state is not attached (Block's any() picks true first). */
	public static void unattachedDefault(Block block) {
		BlockState def = block.defaultBlockState();
		if (!def.hasProperty(BlockStateProperties.ATTACHED)) return;
		try {
			if (registerDefaultState == null) {
				registerDefaultState = ObfuscationReflectionHelper.findMethod(Block.class, "m_49959_", BlockState.class);
			}
			registerDefaultState.invoke(block, def.setValue(BlockStateProperties.ATTACHED, false));
		} catch (Exception e) {
			HookFaults.once("ThickIcicleBase#unattachedDefault", e);
		}
	}

	public static void onPlace(BlockState state, Level level, BlockPos pos, BlockState old) {
		if (level.isClientSide || old.is(state.getBlock()) || !state.hasProperty(BlockStateProperties.ATTACHED)) return;
		refresh(level, pos, state.getBlock(), state.getValue(PointedDripstoneBlock.TIP_DIRECTION));
	}

	public static void onRemove(BlockState state, Level level, BlockPos pos, BlockState now) {
		if (level.isClientSide || now.is(state.getBlock()) || !state.hasProperty(BlockStateProperties.ATTACHED)) return;
		Direction tip = state.getValue(PointedDripstoneBlock.TIP_DIRECTION);
		BlockPos behind = pos.relative(tip.getOpposite());
		if (same(level.getBlockState(behind), state.getBlock(), tip)) refresh(level, behind, state.getBlock(), tip);
	}

	private static boolean same(BlockState s, Block block, Direction tip) {
		return s.is(block) && s.getValue(PointedDripstoneBlock.TIP_DIRECTION) == tip;
	}

	/** Sets attached on the first segment of the column through {@code pos} by the base rule. */
	static void refresh(LevelAccessor level, BlockPos pos, Block block, Direction tip) {
		BlockPos.MutableBlockPos start = pos.mutable();
		for (int i = 0; i < MAX_SCAN; i++) {
			if (!same(level.getBlockState(start.move(tip.getOpposite())), block, tip)) {
				start.move(tip);
				break;
			}
		}
		BlockState first = level.getBlockState(start);
		if (!same(first, block, tip)) return;
		int length = 1;
		BlockPos.MutableBlockPos cur = start.mutable();
		while (length < MAX_SCAN && same(level.getBlockState(cur.move(tip)), block, tip)) length++;
		boolean shown = shown(length, Mth.getSeed(start));
		if (first.getValue(BlockStateProperties.ATTACHED) != shown) {
			level.setBlock(start, first.setValue(BlockStateProperties.ATTACHED, shown), Block.UPDATE_CLIENTS);
		}
	}

	static boolean shown(int length, long startSeed) {
		boolean loaded = CompatConfig.SPEC.isLoaded();
		int min = loaded ? CompatConfig.ICICLES.thickBaseMinLength.get() : 4;
		double share = loaded ? CompatConfig.ICICLES.thickBaseShare.get() : 1.0 / 3;
		return rule(length, min, share, startSeed);
	}

	/** Same rule as Frostbitten Backport's FrostbittenRules.baseShown (no compile dependency on it). */
	public static boolean rule(int length, int minLength, double share, long startSeed) {
		return length >= Math.max(1, minLength) && unit(startSeed) < share;
	}

	/** Same as FrostbittenRules.unit: a seed to [0, 1) (SplitMix64 finalizer). */
	public static double unit(long seed) {
		long z = seed + 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z = z ^ (z >>> 31);
		return (z >>> 11) * 0x1.0p-53;
	}
}
