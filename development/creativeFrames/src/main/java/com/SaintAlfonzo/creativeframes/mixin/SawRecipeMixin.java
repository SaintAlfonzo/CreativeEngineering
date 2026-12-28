// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.saw.FrameSaw;
import com.SaintAlfonzo.creativeframes.saw.SawType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.type.IBlockType;
import xfacthd.framedblocks.common.crafting.FramingSawRecipeSerializer;

/**
 * The saw refuses a recipe whose result is no block of FramedBlocks' kind, when it reads the recipe and when it gets it from
 * the server. Other blocks get a type of their own. An empty result stays refused.
 */
@Mixin(value = FramingSawRecipeSerializer.class, remap = false)
public abstract class SawRecipeMixin implements FrameSaw.AnyResult {

	@Inject(method = "findResultType", at = @At("HEAD"), cancellable = true)
	private static void creativeframes$anyBlock(ItemStack result, CallbackInfoReturnable<IBlockType> cir) {
		if (result.isEmpty() || !(result.getItem() instanceof BlockItem item)) return;
		if (item.getBlock() instanceof IFramedBlock) return;
		cir.setReturnValue(new SawType(String.valueOf(ForgeRegistries.ITEMS.getKey(item))));
	}
}
