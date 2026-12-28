// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.common.block.cube.FramedCollapsibleBlock;

/** The split line of a collapsible block turns with a wrench; the Engineer's Hammer is in the wrench tag, but must collapse. m_204117_ = ItemStack.is(TagKey). */
@Mixin(value = FramedCollapsibleBlock.class, remap = false)
public abstract class FramedSplitLineMixin {

	@Redirect(method = "handleBlockLeftClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;m_204117_(Lnet/minecraft/tags/TagKey;)Z"))
	private boolean creativeframes$wrench(ItemStack stack, TagKey<Item> tag) {
		return stack.is(tag) && !(FrameTools.on() && FrameTools.engineersHammer(stack));
	}
}
