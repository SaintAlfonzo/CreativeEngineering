package net.satisfy.vinery.core.item;

import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.vinery.core.block.GrapeBushBlock;
import net.satisfy.vinery.core.registry.TagRegistry;
import net.satisfy.vinery.core.wine.GrapeType;

public class GrapeBushSeedItem extends ItemNameBlockItem {
    private final GrapeType type;

    public GrapeBushSeedItem(Block block, Properties settings, GrapeType type) {
        super(block, settings);
        this.type = type;
    }

    public GrapeType getType() {
        return this.type;
    }

    /** Pack rule: a bush is planted on soil only (jungle seeds cling to walls). One already on another full block stays. */
    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        if (state.getBlock() instanceof GrapeBushBlock
                && !context.getLevel().getBlockState(context.getClickedPos().below()).is(TagRegistry.GRAPE_SOIL)) {
            return false;
        }
        return super.canPlace(context, state);
    }

}