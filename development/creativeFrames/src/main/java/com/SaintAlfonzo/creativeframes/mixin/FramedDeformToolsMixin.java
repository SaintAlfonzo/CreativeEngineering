// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.common.block.cube.FramedCollapsibleBlock;
import xfacthd.framedblocks.common.block.slope.FramedDoublePrismCornerBlock;
import xfacthd.framedblocks.common.block.slope.FramedPrismCornerBlock;

/** Left click: collapsing and the prism offset go to the Engineer's Hammer. m_41720_ = ItemStack.getItem. */
@Mixin(value = {FramedCollapsibleBlock.class, FramedDoublePrismCornerBlock.class, FramedPrismCornerBlock.class}, remap = false)
public abstract class FramedDeformToolsMixin {

	@Redirect(method = "handleBlockLeftClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_41720_()Lnet/minecraft/world/item/Item;"))
	private Item creativeframes$tool(ItemStack stack) {
		return FrameTools.asFramed(stack);
	}
}
