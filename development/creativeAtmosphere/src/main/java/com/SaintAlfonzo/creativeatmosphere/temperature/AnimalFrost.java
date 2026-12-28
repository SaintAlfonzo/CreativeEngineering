// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/**
 * Where a freezing animal takes frost damage (owner R8, R11, row temperature #132): in a biome of
 * {@code creativeatmosphere:temperature/animal_frost} (frozen oceans and river, ice spikes, frozen and jagged peaks,
 * snowy slopes, Terralith's frozen cliffs and glacial chasm), or anywhere in or on a real frost block (powder snow, the
 * block tag {@code creativeatmosphere:temperature/animal_frost}: powder snow, Immersive Weathering permafrost).
 * Elsewhere a freezing animal shows the level but takes no damage. Animal heat damage is unchanged.
 */
public final class AnimalFrost {

	private AnimalFrost() {}

	public static final TagKey<Biome> BIOMES = TagKey.create(Registry.BIOME_REGISTRY,
			new ResourceLocation("creativeatmosphere", "temperature/animal_frost"));
	public static final TagKey<Block> BLOCKS = BlockTags.create(new ResourceLocation("creativeatmosphere", "temperature/animal_frost"));

	/** True when frost may hurt this animal where it stands. */
	public static boolean hurtsHere(Mob mob) {
		Level level = mob.level;
		BlockPos feet = mob.blockPosition();
		if (level.getBiome(feet).is(BIOMES)) return true;
		if (mob.isInPowderSnow || mob.wasInPowderSnow) return true;
		return level.getBlockState(feet).is(BLOCKS) || level.getBlockState(feet.below()).is(BLOCKS)
				|| level.getBlockState(new BlockPos(mob.getX(), mob.getEyeY(), mob.getZ())).is(BLOCKS);
	}
}
