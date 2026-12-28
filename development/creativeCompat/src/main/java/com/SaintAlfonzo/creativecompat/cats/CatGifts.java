// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.github.alexthe668.domesticationinnovation.server.entity.TameableUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.fml.ModList;

/**
 * What a cat's morning gift depends on (feature_writeup/cat_gifts/audit.md section 6). A cat that sleeps in a pet bed
 * remembers the bed's biome, whether the bed is deep underground, and the biome of the nearest water within 48 blocks,
 * until it sleeps in another bed. A cat without a bed goes by where it stands, with no water, so no fish. The tables are
 * written by tools/gen_cat_gifts.py and read this through {@link CatGiftCondition}.
 */
public final class CatGifts {

	public static final ResourceLocation WITCH_TABLE = new ResourceLocation(CreativeCompat.MOD_ID, "gameplay/cat_gift_witch");
	private static final String KEY = "creativecompat:gift_bed";
	private static final int WATER_RANGE = 48;
	/** A lone well or a farm's water is no fishing water: this many of the 25 columns around must be water. */
	private static final int WATER_COLUMNS = 12;
	/** Blocks of ground over a bed that count as underground. */
	private static final int DEPTH = 10;

	private CatGifts() {}

	/** A cat in a pet bed it is linked to; does its work once per bed. */
	public static void inBed(Level level, BlockPos bed, Entity entity) {
		if (!(level instanceof ServerLevel server) || !(entity instanceof Cat cat) || !cat.isTame() || cat.tickCount % 20 != 0
				|| !bed.equals(TameableUtils.getPetBedPos(cat))) {
			return;
		}
		CompoundTag known = cat.getPersistentData().getCompound(KEY);
		String dimension = level.dimension().location().toString();
		if (known.contains("Bed") && known.getLong("Bed") == bed.asLong() && known.getString("Level").equals(dimension)) return;
		CompoundTag memory = new CompoundTag();
		memory.putLong("Bed", bed.asLong());
		memory.putString("Level", dimension);
		memory.putString("Biome", id(server.getBiome(bed)));
		memory.putBoolean("Underground", underground(server, bed));
		BlockPos water = nearestWater(server, bed);
		if (water != null) memory.putString("Water", id(server.getBiome(water)));
		cat.getPersistentData().put(KEY, memory);
	}

	private static String id(Holder<Biome> biome) {
		return biome.unwrapKey().map(key -> key.location().toString()).orElse("");
	}

	private static boolean underground(ServerLevel level, BlockPos pos) {
		return level.dimensionType().hasSkyLight() && level.getBrightness(LightLayer.SKY, pos.above()) == 0
				&& level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) - pos.getY() >= DEPTH;
	}

	/** Open water at the surface, in rings outward, in loaded chunks only. */
	private static BlockPos nearestWater(ServerLevel level, BlockPos center) {
		for (int ring = 0; ring <= WATER_RANGE; ring++) {
			for (int along = -ring; along <= ring; along++) {
				int[][] sides = {{along, -ring}, {along, ring}, {-ring, along}, {ring, along}};
				for (int[] side : sides) {
					BlockPos water = water(level, center.getX() + side[0], center.getZ() + side[1]);
					if (water != null && open(level, water)) return water;
				}
			}
		}
		return null;
	}

	private static BlockPos water(ServerLevel level, int x, int z) {
		if (!level.hasChunk(x >> 4, z >> 4)) return null;
		BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
		if (level.getFluidState(top).is(FluidTags.WATER)) return top;
		// lily pads, kelp tops, ice
		BlockPos below = top.below();
		return level.getFluidState(below).is(FluidTags.WATER) ? below : null;
	}

	private static boolean open(ServerLevel level, BlockPos water) {
		int columns = 0;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) if (water(level, water.getX() + dx, water.getZ() + dz) != null) columns++;
		}
		return columns >= WATER_COLUMNS;
	}

	static boolean biome(ServerLevel level, Entity cat, TagKey<Biome> tag) {
		CompoundTag memory = cat.getPersistentData().getCompound(KEY);
		return memory.contains("Biome") ? in(level, memory.getString("Biome"), tag) : level.getBiome(cat.blockPosition()).is(tag);
	}

	/** @param tag null for any water */
	static boolean water(ServerLevel level, Entity cat, TagKey<Biome> tag) {
		CompoundTag memory = cat.getPersistentData().getCompound(KEY);
		return memory.contains("Water") && (tag == null || in(level, memory.getString("Water"), tag));
	}

	static boolean underground(ServerLevel level, Entity cat) {
		CompoundTag memory = cat.getPersistentData().getCompound(KEY);
		return memory.contains("Biome") ? memory.getBoolean("Underground") : underground(level, cat.blockPosition());
	}

	private static boolean in(ServerLevel level, String biome, TagKey<Biome> tag) {
		ResourceLocation id = ResourceLocation.tryParse(biome);
		return id != null && level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY)
				.getHolder(ResourceKey.create(Registry.BIOME_REGISTRY, id)).filter(holder -> holder.is(tag)).isPresent();
	}

	/** Half of a Witchling cat's gifts come from the brewing table (G8). */
	public static ResourceLocation table(Cat cat, ResourceLocation usual) {
		return ModList.get().isLoaded("cozys_improved_cats") && CozyCats.isWitch(cat) && cat.getRandom().nextBoolean()
				? WITCH_TABLE : usual;
	}
}
