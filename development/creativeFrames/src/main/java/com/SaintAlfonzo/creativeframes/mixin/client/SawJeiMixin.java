// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.saw.FrameSaw;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xfacthd.framedblocks.common.compat.jei.FramingSawRecipeCategory;
import xfacthd.framedblocks.common.crafting.FramingSawRecipeCache;

/** The saw's JEI page shows the Framed Block as input, and no block that left JEI. */
@Mixin(value = FramingSawRecipeCategory.class, remap = false)
public abstract class SawJeiMixin {

	private static final String PAGE = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lxfacthd/framedblocks/common/crafting/FramingSawRecipe;"
			+ "Lmezz/jei/api/recipe/IFocusGroup;)V";

	@Redirect(method = PAGE, at = @At(value = "INVOKE", target = "Lxfacthd/framedblocks/common/crafting/FramingSawRecipeCache;getKnownItems()Ljava/util/Set;"))
	private Set<Item> creativeframes$shown(FramingSawRecipeCache cache) {
		return FrameSaw.shownInputs(cache.getKnownItems());
	}

	/** The input of a recipe that was looked up by its result. m_5456_ = Block.asItem. */
	@Redirect(method = PAGE, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;m_5456_()Lnet/minecraft/world/item/Item;"))
	private Item creativeframes$framedBlock(Block cube) {
		return FrameSaw.input(cube.asItem());
	}
}
