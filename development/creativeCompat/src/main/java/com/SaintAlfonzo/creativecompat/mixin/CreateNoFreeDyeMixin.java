// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlock;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Create recolors these three for free and asks nobody whether the player may build. {@code dyeing.WorldDye} answers the
 * click first; what it refuses gets here, and now counts as any other item: the toolbox opens, the handle turns, the
 * seat is sat on. Sails: {@link CreateSailDyeMixin}.
 */
@Mixin(value = {ToolboxBlock.class, ValveHandleBlock.class, SeatBlock.class}, remap = false)
public abstract class CreateNoFreeDyeMixin {

	/** {@code m_6227_} is use; the valve handle asks in clicked. */
	@Redirect(method = {"m_6227_", "clicked"}, remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/item/DyeColor;getColor(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/DyeColor;"))
	private DyeColor creativecompat$noFreeDye(ItemStack stack) {
		return null;
	}
}
