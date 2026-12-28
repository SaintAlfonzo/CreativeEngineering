// Pack addition (CreativeEngineering2, TODO items/jars #14). Own work, GPLv3.
package net.ribs.vintagedelight.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The jars of a mixed mason jar block, one item each, in the order they were placed. */
public class MixedMasonJarBlockEntity extends BlockEntity {
    private static final String JARS = "Jars";
    private final List<ItemStack> jars = new ArrayList<>();

    public MixedMasonJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MIXED_MASON_JARS_BE.get(), pos, state);
    }

    /** Live list: change it on the server only, then set the block's state again. */
    public List<ItemStack> jars() {
        return jars;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        jars.forEach(jar -> list.add(jar.save(new CompoundTag())));
        tag.put(JARS, list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        jars.clear();
        for (Tag jar : tag.getList(JARS, Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.of((CompoundTag) jar);
            if (!stack.isEmpty()) jars.add(stack);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
