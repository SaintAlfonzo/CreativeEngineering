package com.SaintAlfonzo.creativedelight.hearth.salt;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The layers of a salt lick ({@link SaltLickBlock}): one wear takes one layer, one Rock Salt or Rock Salt Block (by hand or
 * dispenser) puts one back. A Rock Salt Block also starts an empty tray again. Only this block is a lick; Rock Salt Blocks
 * are not (salt.md 8.1, B166).
 */
public final class SaltLick {
    /** Rock Salt, the item that puts a layer back. */
    public static final ResourceLocation ROCK_SALT_ID = new ResourceLocation("salt", "raw_rock_salt");
    /** Rock Salt Block: one layer as well, and the only item an empty tray takes. */
    public static final ResourceLocation ROCK_SALT_BLOCK_ID = new ResourceLocation("salt", "raw_rock_salt_block");
    /** The pack's salt (Vintage Delight's salt dust): the last wear drops 1. The Salt's own salt without it. */
    private static final ResourceLocation SALT_DUST_ID = new ResourceLocation("vintagedelight", "salt_dust");
    private static final ResourceLocation SALT_ITEM_ID = new ResourceLocation("salt", "salt");

    private SaltLick() {
    }

    public static boolean isLick(BlockState state) {
        return state.getBlock() instanceof SaltLickBlock;
    }

    /** An unwaxed lick: licked by players and animals, in the POI type. */
    public static boolean isLickable(BlockState state) {
        return isLick(state) && !state.getValue(SaltLickBlock.WAXED);
    }

    /** A lick with room for a layer. */
    public static boolean isWorn(BlockState state) {
        return isLick(state) && state.getValue(SaltLickBlock.LAYERS) < SaltLickBlock.MAX_LAYERS;
    }

    /** The state after one of this item is added, or null when the block or the item does not fit. Waxed licks stay waxed. */
    @Nullable
    public static BlockState refilled(BlockState state, ResourceLocation item) {
        boolean block = ROCK_SALT_BLOCK_ID.equals(item);
        if (isWorn(state) && (block || ROCK_SALT_ID.equals(item))) {
            return state.setValue(SaltLickBlock.LAYERS, state.getValue(SaltLickBlock.LAYERS) + 1);
        }
        if (block && state.getBlock() instanceof SaltLickTrayBlock) {
            return HHSaltRegistry.SALT_LICK.get().defaultBlockState().setValue(SaltLickBlock.LAYERS, 1);
        }
        return null;
    }

    public static boolean canRefill(BlockState state, ItemStack stack) {
        return !stack.isEmpty() && refilled(state, ForgeRegistries.ITEMS.getKey(stack.getItem())) != null;
    }

    /** Adds one layer. The caller spends the item. False when the block or the item does not fit. */
    public static boolean refill(Level level, BlockPos pos, BlockState state, ItemStack stack) {
        BlockState next = stack.isEmpty() ? null : refilled(state, ForgeRegistries.ITEMS.getKey(stack.getItem()));
        if (next == null) {
            return false;
        }
        level.setBlockAndUpdate(pos, next);
        level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1.0F, 1.4F);
        return true;
    }

    /** Wears one layer off; the last one leaves the empty tray and drops 1 Salt. */
    public static void wear(Level level, BlockPos pos, BlockState state) {
        int layers = state.getValue(SaltLickBlock.LAYERS);
        if (layers > 1) {
            level.setBlockAndUpdate(pos, state.setValue(SaltLickBlock.LAYERS, layers - 1));
            return;
        }
        level.setBlockAndUpdate(pos, HHSaltRegistry.SALT_LICK_TRAY.get().defaultBlockState());
        Item salt = ForgeRegistries.ITEMS.getValue(SALT_DUST_ID);
        if (salt == null || salt == Items.AIR) {
            salt = ForgeRegistries.ITEMS.getValue(SALT_ITEM_ID);
        }
        if (salt != null && salt != Items.AIR) {
            Block.popResource(level, pos, new ItemStack(salt));
        }
    }
}
