// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Leaves the "9 Slots" line out of the tooltip of Wardrobe's backpacks and keeps "Placeable" (see WardrobeBackpackItemMixin). */
@Mixin(targets = {"net.mcreator.warbrode.procedures.BackpackToolTipProcedure", "net.mcreator.warbrode.procedures.LargeBackpackTooltipProcedure", "net.mcreator.warbrode.procedures.TravelBackpackTooltipProcedure"}, remap = false)
public abstract class WardrobeBackpackTooltipMixin {

	@Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;)V",
			at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 1), require = 1, remap = false)
	private static boolean creativeengineering$noSlots(List<Object> tooltip, Object line) {
		return false;
	}
}
