package com.SaintAlfonzo.creativedelight.hearth.item;

import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper;

/**
 * A bucket for a fluid with no world block (sap, brine). A plain BucketItem would empty into air and lose the fluid,
 * as upstream's does, so right-clicking does nothing. Tanks, cauldrons, drains and machines fill and drain it through
 * the FluidBucketWrapper attached below (a BucketItem subclass gets none from Forge).
 */
public class CarrierBucketItem extends BucketItem {
    public CarrierBucketItem(Supplier<? extends Fluid> fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    /**
     * Forge attaches its FluidBucketWrapper only when getClass() == BucketItem.class, so a subclass has no fluid
     * capability and tanks, cauldrons and drains refuse it (SQ-RE-40, SQ-HH-1307). Attach the same wrapper.
     */
    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
        return new FluidBucketWrapper(stack);
    }
}
