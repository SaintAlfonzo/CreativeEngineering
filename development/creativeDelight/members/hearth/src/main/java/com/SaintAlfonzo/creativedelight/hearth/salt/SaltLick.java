package com.SaintAlfonzo.creativedelight.hearth.salt;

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
 * The layers of a salt lick ({@link SaltLickBlock}): one wear takes one layer, one Rock Salt (by hand or dispenser) puts one
 * back. Only this block is a lick; Rock Salt Blocks are not.
 */
public final class SaltLick {
    /** Rock Salt, the item that puts a layer back. */
    public static final ResourceLocation ROCK_SALT_ID = new ResourceLocation("salt", "raw_rock_salt");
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

    public static boolean isSalt(ItemStack stack) {
        return !stack.isEmpty() && ROCK_SALT_ID.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    /** Puts one layer back on a worn lick, waxed or not. False when the block is no worn lick. */
    public static boolean refill(Level level, BlockPos pos, BlockState state) {
        if (!isWorn(state)) {
            return false;
        }
        level.setBlockAndUpdate(pos, state.setValue(SaltLickBlock.LAYERS, state.getValue(SaltLickBlock.LAYERS) + 1));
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
