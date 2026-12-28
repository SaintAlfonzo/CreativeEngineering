package com.SaintAlfonzo.creativedelight.enders.block;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The End plants' ground: the two soil tags (filled by the pack's scripts). They stand on both, which keeps the wild ones
 * on end stone, but are planted and grow only on the fast one, tilled end stone (farming/crops #45). With nothing in
 * the fast tag (no Ender Crop) the slow one takes its place.
 */
public final class EndSoil {
    public static final TagKey<Block> SLOW = BlockTags.create(new ResourceLocation("creativedelight", "end_plant_soil_slow"));
    public static final TagKey<Block> FAST = BlockTags.create(new ResourceLocation("creativedelight", "end_plant_soil_fast"));

    private EndSoil() {
    }

    public static boolean isSoil(BlockState state) {
        return state.is(FAST) || state.is(SLOW);
    }

    /** Whether an End plant can be planted and grow on {@code state}. */
    public static boolean grows(BlockState state) {
        return isFast(state) || state.is(SLOW) && Registry.BLOCK.getTag(FAST).map(t -> t.size() == 0).orElse(true);
    }

    public static boolean isFast(BlockState state) {
        return state.is(FAST);
    }
}
