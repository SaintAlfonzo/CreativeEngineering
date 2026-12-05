// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.UndyedLook;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Soap on a placed block of a color set with no base gives the undyed look, not the white member ({@link UndyedLook},
 * ruling DF2). Only set members reach here (the blacklist check right after reads the set key); soap on the block
 * that already has the undyed look does nothing.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.misc.SoapWashableHelper", remap = false)
public abstract class SupplementariesSoapUndyedMixin {

	@Redirect(method = "tryChangingColor", remap = false, require = 1,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/mehvahdjukaar/moonlight/api/set/BlocksColorAPI;changeColor(Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/item/DyeColor;)Lnet/minecraft/world/level/block/Block;"))
	private static Block creativeengineering$undyedBlock(Block block, DyeColor color) {
		if (color == null && BlocksColorAPI.getKey(block) != null) {
			Block undyed = UndyedLook.block(block);
			if (undyed != null) return undyed == block ? null : undyed;
		}
		return BlocksColorAPI.changeColor(block, color);
	}
}
