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
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The pack's water freezing (plan_cold_sweat.md 2.12 and 11.5, rows temperature #17, #84); the rules are
 * {@link FreezeRules}, the numbers {@code [temperature.freezing]}. Cold Sweat's own freezing and ice drops stay off
 * (config/coldsweat/world.toml).
 *
 * <ul>
 *   <li>Water sources random tick in the pack (mixin {@code WaterRandomTickMixin} on WaterFluid.Source). On its tick a
 *       water block (not a waterlogged block) freezes by freezeChance when: it is the top block of its column (sky
 *       access; MOTION_BLOCKING heightmap, so leaves and roofs cover) and the steady temperature
 *       ({@link WorldTemperature#steady}, with heat sources) is at openAt (cold) or colder; or it is covered (below a top
 *       block that is not a fluid: ice, a roof, leaves) at coveredAt (freezing) or colder. Water under deeper water never
 *       freezes. Block light under maxLight, no magma in [melting] fireRange, not in ocean biomes (rivers yes), only where
 *       the coldest season could freeze.</li>
 *   <li>Thaw: on an ice block's random tick (ice already random ticks for vanilla), by thawChance, ice touching a water
 *       source on any face thaws above its place's edge (openAt when it is its column's top block, coveredAt otherwise),
 *       only where the coldest season could freeze.</li>
 *   <li>Frozen ocean warm patches (temperature modifier {@code frozen}, 0.2): vanilla's freeze roll goes through only
 *       oceanPatchChance of the time (mixin {@code FrozenOceanPatchMixin} on Biome.shouldFreeze), so the open water
 *       between icebergs closes slowly instead of staying open or freezing at the sheet's rate.</li>
 * </ul>
 * Cost: no scans. A water random tick pays one float roll, and past it (25%) one block and one heightmap read; the
 * biome and the temperature are read only for top or covered water. Deep water stops at the heightmap read.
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

	// ── water random tick ───────────────────────────────────────────────

	/** A water source's random tick (mixin WaterRandomTickMixin): freezes it to ice when its place allows. */
	public static void onWaterTick(Level lvl, BlockPos pos, RandomSource random) {
		if (!(lvl instanceof ServerLevel level)) return;
		FreezeParams f = params();
		if (!on(f) || random.nextFloat() >= f.freezeChance) return;
		if (level.dimensionType().ultraWarm()) return;
		if (!level.getBlockState(pos).is(Blocks.WATER)) return; // waterlogged blocks keep their water
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 1;
		boolean open = pos.getY() >= top;
		if (!open && level.getBlockState(new BlockPos(pos.getX(), top, pos.getZ())).getBlock() instanceof LiquidBlock) return;
		if (level.getBiome(pos).is(BiomeTags.IS_OCEAN) || !couldFreeze(level, pos, f)) return;
		if (freezable(level, pos, open, f)) {
			// rare ice at Rare Ice's chance while it is loaded (CS-159)
			BlockState ice = com.SaintAlfonzo.creativeelements.compat.RareIceFreeze.frozen(random);
			level.setBlockAndUpdate(pos, ice);
			com.SaintAlfonzo.creativeelements.compat.RareIceFreeze.placed(level, pos, ice);
		}
	}

	// ── ice random tick ─────────────────────────────────────────────────

	/** BlockStateBase.randomTick of ice (mixin WaterFreezeBlockStateMixin); true when the ice thawed (skip its own tick). */
	public static boolean onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getBlock() != Blocks.ICE) return false;
		FreezeParams f = params();
		if (!on(f) || random.nextFloat() >= f.thawChance) return false;
		if (level.dimensionType().ultraWarm()) return false;
		if (!touchesWater(level, pos)) return false;
		if (level.getBiome(pos).is(BiomeTags.IS_OCEAN) || !couldFreeze(level, pos, f)) return false;
		if (!thawable(level, pos, !belowTop(level, pos), f)) return false;
		level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
		return true;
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

	static boolean touchesWater(ServerLevel level, BlockPos pos) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (Direction d : DIRS) {
			m.setWithOffset(pos, d);
			if (level.isLoaded(m) && waterSource(level.getBlockState(m))) return true;
		}
		return false;
	}

	/** Below its column's top block (MOTION_BLOCKING heightmap). */
	static boolean belowTop(LevelReader level, BlockPos pos) {
		return pos.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 1;
	}

	/** The coldest season here (climate and height) could freeze water. */
	static boolean couldFreeze(Level level, BlockPos pos, FreezeParams f) {
		if (level.dimension() == Level.NETHER || level.dimension() == Level.END) return false;
		TempParams p = WorldTemperature.params();
		Climate c = WorldTemperature.climate(SeasonTypes.resolve(level, level.getBiome(pos), pos));
		return FreezeRules.couldFreeze(TempCurves.minBase(c, p), TempCurves.heightOffset(c.row(), pos.getY(), p), f);
	}

	/** Water at {@code pos} freezes now: dark enough, no magma near, steady temperature with sources at its edge or colder. */
	static boolean freezable(ServerLevel level, BlockPos pos, boolean open, FreezeParams f) {
		if (level.getBrightness(LightLayer.BLOCK, pos) >= f.maxLight) return false;
		if (Melting.magmaBlocksFreezing(level, pos)) return false;
		double t = WorldTemperature.steady(level, pos);
		if (!FreezeRules.freezes(t, open, f)) return false; // cold sources never start freezing on their own
		if (f.sources) t = BlockHeat.withSources(level, pos, t, true);
		return FreezeRules.freezes(t, open, f);
	}

	/** Ice at {@code pos} thaws now: steady temperature with sources above its edge. */
	static boolean thawable(ServerLevel level, BlockPos pos, boolean open, FreezeParams f) {
		double t = WorldTemperature.steady(level, pos);
		if (FreezeRules.thaws(t, open, f)) return true;
		return f.sources && FreezeRules.thaws(BlockHeat.withSources(level, pos, t, true), open, f);
	}
}
