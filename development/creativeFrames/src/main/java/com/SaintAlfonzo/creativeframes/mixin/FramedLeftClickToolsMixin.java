// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.common.block.cube.FramedChestBlock;
import xfacthd.framedblocks.common.block.cube.FramedOneWayWindowBlock;
import xfacthd.framedblocks.common.block.interactive.FramedItemFrameBlock;
import xfacthd.framedblocks.common.block.interactive.FramedPressurePlateBlock;
import xfacthd.framedblocks.common.block.interactive.FramedWeightedPressurePlateBlock;

/** Left click: chest latch, water in plates and item frame background go to the Engineer's Hammer, the see-through side to the Create wrench. */
@Mixin(value = {FramedChestBlock.class, FramedOneWayWindowBlock.class, FramedItemFrameBlock.class, FramedPressurePlateBlock.class, FramedWeightedPressurePlateBlock.class}, remap = false)
public abstract class FramedLeftClickToolsMixin {

	@Redirect(method = "handleBlockLeftClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"))
	private boolean creativeframes$tool(ItemStack stack, Item item) {
		return FrameTools.is(stack, item);
	}
}
