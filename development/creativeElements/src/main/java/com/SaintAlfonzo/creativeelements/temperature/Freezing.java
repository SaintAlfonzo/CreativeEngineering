// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import com.SaintAlfonzo.creativecalendar.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeelements.ElementsConfig;
import com.SaintAlfonzo.creativeelements.melting.Melting;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The pack's water freezing (plan_cold_sweat.md 2.12, row temperature #17); the rules are {@link FreezeRules}, the
 * numbers {@code [temperature.freezing]}. Cold Sweat's own freezing and ice drops stay off (config/coldsweat/world.toml).
 *
 * <ul>
 *   <li>Covered water (a water source below the top block of its column, where that top block is not a fluid: below
 *       surface ice, a roof or leaves; never below open water) freezes where the steady temperature
 *       ({@link WorldTemperature#steady}, with heat sources) is at freezeAt or colder, block light under maxLight and no
 *       magma in [melting] fireRange. Not in ocean biomes (rivers yes).</li>
 *   <li>Ice spreads it: on an ice block's random tick (ice already random ticks for vanilla), one random face of six is
 *       looked at; covered water there (not above) freezes by freezeChance. So surface ice grows down, and a frozen
 *       block under a roof spreads sideways.</li>
 *   <li>Covered water with no ice beside it: one column per chunk every seedOneIn ticks (mixin
 *       {@code WaterFreezeChunkMixin} on ServerLevel.tickChunk), the first fluid within seedDepth below the top block.</li>
 *   <li>Thaw: covered ice (below its column's top) with water on the looked-at face, at the thaw edge or warmer, only
 *       where the coldest season could freeze. Surface ice stays Serene Seasons' (season melt) and the melting system's
 *       (sources).</li>
 *   <li>Frozen ocean warm patches (temperature modifier {@code frozen}, 0.2): vanilla's freeze roll goes through only
 *       oceanPatchChance of the time (mixin {@code FrozenOceanPatchMixin} on Biome.shouldFreeze), so the open water
 *       between icebergs closes slowly instead of staying open or freezing at the sheet's rate.</li>
 * </ul>
 * Cost: no scans. An ice random tick pays one float roll, and past it (25%) one neighbor read; the temperature is
 * worked out only for covered water in a place that could freeze. The chunk look is one roll per chunk per tick and,
 * one tick in seedOneIn, a climate check and at most seedDepth block reads in that chunk.
 */
public final class Freezing {

	private Freezing() {}

	private static final Direction[] DIRS = Direction.values();

	public static FreezeParams params() {
		return ElementsConfig.TEMPERATURE.freezing.params();
	}

	private static boolean on(FreezeParams f) {
		return f.enabled && WorldTemperature.enabled();
	}

	// ── ice random tick ─────────────────────────────────────────────────

	/** BlockStateBase.randomTick of ice (mixin WaterFreezeBlockStateMixin); true when the ice thawed (skip its own tick). */
	public static boolean onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getBlock() != Blocks.ICE) return false;
		FreezeParams f = params();
		if (!on(f)) return false;
		float r = random.nextFloat();
		if (r >= Math.max(f.freezeChance, f.thawChance)) return false;
		if (level.dimensionType().ultraWarm()) return false;
		Direction d = DIRS[random.nextInt(DIRS.length)];
		BlockPos n = pos.relative(d);
		if (!level.isLoaded(n) || !waterSource(level.getBlockState(n))) return false;
		if (level.getBiome(n).is(BiomeTags.IS_OCEAN) || !couldFreeze(level, n, f)) return false;
		if (d != Direction.UP && r < f.freezeChance && covered(level, n) && freezable(level, n, f)) {
			level.setBlockAndUpdate(n, Blocks.ICE.defaultBlockState());
			return false;
		}
		if (r < f.thawChance && belowTop(level, pos) && thawable(level, n, f)) {
			level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
			return true;
		}
		return false;
	}

	// ── chunk look ──────────────────────────────────────────────────────

	/** ServerLevel.tickChunk (mixin WaterFreezeChunkMixin): covered water with no ice beside it. */
	public static void chunkTick(ServerLevel level, LevelChunk chunk) {
		FreezeParams f = params();
		if (f.seedOneIn <= 0 || !on(f)) return;
		RandomSource rnd = level.random;
		if (rnd.nextInt(f.seedOneIn) != 0) return;
		if (level.dimensionType().ultraWarm() || level.dimension() == Level.END) return;
		int x = chunk.getPos().getMinBlockX() + rnd.nextInt(16), z = chunk.getPos().getMinBlockZ() + rnd.nextInt(16);
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
		int bottom = Math.max(level.getMinBuildHeight(), top - f.seedDepth);
		if (top <= bottom) return;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(x, top, z);
		if (chunk.getBlockState(m).getBlock() instanceof LiquidBlock) return; // open water: vanilla's
		if (level.getBiome(m).is(BiomeTags.IS_OCEAN) || !couldFreeze(level, m, f)) return;
		for (int y = top - 1; y >= bottom; y--) {
			m.setY(y);
			BlockState s = chunk.getBlockState(m);
			if (s.getFluidState().isEmpty()) continue;
			if (!waterSource(s) || rnd.nextFloat() >= f.freezeChance) return;
			if (!level.getBiome(m).is(BiomeTags.IS_OCEAN) && freezable(level, m, f))
				level.setBlockAndUpdate(m.immutable(), Blocks.ICE.defaultBlockState());
			return;
		}
	}

	// ── frozen ocean patches ────────────────────────────────────────────

	/**
	 * Biome.shouldFreeze said yes (mixin FrozenOceanPatchMixin): false when {@code pos} is in a frozen ocean's warm patch
	 * and this roll does not go through.
	 */
	public static boolean holdPatch(Biome biome, LevelReader reader, BlockPos pos) {
		if (!(reader instanceof ServerLevel level)) return false; // world generation keeps vanilla
		FreezeParams f = params();
		if (!on(f) || f.oceanPatchChance >= 1) return false;
		Biome.ClimateSettings cs = biome.getModifiedClimateSettings();
		if (cs.temperatureModifier() != Biome.TemperatureModifier.FROZEN) return false;
		// the modifier answers 0.2 inside a patch and the given value outside
		if (Biome.TemperatureModifier.FROZEN.modifyTemperature(pos, -1F) == -1F) return false;
		return !FreezeRules.patchFreezes(level.random.nextDouble(), f);
	}

	// ── checks ──────────────────────────────────────────────────────────

	static boolean waterSource(BlockState s) {
		return s.is(Blocks.WATER) && s.getFluidState().isSource();
	}

	/** Below its column's top block (MOTION_BLOCKING heightmap). */
	static boolean belowTop(LevelReader level, BlockPos pos) {
		return pos.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 1;
	}

	/** Below its column's top block, and that top block is not open water: below ice, a roof or leaves. */
	static boolean covered(LevelReader level, BlockPos pos) {
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 1;
		if (pos.getY() >= top) return false;
		return !(level.getBlockState(new BlockPos(pos.getX(), top, pos.getZ())).getBlock() instanceof LiquidBlock);
	}

	/** The coldest season here (climate and height) could freeze water. */
	static boolean couldFreeze(Level level, BlockPos pos, FreezeParams f) {
		if (level.dimension() == Level.NETHER || level.dimension() == Level.END) return false;
		TempParams p = WorldTemperature.params();
		Climate c = WorldTemperature.climate(SeasonTypes.resolve(level, level.getBiome(pos), pos));
		return FreezeRules.couldFreeze(TempCurves.minBase(c, p), TempCurves.heightOffset(c.row(), pos.getY(), p), f);
	}

	/** Water at {@code pos} freezes now: dark enough, no magma near, steady temperature with sources at freezeAt or colder. */
	static boolean freezable(ServerLevel level, BlockPos pos, FreezeParams f) {
		if (level.getBrightness(LightLayer.BLOCK, pos) >= f.maxLight) return false;
		if (Melting.magmaBlocksFreezing(level, pos)) return false;
		double t = WorldTemperature.steady(level, pos);
		if (!FreezeRules.freezes(t, f)) return false; // cold sources never start freezing on their own
		if (f.sources) t = BlockHeat.withSources(level, pos, t, true);
		return FreezeRules.freezes(t, f);
	}

	/** Ice beside the water at {@code water} thaws now: steady temperature with sources at the thaw edge or warmer. */
	static boolean thawable(ServerLevel level, BlockPos water, FreezeParams f) {
		double t = WorldTemperature.steady(level, water);
		if (FreezeRules.thaws(t, f)) return true;
		return f.sources && FreezeRules.thaws(BlockHeat.withSources(level, water, t, true), f);
	}
}
