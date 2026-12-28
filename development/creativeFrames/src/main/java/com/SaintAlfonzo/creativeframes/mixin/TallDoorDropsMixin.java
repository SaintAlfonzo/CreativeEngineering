// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.fizzware.dramaticdoors.forge.forge.addons.framedblocks.TallForgeFramedDoorBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Dramatic Doors gives a tall framed door an unchangeable drop list, so adding the inner block threw and the door was lost. m_7381_ = getDrops. */
@Mixin(value = TallForgeFramedDoorBlock.class, remap = false)
public abstract class TallDoorDropsMixin {

	@ModifyArg(method = "m_7381_", index = 0, at = @At(value = "INVOKE", target = "Lcom/fizzware/dramaticdoors/forge/forge/addons/framedblocks/TallForgeFramedDoorBlock;getCamoDrops(Ljava/util/List;Lnet/minecraft/world/level/storage/loot/LootContext$Builder;)Ljava/util/List;"))
	private List<ItemStack> creativeframes$growing(List<ItemStack> drops) {
		return new ArrayList<>(drops);
	}
}
