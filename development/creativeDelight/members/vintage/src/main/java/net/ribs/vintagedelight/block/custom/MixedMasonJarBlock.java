// Pack addition (CreativeEngineering2, TODO items/jars #14). Own work, GPLv3.
package net.ribs.vintagedelight.block.custom;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.ribs.vintagedelight.block.ModBlocks;
import net.ribs.vintagedelight.block.entity.MixedMasonJarBlockEntity;
import net.ribs.vintagedelight.jam.FdJamJars;
import org.jetbrains.annotations.Nullable;

/**
 * Two to four mason jars of different kinds in one block. It has no item: a jar used on a block of another kind of jar
 * turns that block into this one, and it turns back once the jars left are all of one kind. A jar with a tag (salted or
 * flavored jam, a custom name) is always kept here, also alone or among its own kind, since the plain blocks only hold a
 * number. The jars themselves are in
 * {@link MixedMasonJarBlockEntity}; the {@code jars} state is their number (the shape).
 */
public class MixedMasonJarBlock extends MasonJarBlock implements EntityBlock {
    public MixedMasonJarBlock(Properties properties) {
        super(properties, () -> Items.AIR);
    }

    /** The placed form of a jar item, or null when the item is not a placeable jar. */
    @Nullable
    public static MasonJarBlock blockOf(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof MasonJarBlock jar) return jar;
        return FdJamJars.block(stack.getItem());
    }

    /** A block of jars, of one kind or mixed, with room for one more. */
    public static boolean hasRoom(BlockState state) {
        return state.getBlock() instanceof MasonJarBlock && state.getValue(JARS) < MAX_JARS;
    }

    /** Server: puts one of the player's jars into a block of jars that {@link #hasRoom has room}. */
    public static void add(Level level, BlockPos pos, BlockState state, Player player, ItemStack stack) {
        int jars = state.getValue(JARS);
        if (!(state.getBlock() instanceof MixedMasonJarBlock)) {
            ItemStack kind = state.getBlock().getCloneItemStack(level, pos, state);
            level.setBlock(pos, copyState(state, ModBlocks.MIXED_MASON_JARS.get()), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof MixedMasonJarBlockEntity be) {
                for (int n = 0; n < jars; n++) be.jars().add(kind.copy());
            }
        }
        if (!(level.getBlockEntity(pos) instanceof MixedMasonJarBlockEntity be)) return;
        be.jars().add(player.getAbilities().instabuild ? one(stack) : stack.split(1));
        refresh(level, pos, be);
        level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    /** The state to place for a jar: its own block's, or this block's when the jar has a tag to keep. */
    @Nullable
    public static BlockState placed(@Nullable BlockState own, ItemStack stack) {
        return own != null && stack.hasTag() ? copyState(own, ModBlocks.MIXED_MASON_JARS.get()) : own;
    }

    /**
     * Server: after {@link #placed} was set, puts one of the stack's jars in. A state of more than one jar took the place
     * of a block of the same kind, whose jars were plain. The stack itself is left to the caller.
     */
    public static void fill(Level level, BlockPos pos, ItemStack stack) {
        if (!(level.getBlockEntity(pos) instanceof MixedMasonJarBlockEntity be)) return;
        be.jars().clear();
        for (int n = level.getBlockState(pos).getValue(JARS); n > 1; n--) be.jars().add(new ItemStack(stack.getItem()));
        be.jars().add(one(stack));
        refresh(level, pos, be);
    }

    private static ItemStack one(ItemStack stack) {
        ItemStack one = stack.copy();
        one.setCount(1);
        return one;
    }

    private static BlockState copyState(BlockState from, Block to) {
        return to.defaultBlockState().setValue(JARS, from.getValue(JARS)).setValue(FACING, from.getValue(FACING))
            .setValue(WATERLOGGED, from.getValue(WATERLOGGED));
    }

    /** Sets the state to the jars held: none, one kind (its own block again) or this block with their number. */
    private static void refresh(Level level, BlockPos pos, MixedMasonJarBlockEntity be) {
        List<ItemStack> jars = be.jars();
        if (jars.isEmpty()) {
            level.removeBlock(pos, false);
            return;
        }
        BlockState state = level.getBlockState(pos).setValue(JARS, Math.min(jars.size(), MAX_JARS));
        ItemStack first = jars.get(0);
        MasonJarBlock own = blockOf(first);
        if (own != null && jars.stream().allMatch(s -> s.is(first.getItem()) && !s.hasTag())) {
            level.setBlock(pos, copyState(state, own), Block.UPDATE_ALL);
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_ALL);
        be.setChanged();
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof MixedMasonJarBlockEntity be) || be.jars().isEmpty())
            return InteractionResult.PASS;
        ItemStack taken = be.jars().remove(be.jars().size() - 1);
        refresh(level, pos, be);
        popResource(level, pos, taken);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        return be instanceof MixedMasonJarBlockEntity mixed ? mixed.jars().stream().map(ItemStack::copy).toList() : List.of();
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof MixedMasonJarBlockEntity be && !be.jars().isEmpty() ? one(be.jars().get(0)) : ItemStack.EMPTY;
    }

    @Override
    public Item asItem() {
        return Items.AIR;
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MixedMasonJarBlockEntity(pos, state);
    }
}
