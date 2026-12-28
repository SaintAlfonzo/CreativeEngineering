// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.api.block.FramedBlockEntity;

/** Right click: the Engineer's Hammer and Screwdriver count as the framed ones. m_150930_ = ItemStack.is(Item). */
@Mixin(value = FramedBlockEntity.class, remap = false)
public abstract class FramedBlockToolsMixin {

	@Redirect(method = "handleInteraction", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_150930_(Lnet/minecraft/world/item/Item;)Z"))
	private boolean creativeframes$tool(ItemStack stack, Item item) {
		return FrameTools.is(stack, item);
	}
}
