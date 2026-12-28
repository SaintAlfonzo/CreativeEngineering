// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.compat.PackSlots;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * Saved Curios inventories of older worlds: the Face slot's item moves to Eyes or Mouth, and a hat in the removed
 * cosmetic head slot goes back to the player (compat/PackSlots#prepareLoad; creative-compat-publish #58, interface #39).
 */
@Mixin(targets = "top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper", remap = false)
public abstract class CuriosLoadMixin {

	@ModifyVariable(method = "readTag", at = @At("HEAD"), argsOnly = true, remap = false, require = 1)
	private Tag creativeequipment$prepare(Tag saved) {
		return PackSlots.prepareLoad((ICuriosItemHandler) (Object) this, saved);
	}
}
