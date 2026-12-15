// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.CEQConfig;
import com.SaintAlfonzo.creativeequipment.compat.PackSlotRules;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.slottype.SlotType;
import top.theillusivec4.curios.common.slottype.SlotTypeManager;

/**
 * Slot types after every mod's messages are merged. Curios can only add a cosmetic slot or a type, never take one away:
 * here the cosmetic head slot (Simple Hats' registration is the only one that asks for it) is dropped, so the Curios
 * screen's columns are one slot wide (interface #39), and the types in [curios] disabledSlots are removed
 * (creative-compat-publish #50). A world's serverconfig/curios-server.toml can still add either back.
 */
@Mixin(value = SlotTypeManager.class, remap = false)
public abstract class CuriosSlotTypesMixin {

	@Shadow
	private static Map<String, SlotType.Builder> imcBuilders;

	@Inject(method = "buildImcSlotTypes", at = @At("TAIL"), remap = false, require = 1)
	private static void creativeequipment$trim(CallbackInfo ci) {
		SlotType.Builder head = imcBuilders.get(PackSlotRules.HEAD);
		if (head != null) head.hasCosmetic(false, true);
		CEQConfig.CURIOS.disabledSlots.get().forEach(imcBuilders::remove);
	}
}
