// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.CosmeticFit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cosmetic Curios items fit the cosmetic slots of the Cosmetic Armor screen (creative-compat-publish #55). $3 is the
 * cosmetic slot class, its container index the armor place (0 feet to 3 head); $1, the real armor slots, stays as it
 * is. Applied only with Cosmetic Armor Reworked and Curios (CompatMixinPlugin). SRG: m_5857_ = mayPlace.
 */
@Mixin(targets = "lain.mods.cos.impl.inventory.ContainerCosArmor$3", remap = false)
public abstract class CosArmorSlotFitMixin {

	@Inject(method = "m_5857_", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void creativecompat$cosmeticCurios(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) return;
		int place = ((Slot) (Object) this).getSlotIndex();
		if (place >= 0 && place < 4 && CosmeticFit.fits(stack, EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, place)))
			cir.setReturnValue(true);
	}
}
