// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ElytraOwnSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotContext;

/**
 * An elytra worn in a Curios slot stays there when a world loads or tags reload (creative-compat-publish #38; rule and
 * cause in {@link ElytraOwnSlot}). Applied only with Elytra Slot and Curios (CompatMixinPlugin). remap = false.
 */
@Pseudo
@Mixin(targets = "com.illusivesoulworks.elytraslot.common.CurioElytra", remap = false)
public abstract class ElytraSlotCanEquipMixin {

	@Inject(method = "canEquip", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void creativecompat$ownSlot(SlotContext slot, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() && ElytraOwnSlot.allows(slot)) cir.setReturnValue(true);
	}
}
