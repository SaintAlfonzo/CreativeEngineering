// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import com.SaintAlfonzo.creativeatmosphere.melting.Melting;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPiles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The pack's version of Snow! Real Magic's weather tick ({@code snownee.snow.WorldTickHandler.tick}, which replaces
 * vanilla's per-chunk snow and ice roll), run from {@code mixin/SrmWorldTickMixin} when {@code [snow] ownSnowfall} is
 * on (snow_real_magic.md 4 step 3, rulings R6, R13; plan_cold_sweat.md 6.5 and 6.2).
 * <ul>
 *   <li>Water freezes as before ({@code Biome.shouldFreeze}); SRM's own ice melt stays off (R6).</li>
 *   <li>What falls is Creative Atmosphere's {@code precipitationAt} (CS-197: the season rain rule, then the pack's
 *       rain-or-snow bool from {@code temperature/Precipitation}; nothing below the pit floor, no snow layers below
 *       snowLayerFloorY).</li>
 *   <li>Rain on a cold column: one snow layer per roll, up to the column's natural height
 *       ({@link SnowHeights#natural}); SRM placed one layer on bare ground and never more.</li>
 *   <li>Thunder on a cold column: the same, up to the storm peak ({@link SnowHeights#stormPeak}), plus SRM's falling
 *       snow (blizzards, R13: thunder only, and now only where it is cold enough to snow). Snow a storm adds is
 *       recorded for the melt after the storm ({@link StormSnow}). Only a blizzard counts as thunder here: winter in a
 *       climate whose snow is seasonal ({@code Precipitation#blizzard}); other thunder snow is plain snowfall.</li>
 *   <li>Magma within {@code [melting] fireRange} stops all of it; the falling snow is stopped where it lands
 *       ({@code mixin/SrmHooksMixin}).</li>
 *   <li>Snowfall on a block whose snowy look is off turns the look back on (R19).</li>
 * </ul>
 * Only called from the mixin, so Snow! Real Magic's classes are always there.
 */
public final class SrmSnowfall {

	private SrmSnowfall() {}

	public static void tick(ServerLevel level, LevelChunk chunk, RandomSource random) {
		if (random.nextInt(Math.max(1, snownee.snow.SnowCommonConfig.weatherTickSlowness)) != 0) return;
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		BlockPos.MutableBlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,
				level.getBlockRandomPos(x0, 0, z0, 15)).mutable();
		if (!level.isAreaLoaded(pos, 1)) return;
		pos.move(Direction.DOWN);
		BlockPos ground = pos.immutable();
		Holder<Biome> holder = level.getBiome(ground);
		Biome biome = holder.value();
		if (biome.shouldFreeze(level, ground)) level.setBlockAndUpdate(ground, Blocks.ICE.defaultBlockState());
		if (!level.isRaining()) return;
		// what falls here (CS-197): the season rain rule (a biome that declares none stays dry), the pack's rain-or-snow
		// bool, nothing below the pit floor; no snow layers below the layer floor
		Biome.Precipitation precipitation = com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes.precipitationAt(level, holder, ground.above());
		boolean cold = precipitation == Biome.Precipitation.SNOW;
		BlockState top = level.getBlockState(ground);
		top.getBlock().handlePrecipitation(top, level, ground, precipitation);
		if (cold) {
			SnowRealMagic.lookOn(level, ground);
			SnowRealMagic.lookOn(level, ground.above());
		}
		if (!cold || !com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.layerReaches(level, ground.above())) return;
		// a snow-holding fence, gate, wall, slab or stairs blocks motion, so the heightmap stands on it: its column rests
		// on the block under it (CS-39); a plain one SRM can convert too, so the first layer goes into the block itself
		// and converts it (SRM's own tick converted it directly; SRM-40, SRM-41)
		BlockState groundState = level.getBlockState(ground); // after handlePrecipitation (a snowy wall look)
		BlockPos column = SrmHeldSnow.isHolder(groundState) || snownee.snow.SnowCommonConfig.placeSnowInBlockNaturally
				&& SrmHeldSnow.convertible(groundState) ? ground.below() : ground;
		BlockPos above = column.above();
		if (Melting.magmaBlocksFreezing(level, above)) return;
		// a blizzard only in winter where the snow is seasonal; other thunder snows as plain snowfall (plan_cold_sweat.md 11.19)
		boolean storm = com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation.blizzard(level, above);
		int pile = SnowPiles.layersOn(level, column);
		int cap = storm ? SnowHeights.stormPeak(level, above) : SnowHeights.natural(level, holder, above);
		if (pile >= cap) return;
		BlockPos cell = nextCell(level, column);
		if (cell == null || level.getBrightness(LightLayer.BLOCK, cell) >= 10) return;
		snownee.snow.Hooks.placeLayersOn(level, cell, 1, false,
				new DirectionalPlaceContext(level, cell, Direction.DOWN, ItemStack.EMPTY, Direction.UP), false,
				snownee.snow.SnowCommonConfig.placeSnowInBlockNaturally);
		if (storm) blizzard(level, column, random);
	}

	/**
	 * Where the next layer of the column on {@code ground} goes: its top snow cell while below 8 (a snow-holding block
	 * while below its most, CS-39), else the cell above.
	 */
	static BlockPos nextCell(ServerLevel level, BlockPos ground) {
		BlockPos top = SnowPiles.topCell(level, ground);
		if (top == null) return ground.above();
		BlockState s = level.getBlockState(top);
		if (SrmHeldSnow.isHolder(s)) {
			if (SrmHeldSnow.layers(level, top, s) < SrmHeldSnow.max(s)) return top;
		} else if (s.getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS) < 8) return top;
		BlockPos up = top.above();
		return level.getBlockState(up).isAir() ? up : null;
	}

	/**
	 * SRM's blizzard ({@code WorldTickHandler.doBlizzard}): with {@code blizzardStrength} above 0, a chance of
	 * {@code blizzardFrequency} in 10000 to drop a chunk of 1 to strength layers 64 blocks above the column.
	 */
	static void blizzard(ServerLevel level, BlockPos ground, RandomSource random) {
		if (!snownee.snow.SnowCommonConfig.snowGravity) return;
		int strength = level.getGameRules().getInt(snownee.snow.CoreModule.BLIZZARD_STRENGTH);
		if (strength <= 0 || ground.getY() >= level.getMaxBuildHeight()) return;
		int frequency = Mth.clamp(level.getGameRules().getInt(snownee.snow.CoreModule.BLIZZARD_FREQUENCY), 0, 10000);
		if (frequency == 0 || frequency < 10000 && random.nextInt(10000) >= frequency) return;
		int layers = Mth.clamp(strength, 1, 8);
		if (layers > 1) layers = random.nextInt(layers) + 1;
		BlockPos from = ground.above(64);
		level.addFreshEntity(new snownee.snow.entity.FallingSnowEntity(level, from.getX() + 0.5, from.getY() - 0.5,
				from.getZ() + 0.5, layers));
	}
}
