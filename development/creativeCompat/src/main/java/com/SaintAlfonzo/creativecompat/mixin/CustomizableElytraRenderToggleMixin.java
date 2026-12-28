// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ElytraOwnSlot;
import com.hidoni.customizableelytra.util.ElytraInventoryUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The eye button of a Curios slot hides a Customizable Elytra worn in it (creative-compat-publish #39). Hooked where the
 * wings and the cape look for the elytra to draw ({@code tryFindElytra}, client only), not in {@code getCurioElytra}:
 * flight asks that too, and a hidden elytra must still fly. Applied only with Customizable Elytra and Curios
 * (CompatMixinPlugin). remap = false.
 */
@Mixin(value = ElytraInventoryUtil.class, remap = false)
public abstract class CustomizableElytraRenderToggleMixin {

	@Redirect(method = "tryFindElytra", at = @At(value = "INVOKE",
			target = "Lcom/hidoni/customizableelytra/util/ElytraInventoryUtil;getCurioElytra(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"),
			remap = false, require = 1)
	private static ItemStack creativecompat$renderToggle(LivingEntity wearer) {
		ItemStack worn = ElytraInventoryUtil.getCurioElytra(wearer);
		return worn.isEmpty() || ElytraOwnSlot.shown(wearer, worn) ? worn : ItemStack.EMPTY;
	}
}
